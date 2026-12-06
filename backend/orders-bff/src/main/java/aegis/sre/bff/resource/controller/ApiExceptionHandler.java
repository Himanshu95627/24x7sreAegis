package aegis.sre.bff.resource.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;

import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(HttpStatusCodeException.class)
    public ResponseEntity<Map<String, Object>> handleDownstreamError(
            HttpStatusCodeException exception) {

        log.warn(
                "event=bff.downstream_error status={}",
                exception.getStatusCode().value()
        );

        return ResponseEntity
                .status(exception.getStatusCode())
                .body(Map.of(
                        "timestamp", Instant.now().toString(),
                        "status", exception.getStatusCode().value(),
                        "error", "Downstream service error",
                        "message", "The requested operation was rejected by a service"
                ));
    }

    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<Map<String, Object>> handleServiceUnavailable(
            ResourceAccessException exception) {

        log.error("event=bff.downstream_unavailable", exception);

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of(
                        "timestamp", Instant.now().toString(),
                        "status", 503,
                        "error", "Service unavailable",
                        "message", "A downstream Aegis service could not be reached"
                ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleUnexpectedError(
            Exception exception) {

        log.error("event=bff.unhandled_exception", exception);

        return ResponseEntity
                .internalServerError()
                .body(Map.of(
                        "timestamp", Instant.now().toString(),
                        "status", 500,
                        "error", "Internal BFF error",
                        "message", "An unexpected error occurred"
                ));
    }
}
