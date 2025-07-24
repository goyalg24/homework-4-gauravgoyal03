package com.google.training.appdev.pubsub;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.cloud.datastore.*;
import com.google.training.appdev.services.gcp.domain.Subject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gcp.pubsub.core.subscriber.PubSubSubscriberTemplate;
import org.springframework.cloud.gcp.pubsub.support.BasicAcknowledgeablePubsubMessage;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

@Component
public class SubjectMessageSubscriber {

    private final Datastore datastore = DatastoreOptions.getDefaultInstance().getService();
    private final KeyFactory keyFactory = datastore.newKeyFactory().setKind("Subject");
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private PubSubSubscriberTemplate subscriberTemplate;

    @PostConstruct
    public void subscribe() {
        subscriberTemplate.subscribe("create-subject-sub", this::handleCreate);
        subscriberTemplate.subscribe("update-subject-sub", this::handleUpdate);
        subscriberTemplate.subscribe("delete-subject-sub", this::handleDelete);

        System.out.println("🚀 Pub/Sub subscribers initialized.");
    }

    private void handleCreate(BasicAcknowledgeablePubsubMessage message) {
        handleMessage(message, "create");
    }

    private void handleUpdate(BasicAcknowledgeablePubsubMessage message) {
        handleMessage(message, "update");
    }

    private void handleDelete(BasicAcknowledgeablePubsubMessage message) {
        handleMessage(message, "delete");
    }

    private void handleMessage(BasicAcknowledgeablePubsubMessage message, String operation) {
        try {
            String payload = message.getPubsubMessage().getData().toStringUtf8();
            Subject subject = objectMapper.readValue(payload, Subject.class);
            Key key = keyFactory.newKey(subject.getName());

            switch (operation) {
                case "create":
                case "update":
                    Entity entity = Entity.newBuilder(key).set("name", subject.getName()).build();
                    datastore.put(entity);
                    System.out.println("✅ " + operation + "d subject: " + subject.getName());
                    break;
                case "delete":
                    datastore.delete(key);
                    System.out.println("🗑️ Deleted subject: " + subject.getName());
                    break;
            }

            message.ack();

        } catch (Exception e) {
            System.err.println("❌ Failed to " + operation + " subject: " + e.getMessage());
            message.nack();
        }
    }
}