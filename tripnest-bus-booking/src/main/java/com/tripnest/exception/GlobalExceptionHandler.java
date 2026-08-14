package com.tripnest.exception;

import com.tripnest.dto.ApiErrorResponse;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.validation.FieldError;

import org.springframework.web.bind.MethodArgumentNotValidException;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice(basePackages = "com.tripnest.api")
public class GlobalExceptionHandler {


    // =========================================================
    // RESOURCE NOT FOUND
    // =========================================================

    @ExceptionHandler(
            ResourceNotFoundException.class
    )
    public ResponseEntity<ApiErrorResponse>
    handleResourceNotFound(
            ResourceNotFoundException ex,
            HttpServletRequest request
    ) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                "Resource Not Found",
                ex.getMessage(),
                request.getRequestURI()
        );
    }


    // =========================================================
    // BUSINESS EXCEPTION
    // =========================================================

    @ExceptionHandler(
            BusinessException.class
    )
    public ResponseEntity<ApiErrorResponse>
    handleBusinessException(
            BusinessException ex,
            HttpServletRequest request
    ) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Business Error",
                ex.getMessage(),
                request.getRequestURI()
        );
    }


    // =========================================================
    // BOOKING EXCEPTION
    // =========================================================

    @ExceptionHandler(
            BookingException.class
    )
    public ResponseEntity<ApiErrorResponse>
    handleBookingException(
            BookingException ex,
            HttpServletRequest request
    ) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Booking Error",
                ex.getMessage(),
                request.getRequestURI()
        );
    }


    // =========================================================
    // SEAT UNAVAILABLE
    // =========================================================

    @ExceptionHandler(
            SeatUnavailableException.class
    )
    public ResponseEntity<ApiErrorResponse>
    handleSeatUnavailable(
            SeatUnavailableException ex,
            HttpServletRequest request
    ) {

        return buildResponse(
                HttpStatus.CONFLICT,
                "Seat Unavailable",
                ex.getMessage(),
                request.getRequestURI()
        );
    }


    // =========================================================
    // ILLEGAL ARGUMENT
    // =========================================================

    @ExceptionHandler(
            IllegalArgumentException.class
    )
    public ResponseEntity<ApiErrorResponse>
    handleIllegalArgument(
            IllegalArgumentException ex,
            HttpServletRequest request
    ) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid Request",
                ex.getMessage(),
                request.getRequestURI()
        );
    }


    // =========================================================
    // ILLEGAL STATE
    // =========================================================

    @ExceptionHandler(
            IllegalStateException.class
    )
    public ResponseEntity<ApiErrorResponse>
    handleIllegalState(
            IllegalStateException ex,
            HttpServletRequest request
    ) {

        return buildResponse(
                HttpStatus.CONFLICT,
                "Operation Not Allowed",
                ex.getMessage(),
                request.getRequestURI()
        );
    }


    // =========================================================
    // VALIDATION
    // =========================================================

    @ExceptionHandler(
            MethodArgumentNotValidException.class
    )
    public ResponseEntity<ApiErrorResponse>
    handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {

        Map<String, String> errors =
                new LinkedHashMap<>();

        for (FieldError fieldError :
                ex.getBindingResult()
                        .getFieldErrors()) {

            errors.put(
                    fieldError.getField(),
                    fieldError.getDefaultMessage()
            );
        }

        ApiErrorResponse response =
                new ApiErrorResponse(
                        LocalDateTime.now(),
                        HttpStatus.BAD_REQUEST.value(),
                        "Validation Failed",
                        "Please correct the invalid fields.",
                        request.getRequestURI()
                );

        response.setValidationErrors(
                errors
        );

        return ResponseEntity
                .badRequest()
                .body(response);
    }


    // =========================================================
    // SECURITY EXCEPTION
    // =========================================================

    @ExceptionHandler(
            SecurityException.class
    )
    public ResponseEntity<ApiErrorResponse>
    handleSecurityException(
            SecurityException ex,
            HttpServletRequest request
    ) {

        return buildResponse(
                HttpStatus.FORBIDDEN,
                "Access Denied",
                ex.getMessage(),
                request.getRequestURI()
        );
    }


    // =========================================================
    // GENERIC EXCEPTION
    // =========================================================

    @ExceptionHandler(
            Exception.class
    )
    public ResponseEntity<ApiErrorResponse>
    handleGenericException(
            Exception ex,
            HttpServletRequest request
    ) {

        ex.printStackTrace();

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal Server Error",
                "Something went wrong. Please try again later.",
                request.getRequestURI()
        );
    }


    // =========================================================
    // RESPONSE BUILDER
    // =========================================================

    private ResponseEntity<ApiErrorResponse>
    buildResponse(
            HttpStatus status,
            String error,
            String message,
            String path
    ) {

        ApiErrorResponse response =
                new ApiErrorResponse(
                        LocalDateTime.now(),
                        status.value(),
                        error,
                        message,
                        path
                );

        return ResponseEntity
                .status(status)
                .body(response);
    }
}