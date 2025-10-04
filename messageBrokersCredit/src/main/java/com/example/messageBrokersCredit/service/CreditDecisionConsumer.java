package com.example.messageBrokersCredit.service;

import com.example.messageBrokersCredit.model.CreditDecisionEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class CreditDecisionConsumer {

    private final ApplicationService applicationService;

    public CreditDecisionConsumer(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @RabbitListener(queues = "credit-decisions")
    public void receiveDecision(CreditDecisionEvent decision) {
        applicationService.updateApplicationStatus(decision.getApplicationId(), decision.getDecision());
    }
}