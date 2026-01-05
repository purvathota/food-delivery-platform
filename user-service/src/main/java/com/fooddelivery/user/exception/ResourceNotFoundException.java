package com.fooddelivery.user.exception;

/**
 * Exception thrown when a requested resource is not found
 */
public class ResourceNotFoundException extends ApplicationException {

    public ResourceNotFoundException(String message) {
        super("RESOURCE_NOT_FOUND", message);
    }

    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super("RESOURCE_NOT_FOUND",
                String.format("%s not found with %s: '%s'", resourceName, fieldName, fieldValue));
    }
}
