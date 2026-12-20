package com.hexaware.digitalwallet.exception;

public class DatabaseException extends WalletException {
    public DatabaseException(String message) { super(message); }
    public DatabaseException(String message, Throwable cause) { super(message, cause); }
}
