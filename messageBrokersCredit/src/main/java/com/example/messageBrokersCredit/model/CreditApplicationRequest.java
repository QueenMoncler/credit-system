package com.example.messageBrokersCredit.model;

import java.math.BigDecimal;

public class CreditApplicationRequest {
    private BigDecimal amount;
    private Integer term;
    private BigDecimal income;
    private BigDecimal currentDebt;
    private Integer creditScore;


    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Integer getTerm() {
        return term;
    }

    public void setTerm(Integer term) {
        this.term = term;
    }

    public BigDecimal getIncome() {
        return income;
    }

    public void setIncome(BigDecimal income) {
        this.income = income;
    }

    public BigDecimal getCurrentDebt() {
        return currentDebt;
    }

    public void setCurrentDebt(BigDecimal currentDebt) {
        this.currentDebt = currentDebt;
    }

    public Integer getCreditScore() {
        return creditScore;
    }

    public void setCreditScore(Integer creditScore) {
        this.creditScore = creditScore;
    }

    public CreditApplicationRequest(BigDecimal amount, Integer term, BigDecimal income, BigDecimal currentDebt, Integer creditScore) {
        this.amount = amount;
        this.term = term;
        this.income = income;
        this.currentDebt = currentDebt;
        this.creditScore = creditScore;
    }
}