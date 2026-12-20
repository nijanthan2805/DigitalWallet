package com.hexaware.digitalwallet.entity;

import java.math.BigDecimal;

public class Wallet {
    private int walletId;
    private int userId;
    private BigDecimal balance;
    private String status;
    public Wallet(int walletId, int userId, BigDecimal balance, String status) {
        this.walletId = walletId; this.userId = userId; this.balance = balance; this.status = status;
    }
    public int getWalletId() { return walletId; }
    public int getUserId() { return userId; }
    public BigDecimal getBalance() { return balance; }
    public String getStatus() { return status; }
    @Override public String toString() {
        return "Wallet ID: " + walletId + ", User ID: " + userId + ", Balance: ₹" + balance + ", Status: " + status;
    }
}
