package dev.leilaalgarve.jogoacoes.email.client;

import dev.leilaalgarve.jogoacoes.email.client.api.EmailsApi;
import dev.leilaalgarve.jogoacoes.email.client.api.TemplatesApi;
import dev.leilaalgarve.jogoacoes.email.client.api.model.EmailTemplate;
import dev.leilaalgarve.jogoacoes.email.client.api.model.EmailTemplateCreateRequest;
import dev.leilaalgarve.jogoacoes.email.client.api.model.EmailTemplateUpdateRequest;
import dev.leilaalgarve.jogoacoes.email.client.api.model.SendEmailRequest;
import dev.leilaalgarve.jogoacoes.email.client.api.model.TemplatePreviewRequest;
import dev.leilaalgarve.jogoacoes.email.client.api.model.TemplatePreviewResponse;
import dev.leilaalgarve.jogoacoes.email.exception.EmailServiceAuthenticationException;
import dev.leilaalgarve.jogoacoes.email.exception.EmailServiceRejectedException;
import dev.leilaalgarve.jogoacoes.email.exception.EmailServiceUnavailableException;
import dev.leilaalgarve.jogoacoes.email.exception.RecipientDomainRejectedException;
import feign.FeignException;
import feign.RetryableException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * The only class that talks to the Feign client generated from docs/openapi-email-service.yaml
 * (spec 05-034, ArchitectureTest): the rest of app sees app types and app exceptions, never
 * Feign or email-service's DTOs.
 *
 * <p>Retries only idempotent calls (GET, PUT, preview, and POST /emails with its Idempotency-Key
 * since spec 05-059) and only when email-service was unreachable or answered 5xx. 401/404/409/4xx
 * get the same answer on a retry.
 */
@Component
@ConditionalOnProperty("email-service.base-url")
public class EmailServiceGateway {

    static final int MAX_ATTEMPTS = 3;
    static final long RETRY_WAIT_MILLIS = 200;

    private final TemplatesApi templates;
    private final EmailsApi emails;

    EmailServiceGateway(TemplatesApi templates, EmailsApi emails) {
        this.templates = templates;
        this.emails = emails;
    }

    /**
     * Asks email-service to send one e-mail from one of app's templates and returns the id it
     * gave the send (202). Retried like the other idempotent calls (spec 05-059): every attempt
     * carries the same {@code idempotencyKey} and body, so a retry after a lost response gets the
     * same id back and the e-mail is sent once.
     *
     * @param idempotencyKey one per e-mail, chosen by the caller and the same on every call for it
     * @throws RecipientDomainRejectedException when the recipient's domain does not accept e-mail
     */
    public UUID sendEmail(UUID idempotencyKey, String templateName, String recipientEmail,
                          Map<String, Object> templateData) {
        requireName(templateName);
        if (idempotencyKey == null) {
            // Like the template name: it comes from app's own code, so a missing one is a
            // programming error, rejected before any call.
            throw new IllegalArgumentException("Idempotency key must not be null");
        }
        SendEmailRequest request = new SendEmailRequest()
                .templateName(templateName).recipientEmail(recipientEmail).templateData(templateData);
        return retrying(() -> {
            try {
                return emails.sendEmail(idempotencyKey.toString(), request).getBody().getId();
            } catch (FeignException.UnprocessableEntity e) {
                // Spec 05-047: the recipient's domain. POST /emails also answers 422 for a key
                // reused with another body (spec 05-059), but never to app: every attempt of
                // one key sends the same request.
                throw new RecipientDomainRejectedException("email-service rejected the recipient's domain on POST /emails ("
                        + templateName + "): " + e.contentUTF8(), e);
            } catch (FeignException e) {
                throw translate("POST /emails (" + templateName + ")", e);
            }
        });
    }

    public Optional<EmailServiceTemplate> findTemplate(String name) {
        requireName(name);
        return retrying(() -> {
            try {
                EmailTemplate found = templates.getTemplate(name).getBody();
                return Optional.of(new EmailServiceTemplate(found.getName(), found.getSubject(), found.getBody()));
            } catch (FeignException.NotFound notFound) {
                return Optional.empty();
            } catch (FeignException e) {
                throw translate("GET /templates/" + name, e);
            }
        });
    }

    /**
     * Leaves email-service with exactly this template, whether or not it existed: PUT; on 404,
     * POST; if that POST hits 409 (another app instance created it meanwhile), PUT again. Running
     * it twice ends in the same state as running it once.
     */
    public void upsertTemplate(EmailServiceTemplate template) {
        if (template == null) {
            throw new IllegalArgumentException("No template to upsert");
        }
        requireName(template.name());
        if (update(template)) {
            return;
        }
        try {
            templates.createTemplate(new EmailTemplateCreateRequest()
                    .name(template.name()).subject(template.subject()).body(template.body()));
        } catch (FeignException.Conflict createdMeanwhile) {
            if (!update(template)) {
                throw new IllegalStateException("Template " + template.name()
                        + " answered 409 on create and 404 on update", createdMeanwhile);
            }
        } catch (FeignException e) {
            throw translate("POST /templates (" + template.name() + ")", e);
        }
    }

    public TemplatePreview preview(String name, Map<String, Object> variables) {
        requireName(name);
        return retrying(() -> {
            try {
                TemplatePreviewResponse rendered = templates
                        .previewTemplate(name, new TemplatePreviewRequest().variables(variables)).getBody();
                return new TemplatePreview(rendered.getSubject(), rendered.getBody());
            } catch (FeignException e) {
                throw translate("POST /templates/" + name + "/preview", e);
            }
        });
    }

    /** PUT is idempotent, so it is retried; false means the template doesn't exist yet. */
    private boolean update(EmailServiceTemplate template) {
        return retrying(() -> {
            try {
                templates.updateTemplate(template.name(), new EmailTemplateUpdateRequest()
                        .subject(template.subject()).body(template.body()));
                return true;
            } catch (FeignException.NotFound notFound) {
                return false;
            } catch (FeignException e) {
                throw translate("PUT /templates/" + template.name(), e);
            }
        });
    }

    /**
     * Template names come from app's own code (each EmailTemplateSource and OutgoingEmail), so a
     * missing one is a programming error, rejected before any call: unchecked, an empty name
     * would end up in a URL with no template segment, or in a template email-service creates
     * with no name (spec 05-036, D1).
     */
    private static void requireName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Template name must not be null or blank, was: " + name);
        }
    }

    private static <T> T retrying(Supplier<T> idempotentCall) {
        for (int attempt = 1; ; attempt++) {
            try {
                return idempotentCall.get();
            } catch (EmailServiceUnavailableException e) {
                if (attempt >= MAX_ATTEMPTS || !sleepBeforeRetry()) {
                    throw e;
                }
            }
        }
    }

    /** False when the thread was interrupted: whoever interrupted it wants it to stop, not retry. */
    private static boolean sleepBeforeRetry() {
        try {
            Thread.sleep(RETRY_WAIT_MILLIS);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private static RuntimeException translate(String call, FeignException e) {
        if (e instanceof RetryableException || e.status() < 0 || e.status() >= 500) {
            return new EmailServiceUnavailableException("email-service unavailable on " + call
                    + " (status " + e.status() + ")", e);
        }
        if (e.status() == 401) {
            return new EmailServiceAuthenticationException("email-service rejected app's X-API-Key on " + call
                    + " -- check EMAIL_SERVICE_API_KEY", e);
        }
        return new EmailServiceRejectedException("email-service answered " + e.status() + " on " + call
                + ": " + e.contentUTF8(), e);
    }
}
