package com.essa.ticket_management.shared.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import com.essa.ticket_management.auth.application.exception.LoginRateLimitExceededException;

@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final MessageSource messageSource;

    @ExceptionHandler(LoginRateLimitExceededException.class)
    public ResponseEntity<ErrorResponse> handleLoginRateLimit(
            LoginRateLimitExceededException exception, HttpServletRequest request) {
        String message = messageSource.getMessage(exception.getMessageKey(), exception.getMessageArgs(),
                LocaleContextHolder.getLocale());
        ErrorResponse response = new ErrorResponse(Instant.now(), HttpStatus.TOO_MANY_REQUESTS.value(),
                exception.getErrorCode().getCode(), message, request.getRequestURI());
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header("Retry-After", String.valueOf(exception.getRetryAfterSeconds()))
                .body(response);
    }

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApiException(
            ApiException exception,
            HttpServletRequest request
    ) {

        ErrorCode errorCode = exception.getErrorCode();

        if (errorCode.getStatus() == HttpStatus.UNAUTHORIZED || errorCode.getStatus() == HttpStatus.FORBIDDEN) {
            log.warn("API request rejected. code={}, status={}, path={}",
                    errorCode.getCode(), errorCode.getStatus().value(), request.getRequestURI());
        } else {
            log.debug("API request failed. code={}, status={}, path={}",
                    errorCode.getCode(), errorCode.getStatus().value(), request.getRequestURI());
        }

        String message = messageSource.getMessage(
                exception.getMessageKey(),
                exception.getMessageArgs(),
                LocaleContextHolder.getLocale()
        );

        ErrorResponse response = new ErrorResponse(
                Instant.now(),
                errorCode.getStatus().value(),
                errorCode.getCode(),
                message,
                request.getRequestURI()
        );

        return ResponseEntity
                .status(errorCode.getStatus())
                .body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleValidationException(
            MethodArgumentNotValidException exception,
            HttpServletRequest request
    ) {

        log.debug("Request validation failed. path={}, errorCount={}",
                request.getRequestURI(), exception.getBindingResult().getErrorCount());

        Map<String, String> errors = new LinkedHashMap<>();

        for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {

            errors.putIfAbsent(
                    fieldError.getField(),
                    fieldError.getDefaultMessage()
            );
        }

        String message = messageSource.getMessage(
                "error.validation",
                null,
                LocaleContextHolder.getLocale()
        );

        ValidationErrorResponse response = new ValidationErrorResponse(
                Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                ErrorCode.VALIDATION_ERROR.getCode(),
                message,
                request.getRequestURI(),
                errors
        );

        return ResponseEntity
                .badRequest()
                .body(response);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ValidationErrorResponse> handleConstraintViolation(
            ConstraintViolationException exception,
            HttpServletRequest request
    ) {
        log.debug("Constraint validation failed. path={}, errorCount={}",
                request.getRequestURI(), exception.getConstraintViolations().size());
        Map<String, String> errors = new LinkedHashMap<>();
        exception.getConstraintViolations().forEach(violation ->
                errors.putIfAbsent(violation.getPropertyPath().toString(), violation.getMessage()));

        String message = messageSource.getMessage(
                "error.validation", null, LocaleContextHolder.getLocale());
        return ResponseEntity.badRequest().body(new ValidationErrorResponse(
                Instant.now(), HttpStatus.BAD_REQUEST.value(), ErrorCode.VALIDATION_ERROR.getCode(),
                message, request.getRequestURI(), errors));
    }

    @ExceptionHandler({
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class,
            HttpMessageNotReadableException.class
    })
    public ResponseEntity<ErrorResponse> handleMalformedRequest(
            Exception exception,
            HttpServletRequest request
    ) {
        log.debug("Malformed request. path={}, exception={}",
                request.getRequestURI(), exception.getClass().getSimpleName());

        String message = messageSource.getMessage(
                "error.validation", null, LocaleContextHolder.getLocale());
        return ResponseEntity.badRequest().body(new ErrorResponse(
                Instant.now(), HttpStatus.BAD_REQUEST.value(),
                ErrorCode.VALIDATION_ERROR.getCode(), message, request.getRequestURI()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedException(
            Exception exception,
            HttpServletRequest request
    ) {

        log.error(
                "Unexpected server error. path={}",
                request.getRequestURI(),
                exception
        );

        String message = messageSource.getMessage(
                "error.internal-server",
                null,
                LocaleContextHolder.getLocale()
        );

        ErrorResponse response = new ErrorResponse(
                Instant.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                ErrorCode.INTERNAL_SERVER_ERROR.getCode(),
                message,
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }
}
