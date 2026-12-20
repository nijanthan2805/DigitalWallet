package com.hexaware.digitalwallet.util;

import java.math.BigDecimal;

public final class WalletRules {
    private WalletRules() {}
    public static boolean isValidAmount(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0 && amount.scale() <= 2;
    }
    public static boolean hasSufficientBalance(BigDecimal balance, BigDecimal amount) {
        return balance != null && amount != null && balance.compareTo(amount) >= 0;
    }
    public static BigDecimal transferLimit(String kycLevel) {
        return "FULL".equalsIgnoreCase(kycLevel) ? new BigDecimal("50000.00") : new BigDecimal("5000.00");
    }
    public static boolean exceedsKycLimit(String kycLevel, BigDecimal amount) {
        return amount != null && amount.compareTo(transferLimit(kycLevel)) > 0;
    }
}
