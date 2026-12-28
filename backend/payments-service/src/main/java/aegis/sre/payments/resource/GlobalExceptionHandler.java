package aegis.sre.payments.resource;

import aegis.sre.payments.core.domain.exceptions.IdempotencyConflictException;
import aegis.sre.payments.core.domain.exceptions.InvalidPaymentStateException;
import aegis.sre.payments.core.domain.exceptions.PaymentNotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(PaymentNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNotFound(
            PaymentNotFoundException exception
    ) {

        return new ErrorResponse(
                "PAYMENT_NOT_FOUND",
                exception.getMessage(),
                Instant.now()
        );
    }

    @ExceptionHandler(InvalidPaymentStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleInvalidState(
            InvalidPaymentStateException exception
    ) {

        return new ErrorResponse(
                "INVALID_PAYMENT_STATE",
                exception.getMessage(),
                Instant.now()
        );
    }

    @ExceptionHandler(IdempotencyConflictException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleIdempotencyConflict(
            IdempotencyConflictException exception
    ) {

        return new ErrorResponse(
                "IDEMPOTENCY_CONFLICT",
                exception.getMessage(),
                Instant.now()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleValidation(
            MethodArgumentNotValidException exception
    ) {

        List<String> errors =
                exception.getBindingResult()
                        .getFieldErrors()
                        .stream()
                        .map(error ->
                                error.getField()
                                        + ": "
                                        + error.getDefaultMessage()
                        )
                        .toList();

        return new ErrorResponse(
                "VALIDATION_ERROR",
                String.join(", ", errors),
                Instant.now()
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleConstraintViolation(
            ConstraintViolationException exception
    ) {

        return new ErrorResponse(
                "VALIDATION_ERROR",
                exception.getMessage(),
                Instant.now()
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleConcurrentCreate(
            DataIntegrityViolationException exception
    ) {
        log.warn("event=PAYMENT_WRITE_CONFLICT", exception);
        return new ErrorResponse(
                "CONFLICT",
                "Conflicting payment request. Please retry.",
                Instant.now()
        );
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            ServletRequestBindingException.class
    })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleBadRequest(
            Exception exception
    ) {
        return new ErrorResponse(
                "BAD_REQUEST",
                "Malformed request or missing required header",
                Instant.now()
        );
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse handleGeneric(
            Exception exception
    ) {

        log.error("event=UNHANDLED_EXCEPTION", exception);
        return new ErrorResponse(
                "INTERNAL_SERVER_ERROR",
                "An unexpected error occurred",
                Instant.now()
        );
    }

    public record ErrorResponse(
            String code,
            String message,
            Instant timestamp
    ) {
    }
}