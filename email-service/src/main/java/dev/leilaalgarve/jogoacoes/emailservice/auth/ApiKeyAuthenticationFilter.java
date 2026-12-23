package dev.leilaalgarve.jogoacoes.emailservice.auth;

import dev.leilaalgarve.apikey.validation.ApiKeyValidationResult;
import dev.leilaalgarve.apikey.validation.ApiKeyValidator;
import dev.leilaalgarve.jogoacoes.emailservice.api.model.Error;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

/**
 * Validates {@code X-API-Key} with the api-key library on every request (spec 05-030,
 * alternative A of its HTTP integration guide). A valid key's client name goes into the
 * {@link #CLIENT_NAME_ATTRIBUTE} request attribute, which {@link ClientIdentityResolver} reads, and its
 * permissions into {@link #PERMISSIONS_ATTRIBUTE} (spec 05-048).
 *
 * <p>Every rejection answers the same 401 body, whatever the reason (plan.md, "Política de
 * resposta"): a caller never learns whether a key existed once. The exact reason is logged, the
 * key never is.
 */
@Component
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    public static final String API_KEY_HEADER = "X-API-Key";
    public static final String CLIENT_NAME_ATTRIBUTE = "apiKey.clientName";
    /** Spec 05-048: the valid key's permissions, which {@link PermissionInterceptor} checks. */
    public static final String PERMISSIONS_ATTRIBUTE = "apiKey.permissions";

    private static final Logger log = LoggerFactory.getLogger(ApiKeyAuthenticationFilter.class);

    private final ApiKeyValidator validator;
    private final ObjectMapper objectMapper;
    private final boolean swaggerUiEnabled;

    public ApiKeyAuthenticationFilter(ApiKeyValidator validator, ObjectMapper objectMapper,
                                      @Value("${springdoc.swagger-ui.enabled:false}") boolean swaggerUiEnabled) {
        this.validator = validator;
        this.objectMapper = objectMapper;
        this.swaggerUiEnabled = swaggerUiEnabled;
    }

    /**
     * Spec 05-049: the Swagger UI and the contract it shows open without a key. A closed list of
     * paths, so no new route of the API is ever born open by mistake; the calls the UI makes go
     * to the API routes and still need the key.
     *
     * <p>Only where config-repo switches the Swagger UI on (docker). Anywhere else, an environment
     * that does not set the property included, the contract, a static file that springdoc's
     * switches do not cover, asks for a key like every other path.
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return swaggerUiEnabled && isSwaggerUiPath(request.getServletPath());
    }

    static boolean isSwaggerUiPath(String path) {
        return path.equals("/openapi.yaml")
                || path.equals("/swagger-ui.html")
                || path.startsWith("/swagger-ui/")
                || path.startsWith("/v3/api-docs");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        switch (validator.validate(request.getHeader(API_KEY_HEADER))) {
            case ApiKeyValidationResult.Valid valid -> {
                request.setAttribute(CLIENT_NAME_ATTRIBUTE, valid.clientName());
                request.setAttribute(PERMISSIONS_ATTRIBUTE, valid.permissions());
                filterChain.doFilter(request, response);
            }
            case ApiKeyValidationResult.Invalid invalid -> {
                log.info("Rejected {} {}: API key {}", request.getMethod(), request.getRequestURI(), invalid.reason());
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                objectMapper.writeValue(response.getWriter(), new Error().message("Missing or invalid X-API-Key"));
            }
        }
    }
}
