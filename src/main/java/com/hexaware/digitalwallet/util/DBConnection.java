package com.hexaware.digitalwallet.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {
    private DBConnection() {}
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                PropertyUtil.get("db.url"),
                PropertyUtil.get("db.username"),
                PropertyUtil.get("db.password"));
    }
}
