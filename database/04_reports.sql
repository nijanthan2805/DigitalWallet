USE digital_wallet_db;

-- R1: Monthly wallet activity
SELECT wallet_id, transaction_type, status, SUM(amount) AS total_amount,
       DATE_FORMAT(created_at,'%Y-%m') AS report_month
FROM transactions
WHERE created_at >= DATE_SUB(CURRENT_DATE, INTERVAL 12 MONTH)
GROUP BY wallet_id, transaction_type, status, DATE_FORMAT(created_at,'%Y-%m');

-- R2: Daily merchant payment volume
SELECT m.merchant_name, DATE(t.created_at) AS payment_date,
       COUNT(*) AS payment_count, SUM(t.amount) AS total_amount
FROM transactions t JOIN merchants m ON t.merchant_id=m.merchant_id
WHERE t.transaction_type='MERCHANT_PAYMENT' AND t.status='COMPLETED'
GROUP BY m.merchant_name, DATE(t.created_at);

-- R3: Percentage of flagged transactions
SELECT COUNT(DISTINCT fa.transaction_id) * 100.0 /
       NULLIF((SELECT COUNT(*) FROM transactions),0) AS fraud_percentage
FROM fraud_alerts fa;
