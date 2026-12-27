package com.banking.customer.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class CustomerCreatedKafkaPublisher {

    private static final Logger logger = LoggerFactory.getLogger(CustomerCreatedKafkaPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String topic;

    public CustomerCreatedKafkaPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${app.kafka.customer-created-topic}") String topic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(CustomerCreatedEvent event) {
        kafkaTemplate.send(
                topic,
                event.customerId().toString(),
                event.customerId().toString()
        ).whenComplete((result, exception) -> {
            if (exception != null) {
                logger.error("Failed to publish customer-created event for {}", event.customerId(), exception);
            } else {
                logger.info("Published customer-created event for {}", event.customerId());
            }
        });
    }
}
