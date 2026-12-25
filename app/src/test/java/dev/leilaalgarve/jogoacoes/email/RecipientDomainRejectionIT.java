package dev.leilaalgarve.jogoacoes.email;

import dev.leilaalgarve.jogoacoes.api.model.DecideInviteEmailTimingRequest;
import dev.leilaalgarve.jogoacoes.common.testsupport.CompetitionFixtures;
import dev.leilaalgarve.jogoacoes.common.testsupport.LoginLinkFixtures;
import dev.leilaalgarve.jogoacoes.common.testsupport.TestEmails;
import dev.leilaalgarve.jogoacoes.common.testsupport.UserMother;
import dev.leilaalgarve.jogoacoes.competition.Competition;
import dev.leilaalgarve.jogoacoes.competition.CompetitionRepository;
import dev.leilaalgarve.jogoacoes.competition.CompetitionService;
import dev.leilaalgarve.jogoacoes.competition.CompetitionStatus;
import dev.leilaalgarve.jogoacoes.competition.CompetitionType;
import dev.leilaalgarve.jogoacoes.competition.Participation;
import dev.leilaalgarve.jogoacoes.competition.ParticipationRepository;
import dev.leilaalgarve.jogoacoes.competition.ParticipationStatus;
import dev.leilaalgarve.jogoacoes.competition.PlayerManagementService;
import dev.leilaalgarve.jogoacoes.competition.RequestType;
import dev.leilaalgarve.jogoacoes.email.exception.RecipientDomainRejectedException;
import dev.leilaalgarve.jogoacoes.link.LinkRecord;
import dev.leilaalgarve.jogoacoes.link.LinkRecordRepository;
import dev.leilaalgarve.jogoacoes.log.LogRepository;
import dev.leilaalgarve.jogoacoes.log.LogType;
import dev.leilaalgarve.jogoacoes.user.User;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * Spec 05-047: app against the real email-service, which checks the recipient's domain in the
 * test DNS (docker/dns/test.zone, where missing.test has no record). Needs the whole Compose
 * infrastructure up, dns included; missing infrastructure is an error, never a skip.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "email-service.base-url=http://localhost:8082/api",
        "email.sender=email-service"})
// The only class with this configuration: closing its context frees its database connections
// for the rest of the suite (each cached context keeps a pool of its own).
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class RecipientDomainRejectionIT {

    @LocalServerPort
    private int port;

    @Autowired
    private UserMother userMother;

    @Autowired
    private CompetitionFixtures competitionFixtures;

    @Autowired
    private CompetitionRepository competitionRepository;

    @Autowired
    private ParticipationRepository participationRepository;

    @Autowired
    private CompetitionService competitionService;

    @Autowired
    private PlayerManagementService playerManagementService;

    @Autowired
    private LoginLinkFixtures loginLinkFixtures;

    @Autowired
    private LinkRecordRepository linkRecordRepository;

    @Autowired
    private LogRepository logRepository;

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void aLoginLinkToADomainThatTakesNoEmailIsRejectedAndChangesNothing() {
        // given
        User player = userMother.registeredPlayer("Ana", rejected());
        LinkRecord previous = loginLinkFixtures.activeLink(player);

        // when
        Response response = RestAssured.given()
                .port(port)
                .basePath("/api")
                .contentType("application/json")
                .body(Map.of("email", player.getEmail()))
                .post("/login-requests");

        // then
        assertThat(response.statusCode()).isEqualTo(422);
        assertThat(response.jsonPath().getString("message"))
                .isEqualTo("The e-mail address domain does not accept e-mail");

        // Spec 05-056: the failed send undoes the whole request.
        assertThat(linkRecordRepository.findById(previous.getId()).orElseThrow().getInvalidatedAt()).isNull();
        assertThat(linkRecordRepository.findAll())
                .filteredOn(link -> player.getId().equals(link.getUserId()))
                .extracting(LinkRecord::getId)
                .containsExactly(previous.getId());
        assertThat(logRepository.findAll())
                .filteredOn(log -> log.getUser() != null && player.getId().equals(log.getUser().getId()))
                .noneMatch(log -> log.getLogType() == LogType.LOGIN_LINK_ISSUED);
    }

    /** Finding APP-004: DEBUG hides the domain; the rejection's WARN is about the domain, so it names it. */
    @Test
    @ExtendWith(OutputCaptureExtension.class)
    void theSendIsLoggedWithoutTheDomainAndTheRejectionNamesIt(CapturedOutput output) {
        // given
        String email = userMother.registeredPlayer("Ana", rejected()).getEmail();

        // when
        int status = RestAssured.given().port(port).basePath("/api").contentType("application/json")
                .body(Map.of("email", email))
                .post("/login-requests").statusCode();

        // then
        assertThat(status).isEqualTo(422);
        assertThat(output).contains("--> email-service send login-link to " + email.substring(0, email.indexOf('@')) + "@***");
        assertThat(output).contains("<-- email-service rejected the domain of " + email);
    }

    @Test
    void sendingInvitesNowSkipsOnlyTheRejectedAddress() {
        // given
        Competition competition = competitionFixtures.custom(CompetitionType.PRIVATE, CompetitionStatus.AWAITING_INVITES);
        Participation bad = participationRepository.save(participation(competition, rejected(), ParticipationStatus.EMAIL_NOT_SENT));
        Participation good = participationRepository.save(
                participation(competition, TestEmails.unique("domain-now"), ParticipationStatus.EMAIL_NOT_SENT));
        authenticateAs(competition.getCreator());

        // when
        competitionService.decideInviteEmailTiming(competition.getId(), DecideInviteEmailTimingRequest.TimingEnum.NOW);

        // then
        assertThat(statusOf(bad)).isEqualTo(ParticipationStatus.EMAIL_NOT_SENT);
        assertThat(statusOf(good)).isEqualTo(ParticipationStatus.EMAIL_SENT);
        assertThat(competitionRepository.findById(competition.getId()).orElseThrow().getStatus())
                .isEqualTo(CompetitionStatus.OPEN);
    }

    @Test
    void invitingAGroupSkipsOnlyTheRejectedAddress() {
        // given
        Competition competition = competitionFixtures.custom(CompetitionType.PRIVATE, CompetitionStatus.OPEN);
        String bad = rejected();
        String good = TestEmails.unique("domain-invite");
        authenticateAs(competition.getCreator());

        // when
        playerManagementService.invitePlayers(competition.getId(), List.of(bad, good));

        // then
        assertThat(statusOf(competition, bad)).isEqualTo(ParticipationStatus.EMAIL_NOT_SENT);
        assertThat(statusOf(competition, good)).isEqualTo(ParticipationStatus.EMAIL_SENT);
    }

    @Test
    void resendingToAGroupSkipsOnlyTheRejectedAddress() {
        // given
        Competition competition = competitionFixtures.custom(CompetitionType.PRIVATE, CompetitionStatus.OPEN);
        Participation bad = participationRepository.save(participation(competition, rejected(), ParticipationStatus.EMAIL_NOT_SENT));
        Participation good = participationRepository.save(
                participation(competition, TestEmails.unique("domain-resend"), ParticipationStatus.EMAIL_NOT_SENT));
        authenticateAs(competition.getCreator());

        // when
        playerManagementService.resendInviteEmails(competition.getId(), List.of(bad.getId(), good.getId()));

        // then
        assertThat(statusOf(bad)).isEqualTo(ParticipationStatus.EMAIL_NOT_SENT);
        assertThat(statusOf(good)).isEqualTo(ParticipationStatus.EMAIL_SENT);
    }

    @Test
    void resendingToOneRejectedAddressReachesTheCaller() {
        // given
        Competition competition = competitionFixtures.custom(CompetitionType.PRIVATE, CompetitionStatus.OPEN);
        Participation bad = participationRepository.save(participation(competition, rejected(), ParticipationStatus.EMAIL_NOT_SENT));
        authenticateAs(competition.getCreator());

        // when
        Throwable thrown = catchThrowable(() -> playerManagementService.resendInviteEmail(competition.getId(), bad.getId()));

        // then
        assertThat(thrown).isInstanceOf(RecipientDomainRejectedException.class);
        assertThat(statusOf(bad)).isEqualTo(ParticipationStatus.EMAIL_NOT_SENT);
    }

    private static String rejected() {
        return "jogador-" + UUID.randomUUID() + "@missing.test";
    }

    private ParticipationStatus statusOf(Participation participation) {
        return participationRepository.findById(participation.getId()).orElseThrow().getStatus();
    }

    private ParticipationStatus statusOf(Competition competition, String email) {
        return participationRepository.findByCompetition_Id(competition.getId()).stream()
                .filter(p -> p.getEmail().equals(email))
                .findFirst().orElseThrow()
                .getStatus();
    }

    private static Participation participation(Competition competition, String email, ParticipationStatus status) {
        Participation participation = new Participation();
        participation.setCompetition(competition);
        participation.setEmail(email);
        participation.setRequestType(RequestType.INVITE);
        participation.setStatus(status);
        if (status == ParticipationStatus.EMAIL_SENT) {
            participation.setFirstEmailSentDate(LocalDate.now());
        }
        return participation;
    }

    private static void authenticateAs(User user) {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(user.getEmail(), null, List.of()));
    }
}
