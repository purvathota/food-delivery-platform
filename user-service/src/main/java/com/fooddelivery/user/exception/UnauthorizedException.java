package com.fooddelivery.user.exception;

/**
 * Exception thrown for authentication failures
 */
public class UnauthorizedException extends ApplicationException {

    public UnauthorizedException(String message) {
        super("UNAUTHORIZED", message);
    }

    public UnauthorizedException(String message, Throwable cause) {
        super("UNAUTHORIZED", message, cause);
    }
}
