package com.hexaware.digitalwallet.entity;

import java.time.LocalDateTime;

public class FraudAlert {
    private long alertId;
    private long transactionId;
    private int userId;
    private String reason;
    private String status;
    private LocalDateTime createdAt;
    public FraudAlert(long alertId, long transactionId, int userId, String reason,
                      String status, LocalDateTime createdAt) {
        this.alertId=alertId; this.transactionId=transactionId; this.userId=userId;
        this.reason=reason; this.status=status; this.createdAt=createdAt;
    }
    public long getAlertId() { return alertId; }
    public long getTransactionId() { return transactionId; }
    public int getUserId() { return userId; }
    public String getReason() { return reason; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
