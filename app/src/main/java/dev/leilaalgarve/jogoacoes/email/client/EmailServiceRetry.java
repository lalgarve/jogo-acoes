package dev.leilaalgarve.jogoacoes.email.client;

import dev.leilaalgarve.jogoacoes.email.exception.EmailServiceUnavailableException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

/**
 * Repeats a call to email-service while it is unavailable. A bean of its own because
 * {@link Retryable} works through a proxy: on a method of EmailServiceGateway called by the
 * gateway itself, it would have no effect.
 *
 * <p>When the thread is interrupted during the wait, Spring makes no further attempt and throws
 * the last attempt's exception, with the interrupt flag set.
 */
@Component
@ConditionalOnProperty("email-service.base-url")
class EmailServiceRetry {

    static final int MAX_ATTEMPTS = 3;
    static final long RETRY_WAIT_MILLIS = 200;

    /** Only for idempotent calls: after a lost response, the call is made again. */
    @Retryable(includes = EmailServiceUnavailableException.class,
            maxRetries = MAX_ATTEMPTS - 1, delay = RETRY_WAIT_MILLIS)
    <T> T retrying(Supplier<T> idempotentCall) {
        return idempotentCall.get();
    }
}
