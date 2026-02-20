package com.medishop.auth.advice;

import com.medishop.auth.exceptions.ResourceNotFoundException;
import io.jsonwebtoken.JwtException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<?>> handleResourceNotFoundException(ResourceNotFoundException e) {
        ApiError apiError = ApiError.builder().message(e.getMessage())
                .status(HttpStatus.NOT_FOUND)
                .build();
        return buildErrorResponse(apiError, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<?>> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        List<String> errors=e.getBindingResult().getFieldErrors()
                .stream().map(FieldError::getField).toList();

        ApiError apiError=ApiError.builder().message(e.getMessage())
                .subErrors(errors)
                .status(HttpStatus.BAD_REQUEST)
                .build();
        return buildErrorResponse(apiError, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<?>> handleException(Exception e) {
        ApiError apiError = ApiError.builder().message(e.getMessage())
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .build();
        return buildErrorResponse(apiError, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<?>> handleAuthenticationException(AuthenticationException e) {
        ApiError apiError=ApiError.builder().message(e.getLocalizedMessage()).status(HttpStatus.UNAUTHORIZED).build();
        return buildErrorResponse(apiError, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(JwtException.class)
    public ResponseEntity<ApiResponse<?>> handleJwtException(JwtException e) {
        ApiError apiError=ApiError.builder().message(e.getLocalizedMessage()).status(HttpStatus.UNAUTHORIZED).build();
        return buildErrorResponse(apiError, HttpStatus.UNAUTHORIZED);
    }

    private ResponseEntity<ApiResponse<?>> buildErrorResponse(ApiError apiError, HttpStatus httpStatus) {
        return new ResponseEntity<>(new ApiResponse<>(apiError), httpStatus);
    }
}
