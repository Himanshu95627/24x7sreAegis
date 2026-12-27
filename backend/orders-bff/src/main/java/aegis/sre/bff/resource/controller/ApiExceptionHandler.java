package aegis.sre.bff.resource.controller;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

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
                        "message", downstreamMessage(exception)
                ));
    }

    /** 4xx messages are written for the caller; 5xx details stay internal. */
    private String downstreamMessage(HttpStatusCodeException exception) {
        String fallback = "The requested operation was rejected by a service";
        if (!exception.getStatusCode().is4xxClientError()) {
            return fallback;
        }
        try {
            JsonNode body = exception.getResponseBodyAs(JsonNode.class);
            return body == null
                    ? fallback
                    : body.path("message").asText(fallback);
        } catch (RuntimeException notJson) {
            return fallback;
        }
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

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            ServletRequestBindingException.class
    })
    public ResponseEntity<Map<String, Object>> handleBadRequest(
            Exception exception) {

        return ResponseEntity
                .badRequest()
                .body(Map.of(
                        "timestamp", Instant.now().toString(),
                        "status", 400,
                        "error", "Bad request",
                        "message", "Malformed request or missing required header"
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
