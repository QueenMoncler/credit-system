package com.example.messageBrokersCreditProcessingService.service;

import com.example.messageBrokersCreditProcessingService.model.CreditApplicationEvent;
import com.example.messageBrokersCreditProcessingService.model.CreditDecisionEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class CreditDecisionService {

    private static final Logger logger = LoggerFactory.getLogger(CreditDecisionService.class);

    private static final BigDecimal MAX_PAYMENT_RATIO = BigDecimal.valueOf(0.5);
    private static final int MIN_CREDIT_SCORE = 600;

    public CreditDecisionEvent makeDecision(CreditApplicationEvent application) {
        logger.info("Processing credit application ID: {}", application.getApplicationId());

        BigDecimal monthlyPayment = calculateMonthlyPayment(application.getAmount(), application.getTerm());
        BigDecimal maxAllowedPayment = application.getIncome().multiply(MAX_PAYMENT_RATIO);

        CreditDecisionEvent decision = new CreditDecisionEvent();
        decision.setApplicationId(application.getApplicationId());

        boolean isPaymentAcceptable = monthlyPayment.compareTo(maxAllowedPayment) <= 0;
        boolean isCreditScoreAcceptable = application.getCreditScore() >= MIN_CREDIT_SCORE;

        if (isPaymentAcceptable && isCreditScoreAcceptable) {
            decision.setDecision("APPROVED");
            decision.setReason("Credit application approved - payment and credit score meet requirements");
            logger.info("Application ID: {} - APPROVED", application.getApplicationId());
        } else {
            decision.setDecision("REJECTED");
            StringBuilder reasonBuilder = new StringBuilder("Credit application rejected - ");

            if (!isPaymentAcceptable) {
                reasonBuilder.append("Monthly payment (")
                        .append(monthlyPayment)
                        .append(") exceeds 50% of income (max: ")
                        .append(maxAllowedPayment)
                        .append("). ");
            }

            if (!isCreditScoreAcceptable) {
                reasonBuilder.append("Credit score (")
                        .append(application.getCreditScore())
                        .append(") is below minimum required (")
                        .append(MIN_CREDIT_SCORE)
                        .append(").");
            }

            decision.setReason(reasonBuilder.toString());
            logger.info("Application ID: {} - REJECTED: {}", application.getApplicationId(), reasonBuilder);
        }

        return decision;
    }

    private BigDecimal calculateMonthlyPayment(BigDecimal amount, Integer term) {
        if (term == null || term <= 0) {
            throw new IllegalArgumentException("Loan term must be positive");
        }
        BigDecimal annualInterestRate = BigDecimal.valueOf(0.12); // 12% годовых
        BigDecimal monthlyRate = annualInterestRate.divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);

        BigDecimal ratePlusOne = monthlyRate.add(BigDecimal.ONE);
        BigDecimal denominator = BigDecimal.ONE.subtract(
                BigDecimal.ONE.divide(ratePlusOne.pow(term), 10, RoundingMode.HALF_UP)
        );

        BigDecimal monthlyPayment = monthlyRate.multiply(amount)
                .divide(denominator, 2, RoundingMode.HALF_UP);

        logger.debug("Calculated monthly payment: {} for amount: {}, term: {}",
                monthlyPayment, amount, term);

        return monthlyPayment;
    }
}