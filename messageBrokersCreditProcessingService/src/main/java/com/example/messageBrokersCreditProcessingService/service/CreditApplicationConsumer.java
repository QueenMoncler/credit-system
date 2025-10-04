package com.example.messageBrokersCreditProcessingService.service;

import com.example.messageBrokersCreditProcessingService.model.CreditApplicationEvent;
import com.example.messageBrokersCreditProcessingService.model.CreditDecisionEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
public class CreditApplicationConsumer {

    private static final Logger logger = LoggerFactory.getLogger(CreditApplicationConsumer.class);

    private final CreditDecisionService decisionService;
    private final RabbitTemplate rabbitTemplate;

    public CreditApplicationConsumer(CreditDecisionService decisionService,
                                     RabbitTemplate rabbitTemplate) {
        this.decisionService = decisionService;
        this.rabbitTemplate = rabbitTemplate;
    }

    @KafkaListener(topics = "credit-applications", groupId = "processing-group")
    public void processApplication(@Payload CreditApplicationEvent application) {
        try {
            logger.info("Received credit application from Kafka: ID {}", application.getApplicationId());

            CreditDecisionEvent decision = decisionService.makeDecision(application);

            rabbitTemplate.convertAndSend(
                    "credit-exchange",
                    "decision",
                    decision
            );

            logger.info("Sent credit decision to RabbitMQ: {}", decision);

        } catch (Exception e) {
            logger.error("Error processing credit application ID: {}", application.getApplicationId(), e);
        }
    }
}