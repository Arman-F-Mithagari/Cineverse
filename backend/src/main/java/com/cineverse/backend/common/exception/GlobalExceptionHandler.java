
package com.cineverse.backend.common.exception;

import com.cineverse.backend.common.response.ApiResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestControllerAdvice
public class GlobalExceptionHandler {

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

                ApiResponse<Void> response = new ApiResponse<>(
                                false,
                                "You do not have permission to access this resource",
                                null);

                return ResponseEntity
                                .status(HttpStatus.FORBIDDEN)
                                .body(response);
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ApiResponse<Void>> handleGeneralException(
                        Exception exception) {

                logger.error("Unexpected application error occurred", exception);

                ApiResponse<Void> response = new ApiResponse<>(
                                false,
                                "An unexpected error occurred",
                                null);

                return ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(response);
        }

        private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
}
