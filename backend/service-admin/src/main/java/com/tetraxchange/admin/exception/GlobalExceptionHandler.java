
package com.tetraxchange.admin.exception;

import com.tetraxchange.admin.dto.ApiError;

import feign.FeignException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(
                    GlobalExceptionHandler.class
            );

    private ResponseEntity<ApiError> buildResponse(
            HttpStatus status,
            String message,
            HttpServletRequest request
    ) {

        ApiError error = new ApiError(
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI(),
                Instant.now()
        );

        return ResponseEntity
                .status(status)
                .body(error);
    }

    // ========================================
    // Explicit HTTP Exceptions
    // ========================================

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> handleStatusException(
            ResponseStatusException exception,
            HttpServletRequest request
    ) {

        HttpStatus status = HttpStatus.resolve(
                exception.getStatusCode().value()
        );

        if (status == null) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        String message = status.is5xxServerError()
                ? status.getReasonPhrase()
                : exception.getReason();

        return buildResponse(
                status,
                message == null
                        ? status.getReasonPhrase()
                        : message,
                request
        );
    }

    // ========================================
    // Validation Exceptions
    // ========================================

    @ExceptionHandler({
            MethodArgumentNotValidException.class,
            ConstraintViolationException.class,
            IllegalArgumentException.class,
            MethodArgumentTypeMismatchException.class,
            HttpMessageNotReadableException.class
    })
    public ResponseEntity<ApiError> handleValidation(
            Exception exception,
            HttpServletRequest request
    ) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid request parameters or body",
                request
        );
    }

    // ========================================
    // Access Denied
    // ========================================

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDenied(
            AccessDeniedException exception,
            HttpServletRequest request
    ) {

        return buildResponse(
                HttpStatus.FORBIDDEN,
                "Administrator access required",
                request
        );
    }

    // ========================================
    // Downstream Microservice Errors
    // ========================================

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ApiError> handleFeignException(
            FeignException exception,
            HttpServletRequest request
    ) {

        log.warn(
                "Downstream request failed with status {}",
                exception.status()
        );

        HttpStatus status = switch (exception.status()) {

            case 400 -> HttpStatus.BAD_REQUEST;

            case 401 -> HttpStatus.UNAUTHORIZED;

            case 403 -> HttpStatus.FORBIDDEN;

            case 404 -> HttpStatus.NOT_FOUND;

            case 409 -> HttpStatus.CONFLICT;

            case 429 -> HttpStatus.TOO_MANY_REQUESTS;

            case 503 -> HttpStatus.SERVICE_UNAVAILABLE;

            case 504 -> HttpStatus.GATEWAY_TIMEOUT;

            default -> HttpStatus.BAD_GATEWAY;
        };

        return buildResponse(
                status,
                "Downstream service could not complete the request",
                request
        );
    }

    // ========================================
    // Unexpected Exceptions
    // ========================================

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(
            Exception exception,
            HttpServletRequest request
    ) {

        log.error(
                "Unexpected administration error: {}",
                exception.getClass().getSimpleName()
        );

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected server error occurred",
                request
        );
    }
}
