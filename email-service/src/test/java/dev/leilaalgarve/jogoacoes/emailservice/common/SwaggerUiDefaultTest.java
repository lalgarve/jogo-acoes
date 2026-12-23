package dev.leilaalgarve.jogoacoes.emailservice.common;

import io.restassured.RestAssured;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Finding EMS-005 (spec 05-069): an environment that does not set springdoc.swagger-ui.enabled, like
 * the suite's own application.yml, does not open the Swagger UI or the contract without an API key.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SwaggerUiDefaultTest {

    @LocalServerPort
    private int port;

    @ParameterizedTest
    @ValueSource(strings = {"/swagger-ui.html", "/openapi.yaml", "/v3/api-docs", "/v3/api-docs/swagger-config"})
    void nothingOpensWithoutApiKey(String path) {
        // when
        int status = RestAssured.given().port(port).basePath("/api").get(path).statusCode();

        // then
        assertThat(status).isEqualTo(401);
    }
}
