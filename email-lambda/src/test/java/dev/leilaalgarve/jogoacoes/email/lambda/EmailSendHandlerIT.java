package dev.leilaalgarve.jogoacoes.email.lambda;

import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.CreateTemplateRequest;
import software.amazon.awssdk.services.ses.model.MessageTag;
import software.amazon.awssdk.services.ses.model.Template;
import software.amazon.awssdk.services.ses.model.VerifyEmailIdentityRequest;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.CreateQueueRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.StreamSupport;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * Exercises the handler against the LocalStack brought up before the suite (localhost:4566, spec
 * 05-053: no test starts a container) -- fails without it (memory/constitution.md, "Testes exigem a
 * infraestrutura de pé"). That LocalStack is shared with the docker environment, so every test
 * uses its own sender, template and this suite's own DLQ.
 *
 * <p>Spec 05-031, T003: a queue message names a template already on SES, the client's sender
 * address and the template data; the handler turns it into a {@code SendTemplatedEmail}. What
 * LocalStack actually received is read back from its own SES store ({@code GET /_aws/ses}), not
 * from a mocked client -- except the message tags, which that store doesn't keep and
 * {@link SentRequestRecorder} records on the way out. LocalStack, like real SES in sandbox mode, only accepts a verified sender
 * and an existing template, so each test verifies its sender and creates its template first.
 */
@QuarkusTest
class EmailSendHandlerIT {

    @Inject
    EmailSendHandler handler;

    @Inject
    ObjectMapper objectMapper;

    @Inject
    SesClient sesClient;

    @Inject
    SqsClient sqsClient;

    @ConfigProperty(name = "quarkus.ses.endpoint-override")
    String sesEndpoint;

    @ConfigProperty(name = "email.dlq-name")
    String dlqName;

    @Test
    void sendsTheTemplateFromTheClientSenderWithTheCorrelationIdTag() throws Exception {
        // given
        String sender = "no-reply+" + UUID.randomUUID() + "@client-a.example";
        String recipient = "success+player@simulator.amazonses.com";
        String templateName = "client-a__welcome-" + UUID.randomUUID();
        String correlationId = UUID.randomUUID().toString();
        verify(sender);
        createTemplate(templateName);

        // when
        handler.handleRequest(eventWith(message(correlationId, sender, recipient, templateName,
                Map.of("name", "Ada"))), null);

        // then
        JsonNode sent = singleMessageSentBy(sender);
        assertThat(sent.get("Source").asText()).isEqualTo(sender);
        assertThat(sent.get("Destination").get("ToAddresses").get(0).asText()).isEqualTo(recipient);
        assertThat(sent.get("Template").asText()).isEqualTo(templateName);
        assertThat(objectMapper.readTree(sent.get("TemplateData").asText()))
                .isEqualTo(objectMapper.readTree("{\"name\":\"Ada\"}"));
        assertThat(SentRequestRecorder.sentFrom(sender).orElseThrow().tags())
                .containsExactly(MessageTag.builder().name("correlationId").value(correlationId).build());
    }

    @Test
    void sendsAnEmptyObjectWhenTheMessageHasNoTemplateData() throws Exception {
        // given
        String sender = "no-reply+" + UUID.randomUUID() + "@client-a.example";
        String templateName = "client-a__welcome-" + UUID.randomUUID();
        verify(sender);
        createTemplate(templateName);

        // when
        handler.handleRequest(eventWith(message(UUID.randomUUID().toString(), sender,
                "success+player@simulator.amazonses.com", templateName, null)), null);

        // then
        JsonNode sent = singleMessageSentBy(sender);
        assertThat(objectMapper.readTree(sent.get("TemplateData").asText())).isEqualTo(objectMapper.createObjectNode());
    }

    /** Spec 05-046: SES does not have the template -- the DLQ says so, and the invocation succeeds. */
    @Test
    void sendsAMissingTemplateToTheDeadLetterQueue() {
        // given
        String sender = "no-reply+" + UUID.randomUUID() + "@client-a.example";
        String correlationId = UUID.randomUUID().toString();
        verify(sender);
        String dlqUrl = emptyDeadLetterQueue();
        SQSEvent event = eventWith(message(correlationId, sender, "success+player@simulator.amazonses.com",
                "client-a__missing-" + UUID.randomUUID(), Map.of("name", "Ada")));

        // when
        Throwable thrown = catchThrowable(() -> handler.handleRequest(event, null));

        // then
        assertThat(thrown).doesNotThrowAnyException();
        Message dead = singleMessageOn(dlqUrl);
        assertThat(dead.body()).isEqualTo(event.getRecords().get(0).getBody());
        assertThat(dead.messageAttributes().get("errorType").stringValue()).isEqualTo("TEMPLATE_MISSING");
        assertThat(dead.messageAttributes().get("errorMessage").stringValue()).isNotBlank();
    }

    /** Spec 05-046: SES refuses an unverified sender for good -- SES_REJECTED on the DLQ. */
    @Test
    void sendsARejectedEmailToTheDeadLetterQueue() {
        // given
        String templateName = "client-a__welcome-" + UUID.randomUUID();
        createTemplate(templateName);
        String dlqUrl = emptyDeadLetterQueue();
        SQSEvent event = eventWith(message(UUID.randomUUID().toString(),
                "unverified+" + UUID.randomUUID() + "@client-a.example", "success+player@simulator.amazonses.com",
                templateName, Map.of("name", "Ada")));

        // when
        Throwable thrown = catchThrowable(() -> handler.handleRequest(event, null));

        // then
        assertThat(thrown).doesNotThrowAnyException();
        assertThat(singleMessageOn(dlqUrl).messageAttributes().get("errorType").stringValue())
                .isEqualTo("SES_REJECTED");
    }

    /** Spec 05-046: SES does not answer -- SES_UNAVAILABLE on the DLQ, the invocation succeeds. */
    @Test
    void sendsAnUnreachableSesToTheDeadLetterQueue() throws Exception {
        // given
        String dlqUrl = emptyDeadLetterQueue();
        EmailSendHandler unreachable = new EmailSendHandler();
        unreachable.objectMapper = objectMapper;
        unreachable.sqsClient = sqsClient;
        unreachable.dlqName = dlqName;
        Throwable thrown;
        try (java.net.ServerSocket socket = new java.net.ServerSocket(0);
             SesClient deadSes = SesClient.builder()
                     .endpointOverride(URI.create("http://localhost:" + socket.getLocalPort()))
                     .region(software.amazon.awssdk.regions.Region.US_EAST_1)
                     .credentialsProvider(software.amazon.awssdk.auth.credentials.AnonymousCredentialsProvider.create())
                     .overrideConfiguration(c -> c.apiCallTimeout(java.time.Duration.ofSeconds(2)))
                     .build()) {
            socket.close();
            unreachable.sesClient = deadSes;
            SQSEvent event = eventWith(message(UUID.randomUUID().toString(), "no-reply@client-a.example",
                    "player@example.com", "client-a__welcome", Map.of()));

            // when
            thrown = catchThrowable(() -> unreachable.handleRequest(event, null));
        }

        // then
        assertThat(thrown).doesNotThrowAnyException();
        assertThat(singleMessageOn(dlqUrl).messageAttributes().get("errorType").stringValue())
                .isEqualTo("SES_UNAVAILABLE");
    }

    @Test
    void rejectsAMessageWithoutATemplateName() {
        // given
        SQSEvent event = eventWith(message(UUID.randomUUID().toString(), "no-reply@client-a.example",
                "player@example.com", null, Map.of()));

        // when
        Throwable thrown = catchThrowable(() -> handler.handleRequest(event, null));

        // then
        assertThat(thrown)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("templateName");
    }

    @Test
    void rejectsAMessageWithoutASenderAddress() {
        // given
        SQSEvent event = eventWith(message(UUID.randomUUID().toString(), null,
                "player@example.com", "client-a__welcome", Map.of()));

        // when
        Throwable thrown = catchThrowable(() -> handler.handleRequest(event, null));

        // then
        assertThat(thrown)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("senderAddress");
    }

    @Test
    void rejectsTheOldRenderedMessage() {
        // given
        // Spec 05-031: subject/body already rendered is no longer a valid message.
        SQSEvent event = eventWith(Map.of("schemaVersion", "1", "correlationId", UUID.randomUUID().toString(),
                "recipientEmail", "player@example.com", "subject", "Assunto", "body", "<p>Corpo</p>"));

        // when
        Throwable thrown = catchThrowable(() -> handler.handleRequest(event, null));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsAMalformedMessage() {
        // given
        SQSEvent.SQSMessage message = new SQSEvent.SQSMessage();
        message.setBody("not-json");
        SQSEvent event = new SQSEvent();
        event.setRecords(List.of(message));

        // when
        Throwable thrown = catchThrowable(() -> handler.handleRequest(event, null));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    private String emptyDeadLetterQueue() {
        String url = sqsClient.createQueue(CreateQueueRequest.builder().queueName(dlqName).build()).queueUrl();
        List<Message> left;
        while (!(left = sqsClient.receiveMessage(ReceiveMessageRequest.builder().queueUrl(url)
                .maxNumberOfMessages(10).build()).messages()).isEmpty()) {
            left.forEach(m -> sqsClient.deleteMessage(DeleteMessageRequest.builder().queueUrl(url)
                    .receiptHandle(m.receiptHandle()).build()));
        }
        return url;
    }

    private Message singleMessageOn(String queueUrl) {
        List<Message> messages = sqsClient.receiveMessage(ReceiveMessageRequest.builder()
                .queueUrl(queueUrl)
                .maxNumberOfMessages(10)
                .waitTimeSeconds(2)
                .messageAttributeNames("All")
                .build()).messages();
        assertThat(messages).hasSize(1);
        return messages.get(0);
    }

    private void verify(String sender) {
        sesClient.verifyEmailIdentity(VerifyEmailIdentityRequest.builder().emailAddress(sender).build());
    }

    private void createTemplate(String templateName) {
        sesClient.createTemplate(CreateTemplateRequest.builder()
                .template(Template.builder()
                        .templateName(templateName)
                        .subjectPart("Welcome, {{name}}")
                        .htmlPart("<p>Hello {{name}}</p>")
                        .build())
                .build());
    }

    /** The message shape email-service publishes (its EmailQueueMessage); null fields are left out. */
    private static Map<String, Object> message(String correlationId, String senderAddress, String recipientEmail,
                                               String templateName, Map<String, Object> templateData) {
        Map<String, Object> message = new HashMap<>();
        message.put("schemaVersion", "1");
        message.put("correlationId", correlationId);
        putIfPresent(message, "senderAddress", senderAddress);
        putIfPresent(message, "recipientEmail", recipientEmail);
        putIfPresent(message, "templateName", templateName);
        putIfPresent(message, "templateData", templateData);
        return message;
    }

    private static void putIfPresent(Map<String, Object> message, String key, Object value) {
        if (value != null) {
            message.put(key, value);
        }
    }

    private SQSEvent eventWith(Map<String, Object> payload) {
        SQSEvent.SQSMessage message = new SQSEvent.SQSMessage();
        try {
            message.setBody(objectMapper.writeValueAsString(payload));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        SQSEvent event = new SQSEvent();
        event.setRecords(List.of(message));
        return event;
    }

    /** LocalStack's own record of what SES was asked to send from {@code sender}. */
    private JsonNode singleMessageSentBy(String sender) throws Exception {
        HttpResponse<String> response = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(URI.create(sesEndpoint + "/_aws/ses?email="
                        + URLEncoder.encode(sender, StandardCharsets.UTF_8))).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertThat(response.statusCode()).isEqualTo(200);
        List<JsonNode> messages = StreamSupport.stream(
                objectMapper.readTree(response.body()).get("messages").spliterator(), false).toList();
        assertThat(messages).hasSize(1);
        return messages.get(0);
    }
}
