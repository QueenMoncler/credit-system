package com.example.messageBrokersCredit.service;

import com.example.messageBrokersCredit.model.*;
import com.example.messageBrokersCredit.repository.CreditApplicationRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApplicationService {

    private final CreditApplicationRepository repository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public ApplicationService(CreditApplicationRepository repository,
                              KafkaTemplate<String, Object> kafkaTemplate) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public CreditApplicationResponse processApplication(CreditApplicationRequest request) {
        CreditApplication application = new CreditApplication();
        application.setAmount(request.getAmount());
        application.setTerm(request.getTerm());
        application.setIncome(request.getIncome());
        application.setCurrentDebt(request.getCurrentDebt());
        application.setCreditScore(request.getCreditScore());

        CreditApplication savedApplication = repository.save(application);

        // Send event to Kafka
        CreditApplicationEvent event = new CreditApplicationEvent();
        event.setApplicationId(savedApplication.getId());
        event.setAmount(savedApplication.getAmount());
        event.setTerm(savedApplication.getTerm());
        event.setIncome(savedApplication.getIncome());
        event.setCurrentDebt(savedApplication.getCurrentDebt());
        event.setCreditScore(savedApplication.getCreditScore());

        kafkaTemplate.send("credit-applications", event);

        return new CreditApplicationResponse(savedApplication.getId(), "IN_PROCESS");
    }

    public CreditApplicationResponse getApplicationStatus(Long id) {
        CreditApplication application = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));
        return new CreditApplicationResponse(application.getId(), application.getStatus().name());
    }

    @Transactional
    public void updateApplicationStatus(Long applicationId, String decision) {
        CreditApplication application = repository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        ApplicationStatus status = "APPROVED".equals(decision) ?
                ApplicationStatus.APPROVED : ApplicationStatus.REJECTED;

        application.setStatus(status);
        repository.save(application);
    }
}