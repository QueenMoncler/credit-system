package com.example.messageBrokersCreditProcessingService.model;


public class CreditDecisionEvent {
    private Long applicationId;
    private String decision;
    private String reason;

    public CreditDecisionEvent() {}

    public CreditDecisionEvent(Long applicationId, String decision, String reason) {
        this.applicationId = applicationId;
        this.decision = decision;
        this.reason = reason;
    }

    public Long getApplicationId() { return applicationId; }
    public void setApplicationId(Long applicationId) { this.applicationId = applicationId; }

    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    @Override
    public String toString() {
        return "CreditDecisionEvent{" +
                "applicationId=" + applicationId +
                ", decision='" + decision + '\'' +
                ", reason='" + reason + '\'' +
                '}';
    }
}