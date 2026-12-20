package com.hexaware.digitalwallet.util;

import java.sql.Connection;

public class DatabaseContext {
    public boolean isConnected() {
        try (Connection connection = DBConnection.getConnection()) {
            return connection != null && connection.isValid(3);
        } catch (Exception e) {
            return false;
        }
    }
}
