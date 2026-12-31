package com.ecommerce.payments.exceptions;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptions {
    // @ExceptionHandler(HttpMessageNotReadableException.class)
    // public ResponseEntity<Map<String, Object>> HttpMessageNotReadableException(HttpMessageNotReadableException ex,
    //         HttpServletRequest request) {

    //     String rawMessage = ex.getMessage();
    //     String message = (rawMessage != null)
    //             ? rawMessage.split(":", 2)[0].trim()
    //             : "Malformed or missing request body";

    //     Map<String, Object> body = new LinkedHashMap<>();
    //     body.put("timestamp", Instant.now().toString());
    //     body.put("status", HttpStatus.BAD_REQUEST.value());
    //     body.put("error", "Bad Request");
    //     body.put("message", message);
    //     body.put("path", request.getRequestURI());
    //     return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    // }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> ResponseStatusException(ResponseStatusException ex,
            HttpServletRequest request) {

        String rawMessage = ex.getMessage();
        String message = (rawMessage != null)
                ? rawMessage.split(":", 2)[0].trim()
                : "Malformed or missing request body";

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Bad Request");
        body.put("message", message);
        body.put("path", request.getRequestURI());
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> handleConstraintViolation(ConstraintViolationException ex) {
        List<String> messages = ex.getConstraintViolations()
                .stream()
                .map(violation -> violation.getMessageTemplate())
                .toList();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                "status", 400,
                "errors", messages
        ));
    }
}
