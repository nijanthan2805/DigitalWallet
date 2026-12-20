package com.hexaware.digitalwallet.dao;

import com.hexaware.digitalwallet.util.DBConnection;
import java.sql.*;

public class ReportGenerator {
    public void monthlyStatement(int walletId, int year, int month) throws SQLException {
        String sql = "SELECT transaction_id,transaction_type,amount,status,created_at FROM transactions " +
                "WHERE (sender_wallet_id=? OR receiver_wallet_id=?) AND YEAR(created_at)=? AND MONTH(created_at)=? ORDER BY created_at";
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql)) {
            p.setInt(1,walletId); p.setInt(2,walletId); p.setInt(3,year); p.setInt(4,month);
            try(ResultSet r=p.executeQuery()) {
                System.out.println("\nMONTHLY WALLET STATEMENT");
                while(r.next()) System.out.printf("%d | %s | ₹%s | %s | %s%n",
                        r.getLong(1),r.getString(2),r.getBigDecimal(3),r.getString(4),r.getTimestamp(5));
            }
        }
    }
    public void merchantReport() throws SQLException {
        String sql="SELECT m.merchant_name,COUNT(*) AS payment_count,SUM(t.amount) AS total FROM transactions t JOIN merchants m ON t.merchant_id=m.merchant_id WHERE t.transaction_type='MERCHANT_PAYMENT' AND DATE(t.created_at)=CURRENT_DATE GROUP BY m.merchant_name";
        try(Connection c=DBConnection.getConnection();Statement s=c.createStatement();ResultSet r=s.executeQuery(sql)) {
            System.out.println("\nTODAY'S MERCHANT REPORT");
            while(r.next()) System.out.printf("%s | Payments: %d | Total: ₹%s%n",r.getString(1),r.getInt(2),r.getBigDecimal(3));
        }
    }
    public void fraudReport() throws SQLException {
        String sql="SELECT (SELECT COUNT(DISTINCT transaction_id) FROM fraud_alerts)*100.0/NULLIF((SELECT COUNT(*) FROM transactions),0)";
        try(Connection c=DBConnection.getConnection();Statement s=c.createStatement();ResultSet r=s.executeQuery(sql)) {
            r.next(); System.out.println("Flagged transaction percentage: " + r.getBigDecimal(1) + "%");
        }
    }
}
