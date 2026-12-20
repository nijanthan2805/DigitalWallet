package com.hexaware.digitalwallet.exception;

public class KycLimitExceededException extends WalletException {
    public KycLimitExceededException(String message) { super(message); }
    public KycLimitExceededException(String message, Throwable cause) { super(message, cause); }
}
