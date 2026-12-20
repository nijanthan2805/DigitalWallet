package com.hexaware.digitalwallet.dao;

import java.math.BigDecimal;
import java.sql.SQLException;

public interface WalletService {
    int registerUser(String name, String email, String phone, String kyc) throws SQLException;
    BigDecimal getBalance(int walletId) throws SQLException;
    void topUp(int walletId, BigDecimal amount) throws Exception;
    void withdraw(int walletId, BigDecimal amount) throws Exception;
    String transfer(int senderWalletId, int receiverWalletId, BigDecimal amount) throws Exception;
    String merchantPayment(int walletId, int merchantId, BigDecimal amount) throws Exception;
    void showHistory(int walletId) throws SQLException;
    void showFraudAlerts() throws SQLException;
}
