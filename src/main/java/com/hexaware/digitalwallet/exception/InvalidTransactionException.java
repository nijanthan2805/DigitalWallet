package com.hexaware.digitalwallet.exception;

public class InvalidTransactionException extends WalletException {
    public InvalidTransactionException(String message) { super(message); }
    public InvalidTransactionException(String message, Throwable cause) { super(message, cause); }
}
