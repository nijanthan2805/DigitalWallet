package com.hexaware.digitalwallet.exception;

public class UserNotFoundException extends WalletException {
    public UserNotFoundException(String message) { super(message); }
    public UserNotFoundException(String message, Throwable cause) { super(message, cause); }
}
