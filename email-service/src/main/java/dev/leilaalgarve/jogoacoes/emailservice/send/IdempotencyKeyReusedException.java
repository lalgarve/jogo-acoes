package dev.leilaalgarve.jogoacoes.emailservice.send;

/**
 * Spec 05-059: the client already used this Idempotency-Key for a send with a different request
 * body. Answered with 422.
 */
public class IdempotencyKeyReusedException extends RuntimeException {

    public IdempotencyKeyReusedException() {
        super("Idempotency-Key already used with a different request");
    }
}
