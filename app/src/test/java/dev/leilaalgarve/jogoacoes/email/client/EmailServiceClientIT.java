package dev.leilaalgarve.jogoacoes.email.client;

import dev.leilaalgarve.jogoacoes.JogoAcoesApplication;
import dev.leilaalgarve.jogoacoes.email.EmailSender;
import dev.leilaalgarve.jogoacoes.email.OutgoingEmail;
import dev.leilaalgarve.jogoacoes.email.SentEmail;
import dev.leilaalgarve.jogoacoes.email.SentEmailRepository;
import dev.leilaalgarve.jogoacoes.email.client.api.EmailsApiClient;
import dev.leilaalgarve.jogoacoes.email.client.api.TemplatesApiClient;
import dev.leilaalgarve.jogoacoes.email.exception.EmailServiceAuthenticationException;
import dev.leilaalgarve.jogoacoes.email.exception.EmailServiceRejectedException;
import dev.leilaalgarve.jogoacoes.email.exception.EmailServiceUnavailableException;
import dev.leilaalgarve.jogoacoes.email.exception.RecipientDomainRejectedException;
import jakarta.validation.ConstraintViolationException;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.openfeign.FeignClientBuilder;
import org.springframework.context.ApplicationContext;
import org.springframework.test.annotation.DirtiesContext;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static dev.leilaalgarve.jogoacoes.common.testsupport.TestEmails.unique;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Exercises the Feign client against the real email-service docker-compose.yml starts (spec
 * 05-034, T006), not a mock HTTP server: the real contract, the real X-API-Key validation (test
 * key of client jogo-acoes, spec 05-030) and SES on LocalStack behind it. Needs the whole
 * Compose infrastructure up -- db, localstack (with email-lambda) and email-service, with the test
 * key restored (scripts/test-api-key.sh); missing infrastructure is an error, never a skip
 * (constitution, "Testes exigem a infraestrutura de pé").
 */
@SpringBootTest(properties = {
        "email-service.base-url=" + EmailServiceClientIT.EMAIL_SERVICE_URL,
        "email.sender=email-service"})
// The only class with this configuration: closing its context frees its database connections
// for the rest of the suite (each cached context keeps a pool of its own).
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class EmailServiceClientIT {

    static final String EMAIL_SERVICE_URL = "http://localhost:8082/api";

    /** LocalStack, where email-lambda hands each e-mail to SES. */
    private static final String SES_STORE = "http://localhost:4566/_aws/ses";

    /** The sender scripts/test-api-key.sh configures for client jogo-acoes. */
    private static final String SENDER = "no-reply@jogo-acoes.example";

    @Autowired
    private EmailSender emailSender;

    @Autowired
    private SentEmailRepository sentEmailRepository;

    @Autowired
    private EmailServiceGateway gateway;

    @Autowired
    private EmailTemplateSynchronizer synchronizer;

    @Autowired
    private ApplicationContext context;

    @Test
    void startingAppRegistersEveryTemplateInEmailService() {
        // The synchronizer already ran on ApplicationReadyEvent, while this context started.
        for (EmailServiceTemplate expected : synchronizer.templates()) {
            assertThat(gateway.findTemplate(expected.name())).contains(expected);
        }
    }

    @Test
    void synchronizingAgainLeavesEmailServiceInTheSameState() {
        // given
        List<EmailServiceTemplate> expected = synchronizer.templates();

        // when
        synchronizer.synchronize();
        synchronizer.synchronize();

        // then
        for (EmailServiceTemplate template : expected) {
            assertThat(gateway.findTemplate(template.name())).contains(template);
        }
    }

    @Test
    void repeatingTheSameUpdateGivesTheSameResult() {
        // given
        EmailServiceTemplate loginLink = templateNamed("login-link");

        // when
        gateway.upsertTemplate(loginLink);
        gateway.upsertTemplate(loginLink);

        // then
        assertThat(gateway.findTemplate("login-link")).contains(loginLink);
    }

    @Test
    void previewIsRenderedBySesAndCanBeRepeated() {
        // given
        Map<String, Object> variables = Map.of(
                "name", "Ana", "competitionName", "Copa de Inverno", "link", "https://jogo-acoes.example/login-links/abc");

        // when
        TemplatePreview first = gateway.preview("login-link-invite", variables);
        TemplatePreview second = gateway.preview("login-link-invite", variables);

        // then
        assertThat(first).isEqualTo(second);
        assertThat(first.subject()).isEqualTo("Convite para competir em Copa de Inverno");
        assertThat(first.body()).contains("Ana", "Copa de Inverno", "https://jogo-acoes.example/login-links/abc");
    }

    @Test
    void anUnknownTemplateIsNotFound() {
        assertThat(gateway.findTemplate("no-such-template")).isEmpty();
    }

    @Test
    void sendingWithEveryVariableReturnsEmailServiceId() {
        assertThat(gateway.sendEmail(UUID.randomUUID(), "login-link-invite", unique("data"), completeLoginLinkInviteData())).isNotNull();
    }

    @Test
    void sendingWithAnExtraVariableReturnsEmailServiceId() {
        Map<String, Object> data = completeLoginLinkInviteData();
        data.put("notInTheTemplate", "ignored");

        assertThat(gateway.sendEmail(UUID.randomUUID(), "login-link-invite", unique("data"), data)).isNotNull();
    }

    /**
     * Spec 05-059: the second call is what the gateway sends when the first 202 was lost -- the
     * same key and the same body. email-service answers with the send it already has, and the
     * recipient gets one e-mail.
     */
    @Test
    void repeatingASendWithTheSameKeyReturnsTheSameIdAndSendsOneEmail() throws Exception {
        // given
        String recipient = unique("repeat");
        UUID key = UUID.randomUUID();

        // when
        UUID first = gateway.sendEmail(key, "login-link-invite", recipient, completeLoginLinkInviteData());
        UUID second = gateway.sendEmail(key, "login-link-invite", recipient, completeLoginLinkInviteData());

        // then
        assertThat(second).isEqualTo(first);
        assertThat(sentToSes(recipient, Duration.ofSeconds(30))).isPresent();
        Thread.sleep(Duration.ofSeconds(5));
        assertThat(countSentToSes(recipient)).isEqualTo(1);
    }

    /** Spec 05-047: missing.test has no record in the test DNS (docker/dns/test.zone). */
    @Test
    void aRecipientDomainEmailServiceRejectsBecomesItsOwnException() {
        assertThatThrownBy(() -> gateway.sendEmail(UUID.randomUUID(), "login-link-invite",
                "jogador-" + UUID.randomUUID() + "@missing.test", completeLoginLinkInviteData()))
                .isInstanceOf(RecipientDomainRejectedException.class)
                .hasMessageContaining("missing.test");
    }

    static Stream<Arguments> incompleteTemplateData() {
        Map<String, Object> missingCompetitionName = completeLoginLinkInviteData();
        missingCompetitionName.remove("competitionName");
        return Stream.of(
                Arguments.of("empty", Map.of()),
                Arguments.of("null", null),
                Arguments.of("missing competitionName", missingCompetitionName));
    }

    /**
     * Current behavior, not the desired one (spec 05-036, D2): email-service queues the send (202)
     * and rendering only fails later, in email-lambda, so app gets an id for an e-mail that is
     * never delivered. Has to change together with Issue #134.
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("incompleteTemplateData")
    void sendingWithIncompleteDataIsStillAcceptedByEmailService(String description, Map<String, Object> data) {
        assertThat(gateway.sendEmail(UUID.randomUUID(), "login-link-invite", unique("data"), data)).isNotNull();
    }

    @Test
    void upsertingANewTemplateTwiceCreatesItThenUpdatesItToTheSameState() {
        // email-service has no DELETE /templates/{name}: a fresh name every run (spec 05-036).
        EmailServiceTemplate created = new EmailServiceTemplate(
                "coverage-" + UUID.randomUUID(), "Assunto {{name}}", "<p>Olá, {{name}}</p>");

        gateway.upsertTemplate(created);
        assertThat(gateway.findTemplate(created.name())).contains(created);

        gateway.upsertTemplate(created);
        assertThat(gateway.findTemplate(created.name())).contains(created);
    }

    @Test
    void upsertingAnEmptySubjectAndBodyIsRejectedAndLeavesTheTemplateAsItWas() {
        EmailServiceTemplate existing = new EmailServiceTemplate(
                "coverage-" + UUID.randomUUID(), "Assunto", "<p>Corpo</p>");
        gateway.upsertTemplate(existing);

        assertThatThrownBy(() -> gateway.upsertTemplate(new EmailServiceTemplate(existing.name(), "", "")))
                .isInstanceOf(EmailServiceRejectedException.class);
        assertThat(gateway.findTemplate(existing.name())).contains(existing);
    }

    @Test
    void previewWithAnExtraVariableRendersLikeWithout() {
        Map<String, Object> extra = completeLoginLinkInviteData();
        extra.put("notInTheTemplate", "ignored");

        assertThat(gateway.preview("login-link-invite", extra))
                .isEqualTo(gateway.preview("login-link-invite", completeLoginLinkInviteData()));
    }

    static Stream<Arguments> previewDataSesCannotRender() {
        return incompleteTemplateData().filter(arguments -> arguments.get()[1] != null);
    }

    /** 4xx is the same on a retry: rejected at once, faster than a single wait between attempts. */
    @ParameterizedTest(name = "{0}")
    @MethodSource("previewDataSesCannotRender")
    void previewWithIncompleteDataIsRejectedWithoutRetrying(String description, Map<String, Object> data) {
        Instant start = Instant.now();

        assertThatThrownBy(() -> gateway.preview("login-link-invite", data))
                .isInstanceOf(EmailServiceRejectedException.class);
        assertThat(Duration.between(start, Instant.now()))
                .isLessThan(Duration.ofMillis(EmailServiceRetry.RETRY_WAIT_MILLIS));
    }

    /**
     * Current behavior (spec 05-036, P2): the generated client's bean validation (variables is
     * required in docs/openapi-email-service.yaml) rejects it before any call, so the exception
     * is the generated client's, not one of app's EmailService* exceptions.
     */
    @Test
    void previewWithNoVariablesIsRejectedByTheGeneratedClientBeforeCallingEmailService() {
        assertThatThrownBy(() -> gateway.preview("login-link-invite", null))
                .isInstanceOf(ConstraintViolationException.class);
    }

    // Spec 05-036, D1: template names come from app's own code, so a missing one is a
    // programming error, rejected before any call. IllegalArgumentException is never what an
    // answer from email-service turns into, which is what shows no call was made.

    @ParameterizedTest
    @MethodSource("missingNames")
    void findingATemplateWithoutANameIsRejectedBeforeCallingEmailService(String name) {
        assertThatThrownBy(() -> gateway.findTemplate(name)).isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @MethodSource("missingNames")
    void upsertingATemplateWithoutANameIsRejectedBeforeCallingEmailService(String name) {
        EmailServiceTemplate nameless = new EmailServiceTemplate(name, "Assunto", "<p>Corpo</p>");

        assertThatThrownBy(() -> gateway.upsertTemplate(nameless)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void upsertingNoTemplateIsRejectedBeforeCallingEmailService() {
        assertThatThrownBy(() -> gateway.upsertTemplate(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @MethodSource("missingNames")
    void sendingWithoutATemplateNameIsRejectedBeforeCallingEmailService(String name) {
        assertThatThrownBy(() -> gateway.sendEmail(UUID.randomUUID(), name, unique("noname"), completeLoginLinkInviteData()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    /**
     * Spec 05-059: POST /emails is retried like the other idempotent calls. Against an address
     * nothing listens on (the gateway sees the same as with email-service stopped, without
     * stopping it for the rest of this class): every attempt fails at once, so only the waits
     * between attempts make the time.
     */
    @Test
    void sendingIsRetriedWhileEmailServiceIsUnreachable() {
        FeignClientBuilder clients = new FeignClientBuilder(context);
        EmailServiceGateway unreachable = new EmailServiceGateway(
                clients.forType(TemplatesApiClient.class, "unreachable-templates").url("http://localhost:9/api").build(),
                clients.forType(EmailsApiClient.class, "unreachable-emails").url("http://localhost:9/api").build(),
                context.getBean(EmailServiceRetry.class));
        Instant start = Instant.now();

        assertThatThrownBy(() -> unreachable.sendEmail(UUID.randomUUID(), "login-link-invite", unique("down"),
                completeLoginLinkInviteData()))
                .isInstanceOf(EmailServiceUnavailableException.class);
        assertThat(Duration.between(start, Instant.now())).isGreaterThanOrEqualTo(
                Duration.ofMillis((EmailServiceRetry.MAX_ATTEMPTS - 1) * EmailServiceRetry.RETRY_WAIT_MILLIS));
    }

    /** Spec 05-059 (revisao.md, item 3): the key also comes from app's own code. */
    @Test
    void sendingWithoutAnIdempotencyKeyIsRejectedBeforeCallingEmailService() {
        assertThatThrownBy(() -> gateway.sendEmail(null, "login-link-invite", unique("nokey"),
                completeLoginLinkInviteData()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Idempotency key must not be null");
    }

    @ParameterizedTest
    @MethodSource("missingNames")
    void previewingWithoutATemplateNameIsRejectedBeforeCallingEmailService(String name) {
        assertThatThrownBy(() -> gateway.preview(name, completeLoginLinkInviteData()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    static Stream<String> missingNames() {
        return Stream.of("", "   ", null);
    }

    @Test
    void appDoesNotStartWithAnApiKeyEmailServiceRejects() {
        assertThatThrownBy(() -> startAppWith(EMAIL_SERVICE_URL,
                "dak_notARealKeyAtAllxxxxxxxxxxxxxxxxxxxxxxxxxxx"))
                .satisfies(e -> assertThat(causeChain(e)).hasAtLeastOneElementOfType(
                        EmailServiceAuthenticationException.class));
    }

    @Test
    void appFailsFastWhenEmailServiceIsUnreachable() {
        Instant start = Instant.now();

        // Port 9 (discard) is never served here: connection refused on every attempt.
        assertThatThrownBy(() -> startAppWith("http://localhost:9", null))
                .satisfies(e -> assertThat(causeChain(e)).hasAtLeastOneElementOfType(
                        EmailServiceUnavailableException.class));
        assertThat(Duration.between(start, Instant.now())).isLessThan(Duration.ofSeconds(60));
    }

    static Stream<Arguments> everyKindOfEmail() {
        return Stream.of(
                Arguments.of("invite", null, "Copa de Inverno"),
                Arguments.of("registration-link", null, "Copa de Inverno"),
                Arguments.of("login-link", "Ana", null),
                Arguments.of("login-link-invite", "Ana", "Copa de Inverno"),
                Arguments.of("login-link-request", "Ana", "Copa de Inverno"));
    }

    @ParameterizedTest
    @MethodSource("everyKindOfEmail")
    void sendingRecordsEmailServiceIdAndReachesSesWithTheTemplate(String templateName, String name,
            String competitionName) throws Exception {
        // Short qualifier: the local part has to stay within 64 characters (@Email in the generated client).
        // given
        String recipient = unique("send");
        String link = "https://jogo-acoes.example/login-links/" + UUID.randomUUID();

        // when
        emailSender.send(new TestEmail(recipient, link, templateName, variables(name, competitionName, link)));

        // then
        SentEmail recorded = sentEmailRepository.findByLink(link).orElseThrow();
        assertThat(recorded.getEmailServiceId()).isNotNull();
        JSONObject sent = sentToSes(recipient, Duration.ofSeconds(30))
                .orElseThrow(() -> new AssertionError("no e-mail to " + recipient + " reached SES on LocalStack"));
        assertThat(recorded.getTemplate()).isEqualTo(templateName);
        assertThat(sent.getString("Template")).isEqualTo("jogo-acoes__" + templateName);
        assertThat(new JSONObject(sent.getString("TemplateData")).getString("link")).isEqualTo(link);
    }

    /** Polls LocalStack's own SES store: email-lambda sends asynchronously, off the queue. */
    private static Optional<JSONObject> sentToSes(String recipient, Duration timeout) throws Exception {
        Instant deadline = Instant.now().plus(timeout);
        while (Instant.now().isBefore(deadline)) {
            List<JSONObject> sent = sesMessagesTo(recipient);
            if (!sent.isEmpty()) {
                return Optional.of(sent.getFirst());
            }
            Thread.sleep(500);
        }
        return Optional.empty();
    }

    private static int countSentToSes(String recipient) throws Exception {
        return sesMessagesTo(recipient).size();
    }

    private static List<JSONObject> sesMessagesTo(String recipient) throws Exception {
        URI uri = URI.create(SES_STORE + "?email=" + URLEncoder.encode(SENDER, StandardCharsets.UTF_8));
        HttpResponse<String> response = HttpClient.newHttpClient().send(HttpRequest.newBuilder(uri).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        JSONArray messages = new JSONObject(response.body()).getJSONArray("messages");
        List<JSONObject> sent = new java.util.ArrayList<>();
        for (int i = 0; i < messages.length(); i++) {
            JSONObject message = messages.getJSONObject(i);
            JSONArray to = message.getJSONObject("Destination").getJSONArray("ToAddresses");
            if (to.length() > 0 && recipient.equals(to.getString(0))) {
                sent.add(message);
            }
        }
        return sent;
    }

    /** A whole app of its own: the startup sync is what has to fail. */
    private static void startAppWith(String baseUrl, String apiKey) {
        // Command-line arguments, not builder properties: those are defaults, and the test
        // application.yml's own email-service.api-key would win over them.
        List<String> args = new java.util.ArrayList<>(List.of("--server.port=0", "--email-service.base-url=" + baseUrl));
        if (apiKey != null) {
            args.add("--email-service.api-key=" + apiKey);
        }
        new SpringApplicationBuilder(JogoAcoesApplication.class).run(args.toArray(String[]::new)).close();
    }

    private static List<Throwable> causeChain(Throwable e) {
        List<Throwable> chain = new java.util.ArrayList<>();
        for (Throwable t = e; t != null && !chain.contains(t); t = t.getCause()) {
            chain.add(t);
        }
        return chain;
    }

    /** Every variable login-link-invite renders. */
    private static Map<String, Object> completeLoginLinkInviteData() {
        return new java.util.HashMap<>(Map.of(
                "name", "Ana", "competitionName", "Copa de Inverno", "link", "https://jogo-acoes.example/login-links/abc"));
    }

    /**
     * Spec 05-061: which template each situation picks is the clients' job (CompetitionEmailTest,
     * LoginLinkEmailTest); here any OutgoingEmail with a registered template name will do.
     */
    private record TestEmail(String recipient, String link, String templateName, Map<String, Object> templateData)
            implements OutgoingEmail {
        @Override
        public Long userId() {
            return null;
        }
    }

    private static Map<String, Object> variables(String name, String competitionName, String link) {
        Map<String, Object> data = new java.util.HashMap<>(Map.of("link", link));
        if (name != null) {
            data.put("name", name);
        }
        if (competitionName != null) {
            data.put("competitionName", competitionName);
        }
        return data;
    }

    private EmailServiceTemplate templateNamed(String name) {
        return synchronizer.templates().stream()
                .filter(template -> template.name().equals(name))
                .findFirst().orElseThrow();
    }
}
