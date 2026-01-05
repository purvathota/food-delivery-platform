package com.fooddelivery.user.exception;

/**
 * Exception thrown for business logic validation failures
 */
public class BusinessValidationException extends ApplicationException {

    public BusinessValidationException(String message) {
        super("VALIDATION_ERROR", message);
    }

    public BusinessValidationException(String message, Object... args) {
        super("VALIDATION_ERROR", message, args);
    }
}
