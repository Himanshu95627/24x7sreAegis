package aegis.sre.payments.core;


import aegis.sre.payments.core.domain.exceptions.IdempotencyConflictException;
import aegis.sre.payments.core.domain.exceptions.PaymentNotFoundException;
import aegis.sre.payments.core.domain.models.Payment;
import aegis.sre.payments.core.domain.models.Money;
import aegis.sre.payments.core.domain.models.PaymentAttempt;
import aegis.sre.payments.core.models.AuthorizePaymentCommand;
import aegis.sre.payments.core.models.CreatePaymentCommand;
import aegis.sre.payments.core.models.PaymentResult;
import aegis.sre.payments.core.port.PaymentProvider;
import aegis.sre.payments.core.port.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class PaymentService {

    private static final Logger log =
            LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final PaymentProvider paymentProvider;

    public PaymentService(
            PaymentRepository paymentRepository,
            PaymentProvider paymentProvider
    ) {
        this.paymentRepository = paymentRepository;
        this.paymentProvider = paymentProvider;
    }

    public PaymentResult createPayment(
            CreatePaymentCommand command
    ) {

        var existing =
                paymentRepository.findByIdempotencyKey(
                        command.idempotencyKey()
                );

        if (existing.isPresent()) {

            Payment existingPayment = existing.get();

            Money requested = Money.of(command.amount(), command.currency());
            if (!existingPayment.getOrderId().equals(command.orderId())
                    || !existingPayment.getAmount().equals(requested)) {

                throw new IdempotencyConflictException(
                        "Idempotency key already belongs to another payment"
                );
            }

            log.info(
                    "event=PAYMENT_IDEMPOTENT_REPLAY paymentId={} idempotencyKey={}",
                    existingPayment.getId(),
                    command.idempotencyKey()
            );

            return PaymentResult.from(existingPayment);
        }

        Payment payment = Payment.create(
                command.orderId(),
                Money.of(
                        command.amount(),
                        command.currency()
                ),
                command.idempotencyKey()
        );

        Payment saved = paymentRepository.save(payment);

        log.info(
                "event=PAYMENT_CREATED paymentId={} orderId={} amount={} currency={}",
                saved.getId(),
                saved.getOrderId(),
                saved.getAmount().amount(),
                saved.getAmount().currency()
        );

        return PaymentResult.from(saved);
    }

    @Transactional(readOnly = true)
    public PaymentResult getPayment(UUID paymentId) {

        Payment payment = findPayment(paymentId);

        log.debug(
                "event=PAYMENT_FETCHED paymentId={} status={}",
                paymentId,
                payment.getStatus()
        );

        return PaymentResult.from(payment);
    }

    public PaymentResult authorizePayment(
            UUID paymentId,
            AuthorizePaymentCommand command
    ) {

        Payment payment = findPaymentForUpdate(paymentId);

        PaymentAttempt attempt =
                payment.startAuthorization(
                        command.outcome()
                );

        paymentRepository.save(payment);

        log.info(
                "event=PAYMENT_AUTHORIZATION_STARTED paymentId={} attemptId={} outcome={}",
                paymentId,
                attempt.getId(),
                command.outcome()
        );

        PaymentProvider.AuthorizationResult result =
                paymentProvider.authorize(
                        payment.getId(),
                        payment.getAmount().amount(),
                        payment.getAmount().currency().name(),
                        command.outcome()
                );

        if (result.timeout()) {

            payment.authorizationTimedOut(
                    attempt,
                    result.failureReason()
            );

            paymentRepository.save(payment);

            log.warn(
                    "event=PAYMENT_AUTHORIZATION_TIMEOUT paymentId={} attemptId={}",
                    paymentId,
                    attempt.getId()
            );

            return PaymentResult.from(payment);
        }

        if (!result.successful()) {

            payment.authorizationFailed(
                    attempt,
                    result.failureReason()
            );

            paymentRepository.save(payment);

            log.warn(
                    "event=PAYMENT_AUTHORIZATION_FAILED paymentId={} attemptId={} reason={}",
                    paymentId,
                    attempt.getId(),
                    result.failureReason()
            );

            return PaymentResult.from(payment);
        }

        payment.authorize(
                attempt,
                result.providerReference()
        );

        paymentRepository.save(payment);

        log.info(
                "event=PAYMENT_AUTHORIZED paymentId={} attemptId={} providerReference={}",
                paymentId,
                attempt.getId(),
                result.providerReference()
        );

        return PaymentResult.from(payment);
    }

    public PaymentResult reconcilePayment(UUID paymentId) {
        Payment payment = findPaymentForUpdate(paymentId);
        PaymentAttempt attempt = payment.startReconciliation();

        PaymentProvider.AuthorizationResult result =
                paymentProvider.lookupAuthorization(paymentId);

        if (result.timeout()) {
            payment.authorizationTimedOut(attempt, result.failureReason());
        } else if (result.successful()) {
            payment.authorize(attempt, result.providerReference());
        } else {
            payment.authorizationFailed(attempt, result.failureReason());
        }
        paymentRepository.save(payment);

        log.info(
                "event=PAYMENT_RECONCILED paymentId={} attemptId={} status={}",
                paymentId,
                attempt.getId(),
                payment.getStatus()
        );
        return PaymentResult.from(payment);
    }

    public PaymentResult capturePayment(
            UUID paymentId
    ) {

        Payment payment = findPaymentForUpdate(paymentId);

        payment.startCapture();

        paymentRepository.save(payment);

        log.info(
                "event=PAYMENT_CAPTURE_STARTED paymentId={}",
                paymentId
        );

        paymentProvider.capture(
                payment.getProviderReference()
        );

        payment.capture();

        paymentRepository.save(payment);

        log.info(
                "event=PAYMENT_CAPTURED paymentId={} providerReference={}",
                paymentId,
                payment.getProviderReference()
        );

        return PaymentResult.from(payment);
    }

    public PaymentResult refundPayment(
            UUID paymentId
    ) {

        Payment payment = findPaymentForUpdate(paymentId);

        payment.startRefund();

        paymentRepository.save(payment);

        log.info(
                "event=PAYMENT_REFUND_STARTED paymentId={}",
                paymentId
        );

        paymentProvider.refund(
                payment.getProviderReference()
        );

        payment.refund();

        paymentRepository.save(payment);

        log.info(
                "event=PAYMENT_REFUNDED paymentId={} providerReference={}",
                paymentId,
                payment.getProviderReference()
        );

        return PaymentResult.from(payment);
    }

    private Payment findPayment(UUID paymentId) {
        return paymentRepository
                .findById(paymentId)
                .orElseThrow(() -> notFound(paymentId));
    }

    private Payment findPaymentForUpdate(UUID paymentId) {
        return paymentRepository
                .findByIdForUpdate(paymentId)
                .orElseThrow(() -> notFound(paymentId));
    }

    private PaymentNotFoundException notFound(UUID paymentId) {
        log.warn("event=PAYMENT_NOT_FOUND paymentId={}", paymentId);
        return new PaymentNotFoundException(paymentId);
    }
}