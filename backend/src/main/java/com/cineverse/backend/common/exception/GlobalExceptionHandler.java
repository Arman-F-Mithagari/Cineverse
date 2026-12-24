
package com.cineverse.backend.common.exception;

import com.cineverse.backend.common.response.ApiResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {

        private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

        @ExceptionHandler(ResponseStatusException.class)
        public ResponseEntity<ApiResponse<Void>> handleResponseStatusException(
                        ResponseStatusException exception) {

                ApiResponse<Void> response = new ApiResponse<>(
                                false,
                                exception.getReason(),
                                null);

                return ResponseEntity
                                .status(exception.getStatusCode())
                                .body(response);
        }

        @ExceptionHandler(AccessDeniedException.class)
        public ResponseEntity<ApiResponse<Void>> handleAccessDeniedException(
                        AccessDeniedException exception) {

                return buildResponse(
                                HttpStatus.FORBIDDEN,
                                "You do not have permission to access this resource");
        }

        @ExceptionHandler(SecurityException.class)
        public ResponseEntity<ApiResponse<Void>> handleSecurityException(
                        SecurityException exception) {

                return buildResponse(
                                HttpStatus.FORBIDDEN,
                                "You are not authorized to perform this action");
        }

        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<ApiResponse<Void>> handleIllegalArgumentException(
                        IllegalArgumentException exception) {

                return buildResponse(
                                HttpStatus.BAD_REQUEST,
                                exception.getMessage());
        }

        @ExceptionHandler(IllegalStateException.class)
        public ResponseEntity<ApiResponse<Void>> handleIllegalStateException(
                        IllegalStateException exception) {

                return buildResponse(
                                HttpStatus.CONFLICT,
                                exception.getMessage());
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ApiResponse<Void>> handleValidationException(
                        MethodArgumentNotValidException exception) {

                String message = exception.getBindingResult()
                                .getFieldErrors()
                                .stream()
                                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                                .distinct()
                                .reduce((first, second) -> first + "; " + second)
                                .orElse("Request validation failed");

                return buildResponse(HttpStatus.BAD_REQUEST, message);
        }

        private ResponseEntity<ApiResponse<Void>> buildResponse(
                        HttpStatus status,
                        String message) {

                ApiResponse<Void> response = new ApiResponse<>(
                                false,
                                message,
                                null);

                return ResponseEntity.status(status).body(response);
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ApiResponse<Void>> handleGeneralException(
                        Exception exception) {

                logger.error("Unexpected application error occurred", exception);

                return buildResponse(
                                HttpStatus.INTERNAL_SERVER_ERROR,
                                "An unexpected error occurred");
        }
}
