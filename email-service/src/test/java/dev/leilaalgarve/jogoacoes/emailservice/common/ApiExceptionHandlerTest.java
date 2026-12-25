package dev.leilaalgarve.jogoacoes.emailservice.common;

import dev.leilaalgarve.jogoacoes.emailservice.api.model.Error;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.constraints.Size;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Method;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Spec 05-059: the ConstraintViolationException handler with a real Bean Validation run. Over
 * HTTP only the Idempotency-Key header has constraints today (EmailSendIdempotencyIT
 * covers it); a constrained parameter that is not a header keeps its Java name.
 */
class ApiExceptionHandlerTest {

    private final ValidatorFactory validation = Validation.buildDefaultValidatorFactory();

    @AfterEach
    void close() {
        validation.close();
    }

    @Test
    void aConstrainedParameterThatIsNotAHeaderIsNamedByItsJavaName() throws Exception {
        // given
        Method find = Lookup.class.getMethod("find", String.class);
        Set<ConstraintViolation<Lookup>> violations = validation.getValidator().forExecutables()
                .validateParameters(new Lookup(), find, new Object[]{""});

        // when
        ResponseEntity<Error> response = new ApiExceptionHandler()
                .handleInvalidParameter(new ConstraintViolationException(violations));

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getMessage()).isEqualTo("name size must be between 1 and 10");
    }

    static class Lookup {
        public void find(@Size(min = 1, max = 10) String name) {
            // only its signature is validated
        }
    }
}
