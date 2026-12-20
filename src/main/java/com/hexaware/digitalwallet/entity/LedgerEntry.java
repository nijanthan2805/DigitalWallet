package com.hexaware.digitalwallet.entity;

import java.math.BigDecimal;

public class LedgerEntry {
    private long ledgerId;
    private long transactionId;
    private int walletId;
    private String entryType;
    private BigDecimal amount;
    public LedgerEntry(long ledgerId, long transactionId, int walletId, String entryType, BigDecimal amount) {
        this.ledgerId=ledgerId; this.transactionId=transactionId; this.walletId=walletId;
        this.entryType=entryType; this.amount=amount;
    }
    public long getLedgerId() { return ledgerId; }
    public long getTransactionId() { return transactionId; }
    public int getWalletId() { return walletId; }
    public String getEntryType() { return entryType; }
    public BigDecimal getAmount() { return amount; }
}
