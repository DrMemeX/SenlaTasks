package ru.senla.web.error;

import exceptions.config.ConfigException;
import exceptions.csv.CsvException;
import exceptions.dao.DaoException;
import exceptions.domain.BookNotFoundException;
import exceptions.domain.CustomerNotFoundException;
import exceptions.domain.DomainException;
import exceptions.domain.OrderNotFoundException;
import exceptions.domain.RequestNotFoundException;
import exceptions.state.StateException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.validation.FieldError;

@ControllerAdvice
public class GlobalExceptionHandler {

    // 404
    @ExceptionHandler({
            BookNotFoundException.class,
            CustomerNotFoundException.class,
            OrderNotFoundException.class,
            RequestNotFoundException.class
    })
    public ResponseEntity<ApiErrorDto> handleNotFound(RuntimeException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), req);
    }

    @ExceptionHandler(org.springframework.web.server.ResponseStatusException.class)
    public ResponseEntity<ApiErrorDto> handleResponseStatus(
            org.springframework.web.server.ResponseStatusException ex,
            HttpServletRequest req
    ) {
        int status = ex.getStatusCode().value();
        String reason = ex.getReason() != null ? ex.getReason() : ex.getMessage();

        ApiErrorDto body = new ApiErrorDto(
                status,
                org.springframework.http.HttpStatus.valueOf(status).getReasonPhrase(),
                reason,
                req.getRequestURI()
        );

        return ResponseEntity.status(status).body(body);
    }

    // 400
    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ApiErrorDto> handleDomain(DomainException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), req);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorDto> handleBadBody(HttpMessageNotReadableException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "Malformed JSON request body", req);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorDto> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
        String msg = "Invalid parameter '" + ex.getName() + "': " + ex.getValue();
        return build(HttpStatus.BAD_REQUEST, msg, req);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorDto> handleValidation(MethodArgumentNotValidException ex,
                                                        HttpServletRequest req) {

        StringBuilder sb = new StringBuilder();

        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            sb.append(error.getField())
                    .append(": ")
                    .append(error.getDefaultMessage())
                    .append("; ");
        }
        return build(HttpStatus.BAD_REQUEST, sb.toString(), req);
    }

    // 500
    @ExceptionHandler({
            DaoException.class,
            ConfigException.class,
            CsvException.class,
            StateException.class
    })
    public ResponseEntity<ApiErrorDto> handleInfrastructure(RuntimeException ex, HttpServletRequest req) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), req);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorDto> handleAny(Exception ex, HttpServletRequest req) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), req);
    }

    private ResponseEntity<ApiErrorDto> build(HttpStatus status, String message, HttpServletRequest req) {
        ApiErrorDto dto = new ApiErrorDto(
                status.value(),
                status.getReasonPhrase(),
                message,
                requestPath(req)
        );
        return ResponseEntity.status(status).body(dto);
    }

    private String requestPath(HttpServletRequest req) {
        String qs = req.getQueryString();
        return (qs == null || qs.isBlank())
                ? req.getRequestURI()
                : req.getRequestURI() + "?" + qs;
    }
}