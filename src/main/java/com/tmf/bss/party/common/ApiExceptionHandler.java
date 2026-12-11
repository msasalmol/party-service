package com.tmf.bss.party.common;

import com.tmf.bss.party.individual.IndividualNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);


    // 404: GET /individual/{unknown-uuid}
    @ExceptionHandler(IndividualNotFoundException.class)
    public ResponseEntity<TmfError> handleNotFound(IndividualNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, "Individual not found", ex.getMessage());
    }

    // 400: @Valid failed (blank name, name too long, birthDate in the future)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<TmfError> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .sorted()                                   // same order every time
                .collect(Collectors.joining("; "));
        return error(HttpStatus.BAD_REQUEST, "Validation failed", message);
    }

    // 400: GET /individual/abc (not a UUID)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<TmfError> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String expected = ex.getRequiredType() != null
                ? ex.getRequiredType().getSimpleName()
                : "value";
        return error(HttpStatus.BAD_REQUEST, "Invalid parameter",
                "Parameter '" + ex.getName() + "' must be a valid " + expected);
    }


    // 400: body missing, broken JSON, or a wrong date format like "15-01-1990"
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<TmfError> handleUnreadable(HttpMessageNotReadableException ex) {
        log.debug("Unreadable request body", ex);           // details in the log, not the response
        return error(HttpStatus.BAD_REQUEST, "Malformed request body",
                "Request body is missing or is not valid JSON for this resource");
    }

    // Fallback: everything not handled above
    @ExceptionHandler(Exception.class)
    public ResponseEntity<TmfError> handleUnexpected(Exception ex) {
        // Spring's own exceptions (404 unknown URL, 405, 415, …) already know their status
        if (ex instanceof ErrorResponse er) {
            HttpStatusCode status = er.getStatusCode();
            return error(status, reasonPhrase(status), er.getBody().getDetail());
        }
        // A real bug: full stack trace in the log, safe message to the client
        log.error("Unexpected error", ex);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Internal error",
                "An unexpected error occurred");
    }

    private ResponseEntity<TmfError> error(HttpStatusCode status, String reason, String message) {
        return ResponseEntity.status(status).body(TmfError.of(status, reason, message));
    }

    private static String reasonPhrase(HttpStatusCode status) {
        HttpStatus resolved = HttpStatus.resolve(status.value());
        return resolved != null ? resolved.getReasonPhrase() : "Error";
    }


    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<TmfError> handleMethodValidationException(HandlerMethodValidationException ex) {
        String message = ex.getParameterValidationResults()
                .stream()
                .map(result ->
                        result.getMethodParameter().getParameterName() +": "+
                                result.getResolvableErrors()
                                        .stream()
                                        .map(MessageSourceResolvable::getDefaultMessage)
                                        .filter(Objects::nonNull)
                                        .sorted()
                                        .collect(Collectors.joining("; "))).collect(Collectors.joining("; "));
        return error(HttpStatus.BAD_REQUEST, "Validation failed", message);

    }
}

