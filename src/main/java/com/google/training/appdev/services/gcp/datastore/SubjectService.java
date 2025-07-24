package com.google.training.appdev.services.gcp.datastore;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.cloud.datastore.*;
import org.springframework.cloud.gcp.pubsub.core.PubSubTemplate;
import com.google.training.appdev.services.gcp.domain.Subject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SubjectService {

    private final Datastore datastore;
    private final KeyFactory keyFactory;

    @Autowired
    private PubSubTemplate pubSubTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    public SubjectService() {
        datastore = DatastoreOptions.getDefaultInstance().getService();
        keyFactory = datastore.newKeyFactory().setKind("Subject");
    }

    public void createSubject(Subject subject) {
        Key key = keyFactory.newKey(subject.getName());
        Entity entity = Entity.newBuilder(key)
                .set("name", subject.getName())
                .set("description", subject.getDescription())
                .build();
        datastore.put(entity);
        publishToPubSub("create-subject", subject);
    }

    public List<Subject> getAllSubjects() {
        Query<Entity> query = Query.newEntityQueryBuilder().setKind("Subject").build();
        QueryResults<Entity> results = datastore.run(query);
        List<Subject> subjects = new ArrayList<>();
        while (results.hasNext()) {
            Entity entity = results.next();
            subjects.add(entityToSubject(entity));
        }
        return subjects;
    }

    public Subject getSubject(String name) {
        Key key = keyFactory.newKey(name);
        Entity entity = datastore.get(key);
        return (entity == null) ? null : entityToSubject(entity);
    }

    public void updateSubject(String name, Subject updatedSubject) {
        Key key = keyFactory.newKey(name);
        Entity updatedEntity = Entity.newBuilder(key)
                .set("name", updatedSubject.getName())
                .set("description", updatedSubject.getDescription())
                .build();
        datastore.put(updatedEntity);
        publishToPubSub("update-subject", updatedSubject);
    }

    public void deleteSubject(String name) {
        Key key = keyFactory.newKey(name);
        datastore.delete(key);
        Subject deleted = new Subject();
        deleted.setName(name);
        publishToPubSub("delete-subject", deleted);
    }

    private Subject entityToSubject(Entity entity) {
        return new Subject(
                entity.getString("name"),
                entity.contains("description") ? entity.getString("description") : null
        );
    }

    private void publishToPubSub(String topic, Subject subject) {
        try {
            String json = objectMapper.writeValueAsString(subject);
            pubSubTemplate.publish(topic, json);
            System.out.println("📤 Published to topic '" + topic + "': " + json);
        } catch (JsonProcessingException e) {
            System.err.println("❌ Failed to publish to topic '" + topic + "': " + e.getMessage());
        }
    }
}