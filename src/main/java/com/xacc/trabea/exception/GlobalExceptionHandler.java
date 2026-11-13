package com.xacc.trabea.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError<String>> handleNotFound(
            ResourceNotFoundException e,
            HttpServletRequest request) {
        log.warn("Resource tidak ditemukan pada [{}]: {}", request.getRequestURI(), e.getMessage());
        return buildError(
                HttpStatus.NOT_FOUND,
                e.getMessage(),
                request);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiError<String>> handleDuplicate(
            DuplicateResourceException exception,
            HttpServletRequest request) {
        log.warn("Konflik data duplikat pada [{}]: {}", request.getRequestURI(), exception.getMessage());
        return buildError(
                HttpStatus.CONFLICT,
                exception.getMessage(),
                request
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError<Map<String, String>>> handleValidationException(
            MethodArgumentNotValidException exception,
            HttpServletRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errors.put(
                                error.getField(),
                                error.getDefaultMessage()
                        )
                );

        exception.getBindingResult().getFieldErrors()
                .forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
        log.warn("Validasi input gagal pada [{}]: {}", request.getRequestURI(), errors);

        return buildError(
                HttpStatus.BAD_REQUEST,
                errors,
                request
        );
    }

    @ExceptionHandler({
            ConstraintViolationException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class,
            HttpMessageNotReadableException.class,
            IllegalArgumentException.class
//            ,BadRequestException.class
    })
    public ResponseEntity<ApiError<String>> handleBadRequest(
            Exception exception,
            HttpServletRequest request) {
        log.error("Bad request pada [{}]: {}", request.getRequestURI(), exception.getMessage(), exception);
        return buildError(
        HttpStatus.BAD_REQUEST,
                "Request tidak valid: " + exception.getMessage(),
                request
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError<String>> handleDataIntegrityViolation(
            DataIntegrityViolationException exception,
            HttpServletRequest request) {
        log.error("Data integrity violation pada [{}]: {}", request.getRequestURI(), exception.getMessage(), exception);
        return buildError(
                HttpStatus.CONFLICT,
                "Operasi gagal karena konflik constraint database",
                request
        );
    }

    // Method ini bertindak sebagai jaring pengaman paling luar
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError<String>> handleUncaughtException(
            Exception exception,
            HttpServletRequest request) {
        log.error("Unhandled exception pada [{}]: {}", request.getRequestURI(), exception.getMessage(), exception);
        return buildError(
                HttpStatus.INTERNAL_SERVER_ERROR, // Mengembalikan HTTP status 500
                "Terjadi kesalahan internal pada server: " + exception.getMessage(),
                request
        );
    }

    private <T> ResponseEntity<ApiError<T>> buildError(
            HttpStatus status,
            T message,
            HttpServletRequest request
    ) {
        ApiError<T> apiError = new ApiError<>(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI()
        );

        return ResponseEntity.status(status).body(apiError);
    }
}
