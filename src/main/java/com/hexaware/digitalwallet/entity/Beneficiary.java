package com.hexaware.digitalwallet.entity;

public class Beneficiary {
    private int beneficiaryId;
    private String displayName;
    private int walletId;
    public Beneficiary(int beneficiaryId, String displayName, int walletId) {
        this.beneficiaryId=beneficiaryId; this.displayName=displayName; this.walletId=walletId;
    }
    public int getBeneficiaryId() { return beneficiaryId; }
    public String getDisplayName() { return displayName; }
    public int getWalletId() { return walletId; }
}
