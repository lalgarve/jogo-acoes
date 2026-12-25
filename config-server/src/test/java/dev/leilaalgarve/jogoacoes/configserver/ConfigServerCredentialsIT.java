package dev.leilaalgarve.jogoacoes.configserver;

import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * Spec 05-042: outside the tests, the credentials come from CONFIG_SERVER_USERNAME/PASSWORD with
 * no default -- config-server must not start without them, rather than start open or with a
 * generated password nobody knows.
 */
class ConfigServerCredentialsIT {

    @Test
    void doesNotStartWithoutCredentials() {
        // given
        SpringApplicationBuilder application = new SpringApplicationBuilder(ConfigServerApplication.class)
                .properties("server.port=0", "CONFIG_REPO_LOCATION=file:../config-repo/");

        // when
        Throwable thrown = catchThrowable(() -> application.run().close());

        // then
        assertThat(thrown).hasStackTraceContaining("Could not resolve placeholder 'CONFIG_SERVER_");
    }
}
