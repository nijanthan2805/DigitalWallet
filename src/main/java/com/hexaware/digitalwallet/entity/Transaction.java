package com.hexaware.digitalwallet.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {
    private long transactionId;
    private String referenceNo;
    private String transactionType;
    private BigDecimal amount;
    private String status;
    private LocalDateTime createdAt;
    public Transaction(long transactionId, String referenceNo, String transactionType,
                       BigDecimal amount, String status, LocalDateTime createdAt) {
        this.transactionId=transactionId; this.referenceNo=referenceNo; this.transactionType=transactionType;
        this.amount=amount; this.status=status; this.createdAt=createdAt;
    }
    public long getTransactionId() { return transactionId; }
    public String getReferenceNo() { return referenceNo; }
    public String getTransactionType() { return transactionType; }
    public BigDecimal getAmount() { return amount; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
