package dev.leilaalgarve.jogoacoes.emailservice.auth;

import dev.leilaalgarve.apikey.core.ApiKeyHasher;
import dev.leilaalgarve.apikey.core.MissingHmacPepperException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

class HmacPepperStartupCheckTest {

    @Test
    void failsWhenThePepperIsMissing() {
        // when
        Throwable thrown = catchThrowable(() -> new HmacPepperStartupCheck(new ApiKeyHasher("")));

        // then
        assertThat(thrown).isInstanceOf(MissingHmacPepperException.class);
    }

    @Test
    void failsWhenThePepperIsBlank() {
        // when
        Throwable thrown = catchThrowable(() -> new HmacPepperStartupCheck(new ApiKeyHasher("   ")));

        // then
        assertThat(thrown).isInstanceOf(MissingHmacPepperException.class);
    }

    @Test
    void passesWhenThePepperIsConfigured() {
        // when
        Throwable thrown = catchThrowable(() -> new HmacPepperStartupCheck(new ApiKeyHasher("some-pepper")));

        // then
        assertThat(thrown).doesNotThrowAnyException();
    }
}
