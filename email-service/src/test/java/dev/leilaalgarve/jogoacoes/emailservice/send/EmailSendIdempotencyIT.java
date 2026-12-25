package dev.leilaalgarve.jogoacoes.emailservice.send;

import dev.leilaalgarve.apikey.core.ApiKey;
import dev.leilaalgarve.apikey.core.ApiKeyFormat;
import dev.leilaalgarve.apikey.core.ApiKeyHasher;
import dev.leilaalgarve.apikey.core.ApiKeyRepository;
import dev.leilaalgarve.jogoacoes.emailservice.api.model.SendEmailRequest;
import dev.leilaalgarve.jogoacoes.emailservice.common.testsupport.SendQueue;
import dev.leilaalgarve.jogoacoes.emailservice.common.testsupport.TemplateCleanupHooks;
import dev.leilaalgarve.jogoacoes.emailservice.template.EmailTemplateRepository;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import software.amazon.awssdk.services.ses.SesClient;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * Spec 05-059: POST /emails is idempotent with the Idempotency-Key header, scoped to the calling
 * client. Against the real server, PostgreSQL (the unique index decides between simultaneous
 * requests) and the LocalStack send queue (a repeat publishes nothing more).
 *
 * <p>Rows are counted with plain SQL, by recipient: the test does not depend on the repository
 * methods the spec adds.
 *
 * <p>The cases after {@link #theRepeatOfAnAcceptedSendIgnoresASenderRemovedSince} came from the
 * review of the generated code (revisao.md, items 1 and 2).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class EmailSendIdempotencyIT {

    private static final String TEST_KEY = "dak_IpfF8aaAizW6r1rSC59yi6BwMs4ox3GQDPiAWamRucU";
    private static final String CLIENT = "jogo-acoes";
    private static final String OTHER_CLIENT = "idempotency-other-client";
    private static final SecureRandom RANDOM = new SecureRandom();

    @LocalServerPort
    private int port;

    @Autowired
    private SendQueue sendQueue;

    @Autowired
    private ClientSenderRepository senderRepository;

    @Autowired
    private EmailSendRepository sendRepository;

    @Autowired
    private EmailTemplateRepository templateRepository;

    @Autowired
    private ApiKeyRepository apiKeyRepository;

    @Autowired
    private ApiKeyHasher apiKeyHasher;

    @Autowired
    private SesClient sesClient;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EmailSendService sendService;

    private final List<Long> issuedKeyIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        cleanUp();
        sendQueue.ensureExists();
        sendQueue.drain();
        if (!senderRepository.existsById(CLIENT)) {
            senderRepository.save(new ClientSender(CLIENT, "no-reply@jogo-acoes.example", Instant.now()));
        }
        createTemplate(TEST_KEY, "welcome");
    }

    @AfterEach
    void cleanUp() {
        new TemplateCleanupHooks(sendRepository, templateRepository, sesClient).cleanUp();
        apiKeyRepository.deleteAllById(issuedKeyIds);
        issuedKeyIds.clear();
        if (senderRepository.existsById(OTHER_CLIENT)) {
            senderRepository.deleteById(OTHER_CLIENT);
        }
    }

    @Test
    void repeatingTheSameRequestWithTheSameKeyGivesTheSameSendAndQueuesItOnce() {
        // given
        String recipient = unique("repeat");
        String key = UUID.randomUUID().toString();

        // when
        Response first = send(TEST_KEY, key, body("welcome", recipient, "Ada"));
        Response second = send(TEST_KEY, key, body("welcome", recipient, "Ada"));

        // then
        assertThat(first.statusCode()).isEqualTo(202);
        assertThat(second.statusCode()).isEqualTo(202);
        String id = first.jsonPath().getString("id");
        assertThat(second.jsonPath().getString("id")).isEqualTo(id);
        assertThat(sendsTo(recipient)).isEqualTo(1);
        assertThat(sendQueue.receiveAll(5)).extracting(m -> m.get("correlationId").asString())
                .containsExactly(id);
    }

    @Test
    void theSameTemplateDataInAnotherOrderIsTheSameRequest() {
        // given
        String recipient = unique("order");
        String key = UUID.randomUUID().toString();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("name", "Ada");
        data.put("link", "https://example.com/x");
        Map<String, Object> reversed = new LinkedHashMap<>();
        reversed.put("link", "https://example.com/x");
        reversed.put("name", "Ada");

        // when
        Response first = send(TEST_KEY, key, Map.of("templateName", "welcome", "recipientEmail", recipient,
                "templateData", data));
        Response second = send(TEST_KEY, key, Map.of("templateName", "welcome", "recipientEmail", recipient,
                "templateData", reversed));

        // then
        assertThat(first.statusCode()).isEqualTo(202);
        assertThat(second.statusCode()).isEqualTo(202);
        assertThat(second.jsonPath().getString("id")).isEqualTo(first.jsonPath().getString("id"));
        assertThat(sendsTo(recipient)).isEqualTo(1);
    }

    @Test
    void theSameKeyWithAnotherBodyIsRejectedAndRecordsNothing() {
        // given
        String recipient = unique("reused");
        String key = UUID.randomUUID().toString();
        Response first = send(TEST_KEY, key, body("welcome", recipient, "Ada"));

        // when
        Response reused = send(TEST_KEY, key, body("welcome", recipient, "Bia"));

        // then
        assertThat(first.statusCode()).isEqualTo(202);
        assertThat(reused.statusCode()).isEqualTo(422);
        assertThat(reused.jsonPath().getString("message"))
                .isEqualTo("Idempotency-Key already used with a different request");
        assertThat(sendsTo(recipient)).isEqualTo(1);
    }

    @Test
    void anotherClientMayUseTheSameKey() {
        // given
        String otherKey = issueKey(OTHER_CLIENT);
        senderRepository.save(new ClientSender(OTHER_CLIENT, "no-reply@other.example", Instant.now()));
        createTemplate(otherKey, "welcome");
        String recipient = unique("clients");
        String key = UUID.randomUUID().toString();

        // when
        Response mine = send(TEST_KEY, key, body("welcome", recipient, "Ada"));
        Response theirs = send(otherKey, key, body("welcome", recipient, "Ada"));

        // then
        assertThat(mine.statusCode()).isEqualTo(202);
        assertThat(theirs.statusCode()).isEqualTo(202);
        assertThat(theirs.jsonPath().getString("id")).isNotEqualTo(mine.jsonPath().getString("id"));
        assertThat(sendsTo(recipient)).isEqualTo(2);
    }

    @Test
    void withoutTheHeaderTheRequestIsMalformedAndRecordsNothing() {
        // given
        String recipient = unique("noheader");

        // when
        Response response = request(TEST_KEY).body(body("welcome", recipient, "Ada")).when().post("/emails");

        // then
        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getString("message")).contains("Idempotency-Key");
        assertThat(sendsTo(recipient)).isZero();
    }

    @Test
    void aKeyLongerThan255CharactersIsMalformedAndRecordsNothing() {
        // given
        String recipient = unique("longkey");

        // when
        Response response = send(TEST_KEY, "k".repeat(256), body("welcome", recipient, "Ada"));

        // then
        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getString("message")).contains("Idempotency-Key");
        assertThat(sendsTo(recipient)).isZero();
    }

    @Test
    void aRejectedRequestDoesNotKeepItsKey() {
        // given
        String recipient = unique("rejected");
        String key = UUID.randomUUID().toString();
        Response rejected = send(TEST_KEY, key, body("missing-template", recipient, "Ada"));

        // when
        Response accepted = send(TEST_KEY, key, body("welcome", recipient, "Ada"));

        // then
        assertThat(rejected.statusCode()).isEqualTo(404);
        assertThat(accepted.statusCode()).isEqualTo(202);
        assertThat(sendsTo(recipient)).isEqualTo(1);
    }

    @Test
    void simultaneousRequestsWithTheSameKeyRecordOneSend() throws Exception {
        // given
        int requests = 8;
        String recipient = unique("simultaneous");
        String key = UUID.randomUUID().toString();
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(requests);
        try {
            List<CompletableFuture<Response>> responses = new ArrayList<>();
            for (int i = 0; i < requests; i++) {
                responses.add(CompletableFuture.supplyAsync(() -> {
                    awaitQuietly(start);
                    return send(TEST_KEY, key, body("welcome", recipient, "Ada"));
                }, pool));
            }
            // when
            start.countDown();

            // then
            List<String> ids = new ArrayList<>();
            for (CompletableFuture<Response> response : responses) {
                Response done = response.get();
                assertThat(done.statusCode()).isEqualTo(202);
                ids.add(done.jsonPath().getString("id"));
            }
            assertThat(ids).hasSize(requests).containsOnly(ids.getFirst());
            assertThat(sendsTo(recipient)).isEqualTo(1);
        } finally {
            pool.shutdownNow();
        }
    }

    /**
     * The repeat answers what the first request got, even though the same body with a new key is
     * now refused: the key is checked before the sender (plan.md, "Ordem das checagens").
     */
    @Test
    void theRepeatOfAnAcceptedSendIgnoresASenderRemovedSince() {
        // given
        String recipient = unique("sender-removed");
        String key = UUID.randomUUID().toString();
        String first = send(TEST_KEY, key, body("welcome", recipient, "Ada"))
                .then().statusCode(202).extract().jsonPath().getString("id");
        ClientSender sender = senderRepository.findById(CLIENT).orElseThrow();
        senderRepository.deleteById(CLIENT);
        try {
            send(TEST_KEY, UUID.randomUUID().toString(), body("welcome", recipient, "Ada")).then().statusCode(409);

            // when
            Response repeat = send(TEST_KEY, key, body("welcome", recipient, "Ada"));

            // then
            assertThat(repeat.statusCode()).isEqualTo(202);
            assertThat(repeat.jsonPath().getString("id")).isEqualTo(first);
            assertThat(sendsTo(recipient)).isEqualTo(1);
        } finally {
            senderRepository.save(new ClientSender(CLIENT, sender.getAddress(), Instant.now()));
        }
    }

    /** Same as above, with the recipient's domain on a disposable-domain list since (spec 05-048). */
    @Test
    void theRepeatOfAnAcceptedSendIgnoresADomainThatBecameDisposable() {
        // given
        String recipient = unique("disposable");
        String key = UUID.randomUUID().toString();
        String first = send(TEST_KEY, key, body("welcome", recipient, "Ada"))
                .then().statusCode(202).extract().jsonPath().getString("id");
        Long sourceId = jdbcTemplate.queryForObject("INSERT INTO disposable_domain_source (url, description, created_at)"
                        + " VALUES (?, 'spec 05-059 test', now()) RETURNING id", Long.class,
                "https://lists.example/" + UUID.randomUUID());
        jdbcTemplate.update("INSERT INTO disposable_domain (source_id, domain, last_seen_execution_id) VALUES (?, ?, 0)",
                sourceId, recipient.substring(recipient.indexOf('@') + 1));
        try {
            send(TEST_KEY, UUID.randomUUID().toString(), body("welcome", recipient, "Ada")).then().statusCode(422);

            // when
            Response repeat = send(TEST_KEY, key, body("welcome", recipient, "Ada"));

            // then
            assertThat(repeat.statusCode()).isEqualTo(202);
            assertThat(repeat.jsonPath().getString("id")).isEqualTo(first);
            assertThat(sendsTo(recipient)).isEqualTo(1);
        } finally {
            jdbcTemplate.update("DELETE FROM disposable_domain_source WHERE id = ?", sourceId);
        }
    }

    @Test
    void anEmptyKeyIsMalformedAndRecordsNothing() {
        // given
        String recipient = unique("emptykey");

        // when
        Response response = send(TEST_KEY, "", body("welcome", recipient, "Ada"));

        // then
        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getString("message")).contains("Idempotency-Key");
        assertThat(sendsTo(recipient)).isZero();
    }

    /** plan.md, "Chave em branco": refused, like an empty one. */
    @Test
    void aKeyOfOnlySpacesIsMalformedAndRecordsNothing() {
        // given
        String recipient = unique("blankkey");

        // when
        Response response = send(TEST_KEY, "   ", body("welcome", recipient, "Ada"));

        // then
        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getString("message")).contains("Idempotency-Key");
        assertThat(sendsTo(recipient)).isZero();
    }

    /** A missing templateData is recorded as {} (contract), so the two are the same request. */
    @Test
    void aMissingTemplateDataAndAnEmptyOneAreTheSameRequest() {
        // given
        String recipient = unique("nodata");
        String key = UUID.randomUUID().toString();

        // when
        Response first = send(TEST_KEY, key, Map.of("templateName", "welcome", "recipientEmail", recipient));
        Response second = send(TEST_KEY, key, Map.of("templateName", "welcome", "recipientEmail", recipient,
                "templateData", Map.of()));

        // then
        assertThat(first.statusCode()).isEqualTo(202);
        assertThat(second.statusCode()).isEqualTo(202);
        assertThat(second.jsonPath().getString("id")).isEqualTo(first.jsonPath().getString("id"));
        assertThat(sendsTo(recipient)).isEqualTo(1);
    }

    /** The class behind the 422 above: HTTP only shows its message (revisao.md, item 1). */
    @Test
    void theServiceRefusesTheSameKeyWithAnotherBodyWithItsOwnException() {
        // given
        String recipient = unique("service");
        String key = UUID.randomUUID().toString();
        sendService.send(CLIENT, key, new SendEmailRequest().templateName("welcome").recipientEmail(recipient)
                .templateData(Map.of("name", "Ada")));

        // when
        Throwable thrown = catchThrowable(() -> sendService.send(CLIENT, key, new SendEmailRequest().templateName("welcome")
                .recipientEmail(recipient).templateData(Map.of("name", "Bia"))));

        // then
        assertThat(thrown)
                .isInstanceOf(IdempotencyKeyReusedException.class)
                .hasMessage("Idempotency-Key already used with a different request");
        assertThat(sendsTo(recipient)).isEqualTo(1);
    }

    /**
     * The catch for the unique index rethrows any other violation of email_send instead of
     * taking it for a repeat. Called on the service: over HTTP, format: email keeps such an
     * address out (64 characters at most before the @).
     */
    @Test
    void aViolationOfAnotherConstraintIsNotTakenForARepeat() {
        // given
        String recipient = "a".repeat(320) + "@example.com";

        // when
        Throwable thrown = catchThrowable(() -> sendService.send(CLIENT, UUID.randomUUID().toString(), new SendEmailRequest()
                .templateName("welcome").recipientEmail(recipient).templateData(Map.of("name", "Ada"))));

        // then
        assertThat(thrown)
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("value too long");
        assertThat(sendsTo(recipient)).isZero();
    }

    private Response send(String apiKey, String idempotencyKey, Map<String, Object> body) {
        return request(apiKey).header("Idempotency-Key", idempotencyKey).body(body).when().post("/emails");
    }

    private void createTemplate(String apiKey, String name) {
        request(apiKey).body(Map.of("name", name, "subject", "Welcome", "body", "Hi {{name}}"))
                .when().post("/templates").then().statusCode(201);
    }

    private int sendsTo(String recipient) {
        return jdbcTemplate.queryForObject("select count(*) from email_send where recipient_email = ?",
                Integer.class, recipient);
    }

    private String issueKey(String clientName) {
        byte[] entropy = new byte[ApiKeyFormat.ENTROPY_BYTES];
        RANDOM.nextBytes(entropy);
        String plaintext = ApiKeyFormat.PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(entropy);
        issuedKeyIds.add(apiKeyRepository.save(new ApiKey(clientName, apiKeyHasher.hash(plaintext), Instant.now(), null))
                .getId());
        return plaintext;
    }

    private RequestSpecification request(String apiKey) {
        return RestAssured.given().port(port).basePath("/api").contentType("application/json")
                .header("X-API-Key", apiKey);
    }

    private static Map<String, Object> body(String templateName, String recipient, String name) {
        return Map.of("templateName", templateName, "recipientEmail", recipient, "templateData", Map.of("name", name));
    }

    private static String unique(String prefix) {
        return prefix + "-" + UUID.randomUUID() + "@example.com";
    }

    private static void awaitQuietly(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
