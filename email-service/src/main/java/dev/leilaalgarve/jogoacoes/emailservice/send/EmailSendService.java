package dev.leilaalgarve.jogoacoes.emailservice.send;

import dev.leilaalgarve.jogoacoes.emailservice.api.model.SendEmailRequest;
import dev.leilaalgarve.jogoacoes.emailservice.domain.RecipientDomainVerifier;
import dev.leilaalgarve.jogoacoes.emailservice.template.TemplateReference;
import dev.leilaalgarve.jogoacoes.emailservice.template.TemplateService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.SerializationFeature;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Accepts one e-mail built from one of the client's own templates (spec 05-031). Nothing is
 * rendered, sent or published here: the checks a client can fix (sender configured, template
 * exists, recipient's domain accepts e-mail) answer right away, and the send is recorded as
 * PENDING. {@link EmailQueuePublisher} puts it on the send queue in the background (spec 05-046),
 * so neither SQS nor SES being down fails this call.
 *
 * <p>The recipient's domain is checked last, after sender and template (specs 05-047 and 05-048):
 * a request those reject never reaches DNS, and a rejected domain records and queues nothing.
 *
 * <p>Spec 05-059: idempotent with the client's Idempotency-Key, checked before everything else. A
 * repeat of an accepted send gets that send's id back, even if sender, template or domain would
 * now answer otherwise; the same key with another request body is refused. A refused request
 * records nothing, so it does not keep its key.
 */
@Service
public class EmailSendService {

    private final ClientSenderRepository senderRepository;
    private final EmailSendRepository sendRepository;
    private final TemplateService templateService;
    private final RecipientDomainVerifier recipientDomainVerifier;
    private final ObjectMapper objectMapper;
    private final TransactionTemplate transaction;

    public EmailSendService(ClientSenderRepository senderRepository, EmailSendRepository sendRepository,
                            TemplateService templateService, RecipientDomainVerifier recipientDomainVerifier,
                            ObjectMapper objectMapper, PlatformTransactionManager transactionManager) {
        this.senderRepository = senderRepository;
        this.sendRepository = sendRepository;
        this.templateService = templateService;
        this.recipientDomainVerifier = recipientDomainVerifier;
        this.objectMapper = objectMapper;
        this.transaction = new TransactionTemplate(transactionManager);
    }

    /**
     * @throws IdempotencyKeyReusedException when the client already used the key for another request
     */
    public UUID send(String clientId, String idempotencyKey, SendEmailRequest request) {
        Map<String, Object> templateData = request.getTemplateData() == null ? Map.of() : request.getTemplateData();
        String requestHash = requestHash(request.getTemplateName(), request.getRecipientEmail(), templateData);
        Optional<UUID> repeated = repeatedSend(clientId, idempotencyKey, requestHash);
        if (repeated.isPresent()) {
            return repeated.get();
        }
        try {
            return transaction.execute(status -> record(clientId, idempotencyKey, requestHash, request, templateData));
        } catch (DataIntegrityViolationException e) {
            // A simultaneous request with the same key committed first: the unique index on
            // (client_id, idempotency_key) made this INSERT wait for it and then refused it. Its
            // row is read in a transaction of its own and answered like any repeat. Without such a
            // row, the violation was something else.
            return repeatedSend(clientId, idempotencyKey, requestHash).orElseThrow(() -> e);
        }
    }

    /** The id of the send already recorded with this key, if the request is the same. */
    private Optional<UUID> repeatedSend(String clientId, String idempotencyKey, String requestHash) {
        return sendRepository.findByClientIdAndIdempotencyKey(clientId, idempotencyKey).map(existing -> {
            if (!existing.getRequestHash().equals(requestHash)) {
                throw new IdempotencyKeyReusedException();
            }
            return existing.getId();
        });
    }

    /** saveAndFlush: the unique index answers inside {@link #send}, not at a later commit. */
    private UUID record(String clientId, String idempotencyKey, String requestHash, SendEmailRequest request,
                        Map<String, Object> templateData) {
        ClientSender sender = senderRepository.findById(clientId).orElseThrow(SenderNotConfiguredException::new);
        TemplateReference template = templateService.reference(clientId, request.getTemplateName());
        recipientDomainVerifier.verify(request.getRecipientEmail());

        EmailSend send = sendRepository.saveAndFlush(new EmailSend(clientId, idempotencyKey, requestHash,
                template.id(), request.getRecipientEmail(), sender.getAddress(), template.sesTemplateName(),
                objectMapper.writeValueAsString(templateData), Instant.now()));
        return send.getId();
    }

    /**
     * Spec 05-059: SHA-256, in hexadecimal, of the request as JSON with every map's keys sorted --
     * the same templateData sent in another key order is the same request. A missing templateData
     * counts as an empty one, as it is recorded.
     */
    private String requestHash(String templateName, String recipientEmail, Map<String, Object> templateData) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("templateName", templateName);
        body.put("recipientEmail", recipientEmail);
        body.put("templateData", templateData);
        byte[] json = objectMapper.writer().with(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS)
                .writeValueAsString(body).getBytes(StandardCharsets.UTF_8);
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(json));
        } catch (NoSuchAlgorithmException e) {
            // Every Java platform is required to provide SHA-256 (MessageDigest's Javadoc).
            throw new IllegalStateException(e);
        }
    }
}
