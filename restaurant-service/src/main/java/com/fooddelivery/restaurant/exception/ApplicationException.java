package com.fooddelivery.restaurant.exception;

import lombok.Getter;

@Getter
public abstract class ApplicationException extends RuntimeException {
    private final String code;

    public ApplicationException(String message, String code) {
        super(message);
        this.code = code;
    }
}
