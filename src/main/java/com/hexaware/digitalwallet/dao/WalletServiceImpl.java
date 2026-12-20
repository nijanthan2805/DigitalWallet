package com.hexaware.digitalwallet.dao;

import com.hexaware.digitalwallet.exception.*;
import com.hexaware.digitalwallet.util.DBConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.util.UUID;

public class WalletServiceImpl implements WalletService {
    private static final BigDecimal BASIC_LIMIT = new BigDecimal("5000.00");
    private static final BigDecimal FULL_LIMIT = new BigDecimal("50000.00");

    @Override
    public int registerUser(String name, String email, String phone, String kyc) throws SQLException {
        String sql = "INSERT INTO users(full_name,email,phone,kyc_level) VALUES(?,?,?,?)";
        try (Connection c=DBConnection.getConnection();
             PreparedStatement p=c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1,name); p.setString(2,email); p.setString(3,phone); p.setString(4,kyc);
            p.executeUpdate();
            try (ResultSet r=p.getGeneratedKeys()) {
                r.next(); int userId=r.getInt(1);
                try (PreparedStatement w=c.prepareStatement("INSERT INTO wallets(user_id,balance,status) VALUES(?,0,'ACTIVE')",
                        Statement.RETURN_GENERATED_KEYS)) {
                    w.setInt(1,userId); w.executeUpdate();
                    try (ResultSet wr=w.getGeneratedKeys()) { wr.next(); return wr.getInt(1); }
                }
            }
        }
    }

    @Override public BigDecimal getBalance(int walletId) throws SQLException {
        try (Connection c=DBConnection.getConnection();
             PreparedStatement p=c.prepareStatement("SELECT balance FROM wallets WHERE wallet_id=?")) {
            p.setInt(1,walletId);
            try (ResultSet r=p.executeQuery()) {
                if (!r.next()) throw new SQLException("Wallet not found.");
                return r.getBigDecimal("balance");
            }
        }
    }

    @Override public void topUp(int walletId, BigDecimal amount) throws Exception {
        validateAmount(amount);
        try (Connection c=DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                lockWallet(c,walletId);
                updateBalance(c,walletId,amount);
                long tx=insertTransaction(c,"TOP_UP",null,walletId,null,amount,"COMPLETED","Wallet top-up");
                insertLedger(c,tx,walletId,"CREDIT",amount);
                c.commit();
            } catch(Exception e) { c.rollback(); throw e; }
        }
    }

    @Override public void withdraw(int walletId, BigDecimal amount) throws Exception {
        validateAmount(amount);
        try (Connection c=DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                BigDecimal balance=lockWallet(c,walletId);
                if (balance.compareTo(amount)<0) throw new InsufficientBalanceException("Insufficient wallet balance.");
                updateBalance(c,walletId,amount.negate());
                long tx=insertTransaction(c,"WITHDRAWAL",walletId,null,null,amount,"COMPLETED","Cash withdrawal");
                insertLedger(c,tx,walletId,"DEBIT",amount);
                c.commit();
            } catch(Exception e) { c.rollback(); throw e; }
        }
    }

    @Override public String transfer(int sender, int receiver, BigDecimal amount) throws Exception {
        validateAmount(amount);
        if (sender==receiver) throw new InvalidTransactionException("Sender and receiver wallets must be different.");
        String reference=UUID.randomUUID().toString();
        try (Connection c=DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                BigDecimal senderBalance=lockWallet(c,sender);
                lockWallet(c,receiver);
                if (senderBalance.compareTo(amount)<0) throw new InsufficientBalanceException("Insufficient balance.");
                String kyc=getKyc(c,sender);
                BigDecimal limit="FULL".equalsIgnoreCase(kyc)?FULL_LIMIT:BASIC_LIMIT;
                if (amount.compareTo(limit)>0) throw new KycLimitExceededException("Transfer exceeds " + kyc + " KYC limit of ₹" + limit);
                updateBalance(c,sender,amount.negate());
                updateBalance(c,receiver,amount);
                long tx=insertTransaction(c,"TRANSFER",sender,receiver,null,amount,"COMPLETED","Wallet transfer",reference);
                insertLedger(c,tx,sender,"DEBIT",amount);
                insertLedger(c,tx,receiver,"CREDIT",amount);
                c.commit();
            } catch(Exception e) { c.rollback(); throw e; }
        }
        // Frequency rule is evaluated after the completed transfer and recorded as an alert.
        checkTransferFrequency(sender);
        return reference;
    }

    @Override public String merchantPayment(int walletId, int merchantId, BigDecimal amount) throws Exception {
        validateAmount(amount);
        String ref=UUID.randomUUID().toString();
        try(Connection c=DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                BigDecimal balance=lockWallet(c,walletId);
                if(balance.compareTo(amount)<0) throw new InsufficientBalanceException("Insufficient balance.");
                try(PreparedStatement m=c.prepareStatement("SELECT merchant_id FROM merchants WHERE merchant_id=? AND status='ACTIVE'")) {
                    m.setInt(1,merchantId); try(ResultSet r=m.executeQuery()) { if(!r.next()) throw new SQLException("Active merchant not found."); }
                }
                updateBalance(c,walletId,amount.negate());
                long tx=insertTransaction(c,"MERCHANT_PAYMENT",walletId,null,merchantId,amount,"COMPLETED","Merchant payment",ref);
                insertLedger(c,tx,walletId,"DEBIT",amount);
                c.commit();
            } catch(Exception e) { c.rollback(); throw e; }
        }
        return ref;
    }

    @Override public void showHistory(int walletId) throws SQLException {
        String sql="SELECT transaction_id,transaction_type,amount,status,created_at FROM transactions WHERE sender_wallet_id=? OR receiver_wallet_id=? ORDER BY created_at DESC";
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql)) {
            p.setInt(1,walletId); p.setInt(2,walletId);
            try(ResultSet r=p.executeQuery()) {
                System.out.println("\nID | TYPE | AMOUNT | STATUS | DATE");
                while(r.next()) System.out.printf("%d | %s | ₹%s | %s | %s%n",
                        r.getLong(1),r.getString(2),r.getBigDecimal(3),r.getString(4),r.getTimestamp(5));
            }
        }
    }

    @Override public void showFraudAlerts() throws SQLException {
        String sql="SELECT alert_id,transaction_id,user_id,reason,alert_status,created_at FROM fraud_alerts ORDER BY created_at DESC";
        try(Connection c=DBConnection.getConnection(); Statement s=c.createStatement(); ResultSet r=s.executeQuery(sql)) {
            System.out.println("\nALERT | TXN | USER | REASON | STATUS | DATE");
            while(r.next()) System.out.printf("%d | %d | %d | %s | %s | %s%n",
                    r.getLong(1),r.getLong(2),r.getInt(3),r.getString(4),r.getString(5),r.getTimestamp(6));
        }
    }

    private BigDecimal lockWallet(Connection c,int walletId) throws Exception {
        try(PreparedStatement p=c.prepareStatement("SELECT balance,status FROM wallets WHERE wallet_id=? FOR UPDATE")) {
            p.setInt(1,walletId);
            try(ResultSet r=p.executeQuery()) {
                if(!r.next()) throw new UserNotFoundException("Wallet not found: "+walletId);
                if(!"ACTIVE".equals(r.getString("status"))) throw new InvalidTransactionException("Wallet is not active.");
                return r.getBigDecimal("balance");
            }
        }
    }
    private void updateBalance(Connection c,int walletId,BigDecimal change) throws SQLException {
        try(PreparedStatement p=c.prepareStatement("UPDATE wallets SET balance=balance+? WHERE wallet_id=? AND balance+?>=0")) {
            p.setBigDecimal(1,change); p.setInt(2,walletId); p.setBigDecimal(3,change);
            if(p.executeUpdate()!=1) throw new SQLException("Balance update failed.");
        }
    }
    private long insertTransaction(Connection c,String type,Integer sender,Integer receiver,Integer merchant,
                                   BigDecimal amount,String status,String description) throws SQLException {
        return insertTransaction(c,type,sender,receiver,merchant,amount,status,description,UUID.randomUUID().toString());
    }
    private long insertTransaction(Connection c,String type,Integer sender,Integer receiver,Integer merchant,
                                   BigDecimal amount,String status,String description,String ref) throws SQLException {
        String sql="INSERT INTO transactions(reference_no,transaction_type,sender_wallet_id,receiver_wallet_id,merchant_id,amount,status,description) VALUES(?,?,?,?,?,?,?,?)";
        try(PreparedStatement p=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1,ref); p.setString(2,type);
            if(sender==null)p.setNull(3,Types.INTEGER);else p.setInt(3,sender);
            if(receiver==null)p.setNull(4,Types.INTEGER);else p.setInt(4,receiver);
            if(merchant==null)p.setNull(5,Types.INTEGER);else p.setInt(5,merchant);
            p.setBigDecimal(6,amount); p.setString(7,status); p.setString(8,description); p.executeUpdate();
            try(ResultSet r=p.getGeneratedKeys()){r.next();return r.getLong(1);}
        }
    }
    private void insertLedger(Connection c,long tx,int wallet,String type,BigDecimal amount) throws SQLException {
        try(PreparedStatement p=c.prepareStatement("INSERT INTO ledger_entries(transaction_id,wallet_id,entry_type,amount) VALUES(?,?,?,?)")) {
            p.setLong(1,tx);p.setInt(2,wallet);p.setString(3,type);p.setBigDecimal(4,amount);p.executeUpdate();
        }
    }
    private String getKyc(Connection c,int wallet) throws SQLException {
        try(PreparedStatement p=c.prepareStatement("SELECT u.kyc_level FROM users u JOIN wallets w ON u.user_id=w.user_id WHERE w.wallet_id=?")) {
            p.setInt(1,wallet);try(ResultSet r=p.executeQuery()){if(!r.next())throw new SQLException("User not found.");return r.getString(1);}
        }
    }
    private void checkTransferFrequency(int senderWallet) throws SQLException {
        String sql="SELECT COUNT(*) FROM transactions WHERE sender_wallet_id=? AND transaction_type='TRANSFER' AND created_at>=NOW()-INTERVAL 1 MINUTE";
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)) {
            p.setInt(1,senderWallet);try(ResultSet r=p.executeQuery()){r.next();if(r.getInt(1)==6) {
                int userId;
                try(PreparedStatement u=c.prepareStatement("SELECT user_id FROM wallets WHERE wallet_id=?")){u.setInt(1,senderWallet);try(ResultSet ur=u.executeQuery()){ur.next();userId=ur.getInt(1);}}
                long latest;
                try(PreparedStatement t=c.prepareStatement("SELECT transaction_id FROM transactions WHERE sender_wallet_id=? ORDER BY transaction_id DESC LIMIT 1")){t.setInt(1,senderWallet);try(ResultSet tr=t.executeQuery()){tr.next();latest=tr.getLong(1);}}
                try(PreparedStatement a=c.prepareStatement("INSERT INTO fraud_alerts(transaction_id,user_id,reason) VALUES(?,?,?)")) {
                    a.setLong(1,latest);a.setInt(2,userId);a.setString(3,"More than five transfers within one minute");a.executeUpdate();
                }
            }}
        }
    }
    private void validateAmount(BigDecimal amount) throws InvalidTransactionException {
        if(amount==null || amount.compareTo(BigDecimal.ZERO)<=0) throw new InvalidTransactionException("Amount must be greater than zero.");
        if(amount.scale()>2) throw new InvalidTransactionException("Amount can have at most two decimal places.");
    }
}
