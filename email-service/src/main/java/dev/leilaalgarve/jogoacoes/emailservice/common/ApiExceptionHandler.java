package dev.leilaalgarve.jogoacoes.emailservice.common;

import dev.leilaalgarve.jogoacoes.emailservice.api.model.Error;
import dev.leilaalgarve.jogoacoes.emailservice.disposable.DisposableDomainImportAlreadyRunningException;
import dev.leilaalgarve.jogoacoes.emailservice.disposable.DisposableDomainImportNotFoundException;
import dev.leilaalgarve.jogoacoes.emailservice.disposable.DisposableDomainSourceAlreadyExistsException;
import dev.leilaalgarve.jogoacoes.emailservice.disposable.DisposableDomainSourceNotFoundException;
import dev.leilaalgarve.jogoacoes.emailservice.domain.RecipientDomainRejectedException;
import dev.leilaalgarve.jogoacoes.emailservice.send.IdempotencyKeyReusedException;
import dev.leilaalgarve.jogoacoes.emailservice.send.SenderNotConfiguredException;
import dev.leilaalgarve.jogoacoes.emailservice.template.SesUnavailableException;
import dev.leilaalgarve.jogoacoes.emailservice.template.TemplateAlreadyExistsException;
import dev.leilaalgarve.jogoacoes.emailservice.template.TemplateNotFoundException;
import dev.leilaalgarve.jogoacoes.emailservice.template.TemplateRejectedBySesException;
import dev.leilaalgarve.jogoacoes.emailservice.template.TemplateRenderFailedException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ElementKind;
import jakarta.validation.Path;
import org.springframework.core.annotation.AnnotatedMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.util.ReflectionUtils;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.lang.reflect.Method;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(TemplateNotFoundException.class)
    public ResponseEntity<Error> handleTemplateNotFound(TemplateNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new Error().message(ex.getMessage()));
    }

    @ExceptionHandler(TemplateAlreadyExistsException.class)
    public ResponseEntity<Error> handleTemplateAlreadyExists(TemplateAlreadyExistsException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new Error().message(ex.getMessage()));
    }

    @ExceptionHandler(TemplateRejectedBySesException.class)
    public ResponseEntity<Error> handleTemplateRejectedBySes(TemplateRejectedBySesException ex) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(new Error().message(ex.getMessage()));
    }

    @ExceptionHandler(TemplateRenderFailedException.class)
    public ResponseEntity<Error> handleTemplateRenderFailed(TemplateRenderFailedException ex) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(new Error().message(ex.getMessage()));
    }

    /** Spec 05-044: SES unreachable or failing on its side -- the request may succeed later. */
    @ExceptionHandler(SesUnavailableException.class)
    public ResponseEntity<Error> handleSesUnavailable(SesUnavailableException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(new Error().message(ex.getMessage()));
    }

    @ExceptionHandler(SenderNotConfiguredException.class)
    public ResponseEntity<Error> handleSenderNotConfigured(SenderNotConfiguredException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new Error().message(ex.getMessage()));
    }

    /** Spec 05-047/05-048: the recipient's domain does not accept e-mail, or is disposable. */
    @ExceptionHandler(RecipientDomainRejectedException.class)
    public ResponseEntity<Error> handleRecipientDomainRejected(RecipientDomainRejectedException ex) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(new Error().message(ex.getMessage()));
    }

    /** Spec 05-059: the client already used the Idempotency-Key with another request body. */
    @ExceptionHandler(IdempotencyKeyReusedException.class)
    public ResponseEntity<Error> handleIdempotencyKeyReused(IdempotencyKeyReusedException ex) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(new Error().message(ex.getMessage()));
    }

    @ExceptionHandler({DisposableDomainSourceNotFoundException.class, DisposableDomainImportNotFoundException.class})
    public ResponseEntity<Error> handleDisposableDomainNotFound(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new Error().message(ex.getMessage()));
    }

    /** Spec 05-048: the URL is already registered, or an import of the repository is running. */
    @ExceptionHandler({DisposableDomainSourceAlreadyExistsException.class,
            DisposableDomainImportAlreadyRunningException.class})
    public ResponseEntity<Error> handleDisposableDomainConflict(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new Error().message(ex.getMessage()));
    }

    /** Bean Validation on the generated request DTOs (required fields, {@code format: email}). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Error> handleInvalidRequest(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + " " + error.getDefaultMessage())
                .sorted()
                .reduce((a, b) -> a + "; " + b)
                .orElse("Invalid request");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new Error().message(message));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Error> handleUnreadableRequest(HttpMessageNotReadableException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new Error().message("Malformed request body"));
    }

    /** Spec 05-059: a required header left out (Idempotency-Key). */
    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<Error> handleMissingHeader(MissingRequestHeaderException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new Error().message("Missing " + ex.getHeaderName() + " header"));
    }

    /**
     * Spec 05-059: Bean Validation on a header or parameter of a generated API (minLength,
     * maxLength, pattern). The generated interfaces are {@code @Validated}, so it arrives as a
     * ConstraintViolationException naming the Java parameter; a header is reported by its HTTP
     * name, which is what the client sent.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Error> handleInvalidParameter(ConstraintViolationException ex) {
        String message = ex.getConstraintViolations().stream()
                .map(violation -> parameterName(violation) + " " + violation.getMessage())
                .sorted()
                .reduce((a, b) -> a + "; " + b)
                .orElse("Invalid request");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new Error().message(message));
    }

    private static String parameterName(ConstraintViolation<?> violation) {
        Method method = null;
        String name = violation.getPropertyPath().toString();
        for (Path.Node node : violation.getPropertyPath()) {
            if (node.getKind() == ElementKind.METHOD) {
                method = ReflectionUtils.findMethod(violation.getRootBeanClass(), node.getName(),
                        node.as(Path.MethodNode.class).getParameterTypes().toArray(Class<?>[]::new));
            } else if (node.getKind() == ElementKind.PARAMETER) {
                name = node.getName();
                if (method != null) {
                    // AnnotatedMethod: the annotations are on the generated interface, not on the controller.
                    RequestHeader header = new AnnotatedMethod(method)
                            .getMethodParameters()[node.as(Path.ParameterNode.class).getParameterIndex()]
                            .getParameterAnnotation(RequestHeader.class);
                    if (header != null) {
                        // Synthesized by Spring: name() already resolves its alias value().
                        name = header.name() + " header";
                    }
                }
            }
        }
        return name;
    }
}
