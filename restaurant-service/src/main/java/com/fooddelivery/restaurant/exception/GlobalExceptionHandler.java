package com.fooddelivery.restaurant.exception;

import com.fooddelivery.restaurant.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex,
            HttpServletRequest request) {
        log.error("Resource not found exception: {}", ex.getMessage());
        return createErrorResponse(ex.getMessage(), ex.getCode(), HttpStatus.NOT_FOUND, request);
    }

    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<ErrorResponse> handleApplicationException(ApplicationException ex,
            HttpServletRequest request) {
        log.error("Application exception: {}", ex.getMessage());
        return createErrorResponse(ex.getMessage(), ex.getCode(), HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneralException(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error occurred", ex);
        return createErrorResponse("An unexpected error occurred", "INTERNAL_SERVER_ERROR",
                HttpStatus.INTERNAL_SERVER_ERROR, request);
    }

    @SuppressWarnings("null")
    private ResponseEntity<ErrorResponse> createErrorResponse(String message, String code,
            org.springframework.http.HttpStatusCode status, HttpServletRequest request) {
        ErrorResponse errorResponse = ErrorResponse.builder()
                .message(message)
                .code(code)
                .timestamp(LocalDateTime.now())
                .path(request.getRequestURI())
                .build();
        return new ResponseEntity<>(errorResponse, status);
    }
}
