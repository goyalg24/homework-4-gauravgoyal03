package com.google.training.appdev.services.gcp.datastore;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.cloud.datastore.*;
import com.google.training.appdev.services.gcp.domain.Textbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gcp.pubsub.core.PubSubTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TextbookService {

    private final Datastore datastore = DatastoreOptions.getDefaultInstance().getService();
    private final KeyFactory keyFactory = datastore.newKeyFactory().setKind("Textbook");

    @Autowired private PubSubTemplate pubSubTemplate;
    @Autowired private ObjectMapper objectMapper;

    public void saveTextbook(Textbook textbook) {
        Key key = keyFactory.newKey(textbook.getId());
        Entity entity = toEntity(key, textbook);
        datastore.put(entity);
        publish("create-textbook", textbook);
    }

    public Textbook getTextbook(String id) {
        Key key = keyFactory.newKey(id);
        Entity entity = datastore.get(key);
        return entity != null ? fromEntity(entity) : null;
    }

    public void updateTextbook(String id, Textbook textbook) {
        Key key = keyFactory.newKey(id);
        Entity entity = toEntity(key, textbook);
        datastore.put(entity);
        publish("update-textbook", textbook);
    }

    public void deleteTextbook(String id) {
        datastore.delete(keyFactory.newKey(id));
        Textbook stub = new Textbook();
        stub.setId(id);
        publish("delete-textbook", stub);
    }

    public List<Textbook> getAllTextbooks() {
        Query<Entity> query = Query.newEntityQueryBuilder().setKind("Textbook").build();
        QueryResults<Entity> results = datastore.run(query);
        List<Textbook> list = new ArrayList<>();
        while (results.hasNext()) list.add(fromEntity(results.next()));
        return list;
    }

    public List<Textbook> getBySubject(String subject) {
        Query<Entity> query = Query.newEntityQueryBuilder()
                .setKind("Textbook")
                .setFilter(StructuredQuery.PropertyFilter.eq("subject", subject))
                .build();
        QueryResults<Entity> results = datastore.run(query);
        List<Textbook> list = new ArrayList<>();
        while (results.hasNext()) list.add(fromEntity(results.next()));
        return list;
    }

    public void deleteAllTextbooks() {
        Query<Key> query = Query.newKeyQueryBuilder().setKind("Textbook").build();
        QueryResults<Key> keys = datastore.run(query);
        List<Key> keyList = new ArrayList<>();
        keys.forEachRemaining(keyList::add);
        if (!keyList.isEmpty()) datastore.delete(keyList.toArray(new Key[0]));
    }

    private Entity toEntity(Key key, Textbook tb) {
        return Entity.newBuilder(key)
                .set("id", tb.getId())
                .set("title", tb.getTitle())
                .set("subject", tb.getSubject())
                .set("authors", ListValue.of(convertAuthors(tb.getAuthors())))
                .set("publisher", tb.getPublisher())
                .set("publicationYear", tb.getPublicationYear())
                .set("description", tb.getDescription() == null ? "" : tb.getDescription())
                .build();
    }

    private Textbook fromEntity(Entity e) {
        return new Textbook(
                e.getString("id"),
                e.getString("title"),
                e.getString("subject"),
                e.getList("authors").stream().map(val -> ((StringValue) val).get()).toArray(String[]::new),
                e.getString("publisher"),
                (int) e.getLong("publicationYear"),
                e.getString("description")
        );
    }

    private List<Value<String>> convertAuthors(String[] authors) {
        List<Value<String>> list = new ArrayList<>();
        for (String a : authors) list.add(StringValue.of(a));
        return list;
    }

    private void publish(String topic, Textbook tb) {
        try {
            String json = objectMapper.writeValueAsString(tb);
            pubSubTemplate.publish(topic, json);
            System.out.println("✅ Published to topic '" + topic + "': " + json);
        } catch (JsonProcessingException e) {
            System.err.println("❌ Pub/Sub error: " + e.getMessage());
        }
    }
}