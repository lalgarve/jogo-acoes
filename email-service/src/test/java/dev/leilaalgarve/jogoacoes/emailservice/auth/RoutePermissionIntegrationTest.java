package dev.leilaalgarve.jogoacoes.emailservice.auth;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Finding EMS-005 (spec 05-069): a route is closed until {@link PermissionInterceptor} maps it to a
 * permission. The real server on a random port, with the versioned test key.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RoutePermissionIntegrationTest {

    /** The versioned test key (docker/postgres-email-service/test-data/README.md): email:send only. */
    private static final String TEST_KEY = "dak_IpfF8aaAizW6r1rSC59yi6BwMs4ox3GQDPiAWamRucU";

    @LocalServerPort
    private int port;

    @Autowired
    private List<RequestMappingHandlerMapping> handlerMappings;

    /**
     * A new route fails here until it gets a permission. The only ones without it are not the
     * API's: Spring Boot's error page and springdoc's routes for the Swagger UI (spec 05-049).
     */
    @Test
    void everyRouteOfTheApiHasAPermission() {
        // when
        List<String> routesWithoutPermission = handlerMappings.stream()
                .flatMap(mapping -> mapping.getHandlerMethods().keySet().stream())
                .flatMap(route -> route.getPatternValues().stream())
                .filter(path -> PermissionInterceptor.requiredPermission(path) == null)
                .distinct()
                .toList();

        // then
        assertThat(routesWithoutPermission).containsExactlyInAnyOrder("/error", "/swagger-ui.html",
                "/v3/api-docs", "/v3/api-docs.yaml", "/v3/api-docs/swagger-config");
    }

    @ParameterizedTest
    @ValueSource(strings = {"/emails/1", "/no-such-route", "/error"})
    void aRouteWithoutAPermissionIsRefusedToAValidKey(String path) {
        // when
        Response response = withTestKey().get(path);

        // then
        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(response.jsonPath().getString("message")).isEqualTo("No permission grants access to this route");
    }

    /**
     * The container forwards an error to /error, through the interceptor again: the client must
     * get the original status, not a 403 for the error page.
     */
    @Test
    void anErrorKeepsItsStatus() {
        // when
        Response response = withTestKey().delete("/emails");

        // then
        assertThat(response.statusCode()).isEqualTo(405);
    }

    private RequestSpecification withTestKey() {
        return RestAssured.given().port(port).basePath("/api").header(ApiKeyAuthenticationFilter.API_KEY_HEADER, TEST_KEY);
    }
}
