package dev.leilaalgarve.jogoacoes.loginsession;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/** Dedicated test for the open-redirect guard (spec 05-005) — no Spring context. */
class ReturnToValidatorTest {

    @Test
    void acceptsASameOriginRelativePath() {
        // when
        Optional<String> list = ReturnToValidator.validate("/competitions/mine");
        Optional<String> detail = ReturnToValidator.validate("/competitions/42");

        // then
        assertThat(list).contains("/competitions/mine");
        assertThat(detail).contains("/competitions/42");
    }

    @Test
    void rejectsAnAbsoluteUrl() {
        // when
        Optional<String> https = ReturnToValidator.validate("https://evil.com");
        Optional<String> http = ReturnToValidator.validate("http://evil.com/competitions/mine");

        // then
        assertThat(https).isEmpty();
        assertThat(http).isEmpty();
    }

    @Test
    void rejectsAProtocolRelativeUrl() {
        // when
        Optional<String> result = ReturnToValidator.validate("//evil.com");

        // then
        assertThat(result).isEmpty();
    }

    @Test
    void rejectsABackslashBypass() {
        // when
        Optional<String> result = ReturnToValidator.validate("/\\evil.com");

        // then
        assertThat(result).isEmpty();
    }

    @Test
    void rejectsAPathWithNoLeadingSlash() {
        // when
        Optional<String> result = ReturnToValidator.validate("competitions/mine");

        // then
        assertThat(result).isEmpty();
    }

    @Test
    void rejectsNullAndBlank() {
        // when
        Optional<String> fromNull = ReturnToValidator.validate(null);
        Optional<String> fromEmpty = ReturnToValidator.validate("");
        Optional<String> fromBlank = ReturnToValidator.validate("   ");

        // then
        assertThat(fromNull).isEmpty();
        assertThat(fromEmpty).isEmpty();
        assertThat(fromBlank).isEmpty();
    }

    @Test
    void aSingleSlashIsAcceptedAsIs() {
        // when
        // Edge case, not a security concern -- there's no second character to inspect.
        Optional<String> result = ReturnToValidator.validate("/");
        // then
        assertThat(result).contains("/");
    }
}
