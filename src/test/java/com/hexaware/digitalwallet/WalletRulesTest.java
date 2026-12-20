package com.hexaware.digitalwallet;

import com.hexaware.digitalwallet.util.WalletRules;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class WalletRulesTest {
    @Test void acceptsPositiveAmount() { assertTrue(WalletRules.isValidAmount(new BigDecimal("1.00"))); }
    @Test void rejectsZero() { assertFalse(WalletRules.isValidAmount(BigDecimal.ZERO)); }
    @Test void rejectsNegativeAmount() { assertFalse(WalletRules.isValidAmount(new BigDecimal("-2.00"))); }
    @Test void rejectsNullAmount() { assertFalse(WalletRules.isValidAmount(null)); }
    @Test void acceptsTwoDecimalPlaces() { assertTrue(WalletRules.isValidAmount(new BigDecimal("10.25"))); }
    @Test void rejectsMoreThanTwoDecimalPlaces() { assertFalse(WalletRules.isValidAmount(new BigDecimal("10.256"))); }
    @Test void sufficientBalanceWhenEqual() { assertTrue(WalletRules.hasSufficientBalance(new BigDecimal("50"),new BigDecimal("50"))); }
    @Test void sufficientBalanceWhenHigher() { assertTrue(WalletRules.hasSufficientBalance(new BigDecimal("80"),new BigDecimal("50"))); }
    @Test void insufficientBalanceWhenLower() { assertFalse(WalletRules.hasSufficientBalance(new BigDecimal("20"),new BigDecimal("50"))); }
    @Test void rejectsNullBalance() { assertFalse(WalletRules.hasSufficientBalance(null,new BigDecimal("1"))); }
    @Test void basicLimitIsFiveThousand() { assertEquals(new BigDecimal("5000.00"),WalletRules.transferLimit("BASIC")); }
    @Test void fullLimitIsFiftyThousand() { assertEquals(new BigDecimal("50000.00"),WalletRules.transferLimit("FULL")); }
    @Test void basicTransferAtLimitAllowed() { assertFalse(WalletRules.exceedsKycLimit("BASIC",new BigDecimal("5000"))); }
    @Test void basicTransferAboveLimitRejected() { assertTrue(WalletRules.exceedsKycLimit("BASIC",new BigDecimal("5000.01"))); }
    @Test void fullTransferAboveLimitRejected() { assertTrue(WalletRules.exceedsKycLimit("FULL",new BigDecimal("50000.01"))); }
}
