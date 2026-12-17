package com.fincore.transaction.controller;

import com.fincore.transaction.service.PaymentNotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
    private ResponseEntity<Map<String,Object>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of(
                "timestamp", Instant.now().toString(), "status", status.value(), "message", message));
    }
    @ExceptionHandler(PaymentNotFoundException.class)
    public ResponseEntity<Map<String,Object>> notFound(PaymentNotFoundException e) {
        return error(HttpStatus.NOT_FOUND, e.getMessage());
    }
    @ExceptionHandler({IllegalStateException.class, DataIntegrityViolationException.class})
    public ResponseEntity<Map<String,Object>> conflict(Exception e) {
        return error(HttpStatus.CONFLICT, "Payment state or idempotency conflict");
    }
    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentNotValidException.class,
            HttpMessageNotReadableException.class, ConstraintViolationException.class})
    public ResponseEntity<Map<String,Object>> badRequest(Exception e) {
        return error(HttpStatus.BAD_REQUEST, "Invalid request");
    }
}
