package com.google.training.appdev.pubsub;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.training.appdev.services.gcp.datastore.TextbookService;
import com.google.training.appdev.services.gcp.domain.Textbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gcp.pubsub.core.subscriber.PubSubSubscriberTemplate;
import org.springframework.cloud.gcp.pubsub.support.BasicAcknowledgeablePubsubMessage;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

@Component
public class TextbookMessageSubscriber {

    @Autowired
    private PubSubSubscriberTemplate subscriberTemplate;

    @Autowired
    private TextbookService textbookService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
    public void subscribe() {
        System.out.println("🔔 Subscribing to Pub/Sub topics...");

        subscriberTemplate.subscribe("create-textbook-sub", this::handleCreate);
        System.out.println("✅ Subscribed to create-textbook-sub");

        subscriberTemplate.subscribe("update-textbook-sub", this::handleUpdate);
        System.out.println("✅ Subscribed to update-textbook-sub");

        subscriberTemplate.subscribe("delete-textbook-sub", this::handleDelete);
        System.out.println("✅ Subscribed to delete-textbook-sub");
    }

    private void handleCreate(BasicAcknowledgeablePubsubMessage message) {
        System.out.println("📥 Received message on create-textbook-sub");
        handleMessage(message, "create");
    }

    private void handleUpdate(BasicAcknowledgeablePubsubMessage message) {
        System.out.println("📥 Received message on update-textbook-sub");
        handleMessage(message, "update");
    }

    private void handleDelete(BasicAcknowledgeablePubsubMessage message) {
        System.out.println("📥 Received message on delete-textbook-sub");
        handleMessage(message, "delete");
    }

    private void handleMessage(BasicAcknowledgeablePubsubMessage message, String operation) {
        try {
            String payload = message.getPubsubMessage().getData().toStringUtf8();
            System.out.println("📨 Payload: " + payload);

            Textbook textbook = objectMapper.readValue(payload, Textbook.class);

            switch (operation) {
                case "create":
                    textbookService.saveTextbook(textbook);
                    System.out.println("✅ Created textbook: " + textbook.getTitle());
                    break;
                case "update":
                    textbookService.updateTextbook(textbook.getTitle(), textbook);
                    System.out.println("✅ Updated textbook: " + textbook.getTitle());
                    break;
                case "delete":
                    textbookService.deleteTextbook(textbook.getTitle());
                    System.out.println("🗑️ Deleted textbook: " + textbook.getTitle());
                    break;
            }

            message.ack();

        } catch (Exception e) {
            System.err.println("❌ Failed to " + operation + " textbook: " + e.getMessage());
            message.nack();
        }
    }
}