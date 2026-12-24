package dev.leilaalgarve.jogoacoes.email.client;

import dev.leilaalgarve.jogoacoes.email.client.api.EmailsApi;
import dev.leilaalgarve.jogoacoes.email.client.api.TemplatesApi;
import dev.leilaalgarve.jogoacoes.email.client.api.model.EmailTemplate;
import dev.leilaalgarve.jogoacoes.email.exception.EmailServiceUnavailableException;
import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.http.ResponseEntity;
import org.springframework.resilience.annotation.EnableResilientMethods;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.when;

/**
 * How many times EmailServiceGateway calls email-service when it keeps answering 503 (spec
 * 05-069, APP-028). The generated client is a mock: a real email-service can't be told to fail a
 * given number of times. EmailServiceClientIntegrationTest covers the calls themselves.
 */
@ExtendWith(MockitoExtension.class)
class EmailServiceGatewayTest {

    @Mock
    private TemplatesApi templates;

    @Mock
    private EmailsApi emails;

    private final AtomicInteger attempts = new AtomicInteger();

    private AnnotationConfigApplicationContext context;
    private EmailServiceGateway gateway;

    /** Gets the gateway from a Spring context, so that annotations on its beans take effect. */
    @BeforeEach
    void startGateway() {
        context = new AnnotationConfigApplicationContext();
        TestPropertyValues.of("email-service.base-url=http://unused.test").applyTo(context);
        context.registerBean(TemplatesApi.class, () -> templates);
        context.registerBean(EmailsApi.class, () -> emails);
        context.register(RetryConfiguration.class, EmailServiceRetry.class, EmailServiceGateway.class);
        context.refresh();
        gateway = context.getBean(EmailServiceGateway.class);
    }

    @AfterEach
    void closeContext() {
        // Also clears the interrupt flag, which would otherwise leak into the next test.
        Thread.interrupted();
        context.close();
    }

    @Test
    void aCallThatFailsTwiceSucceedsOnTheThirdAttempt() {
        // given
        when(templates.getTemplate("login-link")).thenAnswer(call -> {
            if (attempts.incrementAndGet() < 3) {
                throw serviceUnavailable();
            }
            return ResponseEntity.ok(new EmailTemplate().name("login-link").subject("Assunto").body("Corpo"));
        });

        // when
        Optional<EmailServiceTemplate> found = gateway.findTemplate("login-link");

        // then
        assertThat(found).contains(new EmailServiceTemplate("login-link", "Assunto", "Corpo"));
        assertThat(attempts).hasValue(3);
    }

    @Test
    void aCallThatKeepsFailingStopsAfterTheThirdAttempt() {
        // given
        when(templates.getTemplate("login-link")).thenAnswer(call -> {
            attempts.incrementAndGet();
            throw serviceUnavailable();
        });

        // when
        Throwable thrown = catchThrowable(() -> gateway.findTemplate("login-link"));

        // then
        assertThat(thrown).isInstanceOf(EmailServiceUnavailableException.class);
        assertThat(attempts).hasValue(3);
    }

    /**
     * The interrupt arrives before the wait starts instead of in the middle of it, so the test
     * doesn't depend on timing: Thread.sleep throws InterruptedException in both cases.
     */
    @Test
    void anInterruptedWaitGivesUpWithoutAnotherAttempt() {
        // given
        when(templates.getTemplate("login-link")).thenAnswer(call -> {
            attempts.incrementAndGet();
            Thread.currentThread().interrupt();
            throw serviceUnavailable();
        });

        // when
        Throwable thrown = catchThrowable(() -> gateway.findTemplate("login-link"));

        // then
        assertThat(attempts).hasValue(1);
        assertThat(thrown).isInstanceOf(EmailServiceUnavailableException.class);
        assertThat(Thread.currentThread().isInterrupted()).isTrue();
    }

    /**
     * EmailServiceClientConfiguration would bring the real Feign clients along. Not a
     * {@code @Configuration}, so that component scanning never adds it to a real app context.
     */
    @EnableResilientMethods
    static class RetryConfiguration {
    }

    private static FeignException serviceUnavailable() {
        Request request = Request.create(Request.HttpMethod.GET, "http://unused.test/templates/login-link",
                Map.of(), null, new RequestTemplate());
        return new FeignException.ServiceUnavailable("503", request, null, Map.of());
    }
}
