package com.store.api.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Standard error response DTO.
 * Used for consistent error responses across the API.
 *
 * Provides a structured error format including:
 * - HTTP status code
 * - Error type/category
 * - Detailed message
 * - Timestamp
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ErrorDto {

    /**
     * HTTP status code
     */
    private int status;

    /**
     * Error type/category (e.g., "Not Found", "Validation Failed")
     */
    private String error;

    /**
     * Detailed error message
     */
    private String message;

    /**
     * Timestamp when the error occurred
     */
    private LocalDateTime timestamp;

    /**
     * Constructor for creating error response with status, error type, and message.
     * Timestamp is automatically set to current time.
     */
    public ErrorDto(int status, String error, String message) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Simple constructor for backward compatibility - just message
     */
    public ErrorDto(String errorMessage) {
        this.message = errorMessage;
        this.error = "Error";
        this.status = 500;
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Static factory method for creating error responses
     */
    public static ErrorDto of(String message) {
        return new ErrorDto(message);
    }

    /**
     * Static factory method with status and message
     */
    public static ErrorDto of(int status, String error, String message) {
        return new ErrorDto(status, error, message);
    }
}
