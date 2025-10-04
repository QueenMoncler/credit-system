package com.example.messageBrokersCredit.controller;


import com.example.messageBrokersCredit.service.ApplicationService;
import com.example.messageBrokersCredit.model.CreditApplicationRequest;
import com.example.messageBrokersCredit.model.CreditApplicationResponse;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/credit-applications")
public class CreditApplicationController {

    private final ApplicationService applicationService;

    public CreditApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    public CreditApplicationResponse createApplication(@RequestBody CreditApplicationRequest request) {
        return applicationService.processApplication(request);
    }

    @GetMapping("/{id}")
    public CreditApplicationResponse getApplicationStatus(@PathVariable Long id) {
        return applicationService.getApplicationStatus(id);
    }
}