package dev.leilaalgarve.jogoacoes.common.logging;

import dev.leilaalgarve.jogoacoes.common.testsupport.CompetitionFixtures;
import dev.leilaalgarve.jogoacoes.common.testsupport.LoginLinkFixtures;
import dev.leilaalgarve.jogoacoes.common.testsupport.TestEmails;
import dev.leilaalgarve.jogoacoes.common.testsupport.UserMother;
import dev.leilaalgarve.jogoacoes.competition.Competition;
import dev.leilaalgarve.jogoacoes.link.LinkRecord;
import dev.leilaalgarve.jogoacoes.link.LinkRecordRepository;
import dev.leilaalgarve.jogoacoes.loginsession.LoginSessionRepository;
import dev.leilaalgarve.jogoacoes.user.User;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SessionConfig;
import io.restassured.filter.session.SessionFilter;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Finding APP-004 (spec 05-069): the login link token, the HTTP session id and the captcha token
 * work as credentials, so no DEBUG line may carry them -- as an argument, as a field of an entity
 * or request body, or inside a link. Real HTTP requests, so every controller and repository call
 * of each flow is covered. E-mail addresses keep only the part before the @. Each test also checks that the call itself is still logged.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ExtendWith(OutputCaptureExtension.class)
class SensitiveDataLoggingIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private UserMother userMother;

    @Autowired
    private CompetitionFixtures competitionFixtures;

    @Autowired
    private LoginLinkFixtures loginLinkFixtures;

    @Autowired
    private LinkRecordRepository linkRecordRepository;

    @Autowired
    private LoginSessionRepository loginSessionRepository;

    private final SessionFilter sessionFilter = new SessionFilter();

    @Test
    void consumingALoginLinkDoesNotLogItsToken(CapturedOutput output) {
        // given
        LinkRecord link = loginLinkFixtures.activeLink(userMother.registeredPlayer());

        // when
        int status = request().get("/login-links/{token}", link.getToken()).statusCode();

        // then
        assertThat(status).isEqualTo(200);
        assertThat(output.getAll().contains(link.getToken())).as("login link token in the log").isFalse();
        assertThat(output).contains("--> LoginController.consumeLoginLink([omitted], ");
        assertThat(output).contains("--> LinkRecordRepository.findByToken([omitted])");
    }

    @Test
    void loggingOutDoesNotLogTheHttpSessionId(CapturedOutput output) {
        // given
        User player = userMother.registeredPlayer();
        request().get("/login-links/{token}", loginLinkFixtures.activeLink(player).getToken());
        String httpSessionId = loginSessionRepository
                .findByUserIdAndEndedAtIsNullOrderByCreatedAtAsc(player.getId()).getFirst().getHttpSessionId();

        // when
        int status = request().delete("/sessions/current").statusCode();

        // then
        assertThat(status).isEqualTo(204);
        assertThat(output.getAll().contains(httpSessionId)).as("HTTP session id in the log").isFalse();
        assertThat(output).contains("--> LoginSessionRepository.findByHttpSessionIdAndEndedAtIsNull([omitted])");
        assertThat(output).contains("--> LoginSessionRepository.save({");
    }

    @Test
    void requestingALoginLinkDoesNotLogTheLinkSentByEmail(CapturedOutput output) {
        // given
        User player = userMother.registeredPlayer();

        // when
        int status = request().body(Map.of("email", player.getEmail())).post("/login-requests").statusCode();

        // then
        assertThat(status).isEqualTo(202);
        String token = linkRecordRepository
                .findFirstByUserIdAndUsedAtIsNullAndInvalidatedAtIsNullOrderByIdDesc(player.getId())
                .orElseThrow().getToken();
        assertThat(output.getAll().contains(token)).as("login link token in the log").isFalse();
        assertThat(output).contains("--> SentEmailRepository.save({");
    }

    @Test
    void requestingEntryDoesNotLogTheCaptchaToken(CapturedOutput output) {
        // given
        Competition competition = competitionFixtures.publicCompetition();
        String captchaToken = "captcha-" + UUID.randomUUID();
        String email = TestEmails.unique("entry");

        // when
        int status = request().body(Map.of("email", email, "captchaToken", captchaToken))
                .post("/competitions/{id}/entry-requests", competition.getId()).statusCode();

        // then
        assertThat(status).as("the captcha is not a real solution").isEqualTo(400);
        assertThat(output.getAll().contains(captchaToken)).as("captcha token in the log").isFalse();
        assertThat(output).contains("--> EntryRequestsController.requestOrConfirmEntry(" + competition.getId()
                + ", {\"email\":\"" + localPart(email) + "@***\"");
    }

    @Test
    void emailAddressesAreLoggedWithoutTheirDomain(CapturedOutput output) {
        // given
        User player = userMother.registeredPlayer();

        // when
        int status = request().body(Map.of("email", player.getEmail())).post("/login-requests").statusCode();

        // then
        assertThat(status).isEqualTo(202);
        assertThat(output.getAll().contains(player.getEmail())).as("whole e-mail address in the log").isFalse();
        String hidden = localPart(player.getEmail()) + "@***";
        assertThat(output).contains("--> LoginController.requestLoginLink({\"email\":\"" + hidden + "\"");
        assertThat(output).contains("--> UserRepository.findByEmail(" + hidden + ")");
        assertThat(output).contains("\"message\":\"Login link issued to " + hidden + "\"");
    }

    private static String localPart(String email) {
        return email.substring(0, email.indexOf('@'));
    }

    private RequestSpecification request() {
        return RestAssured.given()
                .port(port)
                .basePath("/api")
                // Same as ScenarioWorld: Spring Session's cookie is "SESSION", not "JSESSIONID".
                .config(RestAssuredConfig.config().sessionConfig(new SessionConfig().sessionIdName("SESSION")))
                .filter(sessionFilter)
                .contentType("application/json");
    }
}
