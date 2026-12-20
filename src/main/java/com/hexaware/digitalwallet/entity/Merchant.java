package com.hexaware.digitalwallet.entity;

public class Merchant {
    private int merchantId;
    private String merchantName;
    private String category;
    public Merchant(int merchantId, String merchantName, String category) {
        this.merchantId=merchantId; this.merchantName=merchantName; this.category=category;
    }
    public int getMerchantId() { return merchantId; }
    public String getMerchantName() { return merchantName; }
    public String getCategory() { return category; }
}
