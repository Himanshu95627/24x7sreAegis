package aegis.sre.payments.resource;


import aegis.sre.payments.core.PaymentService;
import aegis.sre.payments.core.models.AuthorizePaymentCommand;
import aegis.sre.payments.core.models.CreatePaymentCommand;
import aegis.sre.payments.core.models.PaymentResult;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(
            PaymentService paymentService
    ) {
        this.paymentService = paymentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse createPayment(
            @RequestHeader("Idempotency-Key")
            String idempotencyKey,

            @Valid
            @RequestBody
            CreatePaymentRequest request
    ) {

        PaymentResult result =
                paymentService.createPayment(
                        new CreatePaymentCommand(
                                request.orderId(),
                                request.amount(),
                                request.currency(),
                                idempotencyKey
                        )
                );

        return PaymentResponse.from(result);
    }

    @GetMapping("/{paymentId}")
    public PaymentResponse getPayment(
            @PathVariable UUID paymentId
    ) {

        return PaymentResponse.from(
                paymentService.getPayment(paymentId)
        );
    }

    @PostMapping("/{paymentId}/authorize")
    public PaymentResponse authorize(
            @PathVariable UUID paymentId,

            @Valid
            @RequestBody
            AuthorizePaymentRequest request
    ) {

        PaymentResult result =
                paymentService.authorizePayment(
                        paymentId,
                        new AuthorizePaymentCommand(
                                request.outcome()
                        )
                );

        return PaymentResponse.from(result);
    }

    @PostMapping("/{paymentId}/reconcile")
    public PaymentResponse reconcile(
            @PathVariable UUID paymentId
    ) {
        return PaymentResponse.from(
                paymentService.reconcilePayment(paymentId)
        );
    }

    @PostMapping("/{paymentId}/capture")
    public PaymentResponse capture(
            @PathVariable UUID paymentId
    ) {

        return PaymentResponse.from(
                paymentService.capturePayment(
                        paymentId
                )
        );
    }

    @PostMapping("/{paymentId}/refund")
    public PaymentResponse refund(
            @PathVariable UUID paymentId
    ) {

        return PaymentResponse.from(
                paymentService.refundPayment(
                        paymentId
                )
        );
    }
}