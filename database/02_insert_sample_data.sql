USE digital_wallet_db;
INSERT IGNORE INTO merchants(merchant_id, merchant_name, category) VALUES
(1,'Fresh Mart','Grocery'),(2,'Metro Cafe','Food'),(3,'City Books','Retail'),
(4,'Quick Fuel','Transport'),(5,'Digital Store','Shopping');

-- Optional demo users. Wallets are created automatically by the Java registration flow.
INSERT IGNORE INTO users(user_id, full_name, email, phone, kyc_level) VALUES
(1,'Arun Kumar','arun@example.com','9000000001','FULL'),
(2,'Priya Sharma','priya@example.com','9000000002','FULL'),
(3,'Karthik Raj','karthik@example.com','9000000003','BASIC'),
(4,'Divya S','divya@example.com','9000000004','FULL'),
(5,'Vijay Kumar','vijay@example.com','9000000005','BASIC');

INSERT IGNORE INTO wallets(wallet_id,user_id,balance,status) VALUES
(1,1,10000.00,'ACTIVE'),(2,2,5000.00,'ACTIVE'),(3,3,2000.00,'ACTIVE'),
(4,4,3000.00,'ACTIVE'),(5,5,1500.00,'ACTIVE');
