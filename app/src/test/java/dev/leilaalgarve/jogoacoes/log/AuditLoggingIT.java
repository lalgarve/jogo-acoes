package dev.leilaalgarve.jogoacoes.log;

import dev.leilaalgarve.jogoacoes.api.model.CompetitionCreateRequest;
import dev.leilaalgarve.jogoacoes.api.model.CompleteRegistrationRequest;
import dev.leilaalgarve.jogoacoes.api.model.DecideInviteEmailTimingRequest;
import dev.leilaalgarve.jogoacoes.api.model.RequestLoginLinkRequest;
import dev.leilaalgarve.jogoacoes.common.testsupport.CompetitionFixtures;
import dev.leilaalgarve.jogoacoes.common.testsupport.CompetitionMother;
import dev.leilaalgarve.jogoacoes.common.testsupport.LoginLinkFixtures;
import dev.leilaalgarve.jogoacoes.common.testsupport.UserMother;
import dev.leilaalgarve.jogoacoes.competition.Competition;
import dev.leilaalgarve.jogoacoes.competition.CompetitionService;
import dev.leilaalgarve.jogoacoes.competition.EntryRequestService;
import dev.leilaalgarve.jogoacoes.competition.Participation;
import dev.leilaalgarve.jogoacoes.competition.ParticipationRepository;
import dev.leilaalgarve.jogoacoes.competition.ParticipationStatus;
import dev.leilaalgarve.jogoacoes.competition.PlayerManagementService;
import dev.leilaalgarve.jogoacoes.competition.RequestType;
import dev.leilaalgarve.jogoacoes.link.LinkRecord;
import dev.leilaalgarve.jogoacoes.log.Log;
import dev.leilaalgarve.jogoacoes.log.LogRepository;
import dev.leilaalgarve.jogoacoes.log.LogType;
import dev.leilaalgarve.jogoacoes.loginsession.LoginController;
import dev.leilaalgarve.jogoacoes.user.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

import static dev.leilaalgarve.jogoacoes.common.testsupport.TestEmails.unique;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Exercises the four business services directly (bypassing HTTP/Cucumber) to prove each
 * calls AuditLogService at the points docs/diagrams/der.md calls out as auditable --
 * competition creation, participation status changes and login link issuance -- rather than
 * just testing AuditLogService in isolation (see AuditLogServiceIT).
 *
 * @Transactional rolls each test back -- src/test/resources/application.yml points at the same
 * real PostgreSQL database shared by every test class in the same Surefire run (not a fresh one
 * per class), so without a rollback these services' real writes (audit logs, stub-sent e-mails)
 * would leak into unrelated tests asserting exact row counts (e.g. StubEmailSenderIT).
 */
@SpringBootTest
@Transactional
class AuditLoggingIT {

    @Autowired
    private CompetitionService competitionService;

    @Autowired
    private EntryRequestService entryRequestService;

    @Autowired
    private LoginController loginController;

    @Autowired
    private PlayerManagementService playerManagementService;

    @Autowired
    private LogRepository logRepository;

    @Autowired
    private ParticipationRepository participationRepository;

    @Autowired
    private UserMother userMother;

    @Autowired
    private CompetitionFixtures competitionFixtures;

    @Autowired
    private LoginLinkFixtures loginLinkFixtures;

    @BeforeEach
    void bindMockHttpRequest() {
        // LoginLinkSessionService.establish reads the User-Agent header and saves the
        // security context onto the request/response -- both request-scoped beans, so a call
        // needs a thread-bound request the same way a real HTTP call to the app would provide it.
        RequestContextHolder.setRequestAttributes(
                new ServletRequestAttributes(new MockHttpServletRequest(), new MockHttpServletResponse()));
    }

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void creatingAPrivateCompetitionAuditsTheCompetitionAndEachInvite() {
        // given
        User admin = userMother.administrator();
        authenticateAs(admin);

        CompetitionCreateRequest request = CompetitionMother.validPrivateCompetition();
        // when
        Competition competition = competitionService.create(request);

        // then
        List<Log> logs = logRepository.findAll();
        assertThat(logs).anySatisfy(log -> {
            assertThat(log.getLogType()).isEqualTo(LogType.COMPETITION_CREATED);
            assertThat(log.getRelatedObjectId()).isEqualTo(competition.getId());
            assertThat(log.getUser().getId()).isEqualTo(admin.getId());
        });

        List<Participation> invitees = participationRepository.findByCompetition_Id(competition.getId());
        assertThat(invitees).hasSize(2);
        for (Participation invitee : invitees) {
            assertThat(logs).anySatisfy(log -> {
                assertThat(log.getLogType()).isEqualTo(LogType.PARTICIPATION_STATUS_CHANGED);
                assertThat(log.getRelatedObjectId()).isEqualTo(invitee.getId());
                assertThat(log.getMessage()).contains("EMAIL_NOT_SENT");
            });
        }
    }

    @Test
    void sendingInviteEmailsAuditsTheLoginLinkAndTheStatusChange() {
        // given
        User admin = userMother.administrator();
        authenticateAs(admin);
        Competition competition = competitionService.create(CompetitionMother.validPrivateCompetition());

        // when
        competitionService.decideInviteEmailTiming(competition.getId(), DecideInviteEmailTimingRequest.TimingEnum.NOW);

        // LOG is insert-only and shared by every test class against the same real PostgreSQL in
        // the same Maven run (Issue #41) -- another test could leave behind a row of the same
        // type/message substring, so this asserts "at least these 2 happened" (what the
        // invite-sending actually produces), not "exactly 2 rows of this type exist in the
        // whole table", which isn't this test's concern anyway.
        // then
        List<Log> logs = logRepository.findAll();
        assertThat(logs).filteredOn(log -> log.getLogType() == LogType.LOGIN_LINK_ISSUED)
                .hasSizeGreaterThanOrEqualTo(2);
        assertThat(logs).filteredOn(log -> log.getLogType() == LogType.PARTICIPATION_STATUS_CHANGED
                && log.getMessage().contains("EMAIL_SENT")).hasSizeGreaterThanOrEqualTo(2);
    }

    @Test
    void confirmingEntryAsALoggedInPlayerAuditsTheStatusChange() {
        // given
        Competition publicCompetition = competitionFixtures.publicCompetition();
        User player = userMother.registeredPlayer();
        authenticateAs(player);

        // when
        Participation participation = entryRequestService.confirmEntry(publicCompetition.getId());

        // then
        List<Log> logs = logRepository.findAll();
        assertThat(logs).anySatisfy(log -> {
            assertThat(log.getLogType()).isEqualTo(LogType.PARTICIPATION_STATUS_CHANGED);
            assertThat(log.getRelatedObjectId()).isEqualTo(participation.getId());
            assertThat(log.getUser().getId()).isEqualTo(player.getId());
            assertThat(log.getMessage()).contains("IN_COMPETITION");
        });
    }

    @Test
    void requestingALoginLinkAuditsTheIssuance() {
        // given
        User user = userMother.registeredPlayer();

        // when
        loginController.requestLoginLink(new RequestLoginLinkRequest().email(user.getEmail()));

        // anySatisfy evaluates its lambda against every row, including other tests' leaked
        // LOGIN_LINK_ISSUED logs with no user (e.g. an unregistered invite) -- AssertJ only
        // treats an AssertionError as "this element doesn't satisfy, try the next one", so a raw
        // NullPointerException from log.getUser().getId() on one of those would abort the whole
        // test instead. Filter null users out before asserting (Issue #41 -- same shared-table
        // exposure, different failure shape).
        // then
        List<Log> logs = logRepository.findAll();
        assertThat(logs)
                .filteredOn(log -> log.getUser() != null)
                .anySatisfy(log -> {
                    assertThat(log.getLogType()).isEqualTo(LogType.LOGIN_LINK_ISSUED);
                    assertThat(log.getUser().getId()).isEqualTo(user.getId());
                });
    }

    @Test
    void completingRegistrationAuditsTheStatusChange() {
        // given
        Competition publicCompetition = competitionFixtures.publicCompetition();
        String email = unique("newplayer");
        LinkRecord link = loginLinkFixtures.pendingParticipationLink(publicCompetition, email, RequestType.REQUEST);
        Long participationId = participationRepository
                .findByCompetition_IdAndEmailAndStatusNot(publicCompetition.getId(), email, ParticipationStatus.IN_COMPETITION)
                .orElseThrow().getId();

        // when
        loginController.completeRegistration(link.getToken(), new CompleteRegistrationRequest().name("New Player"),
                null, null, null, null);

        // then
        List<Log> logs = logRepository.findAll();
        assertThat(logs).anySatisfy(log -> {
            assertThat(log.getLogType()).isEqualTo(LogType.PARTICIPATION_STATUS_CHANGED);
            assertThat(log.getRelatedObjectId()).isEqualTo(participationId);
            assertThat(log.getMessage()).contains("IN_COMPETITION");
        });
    }

    @Test
    void invitingAndThenRemovingAPlayerAuditsBothTheIssuanceAndTheRemoval() {
        // given
        Competition competition = competitionFixtures.privateCompetition();
        User admin = userMother.administrator();
        authenticateAs(admin);
        String email = unique("invitee");

        // when
        playerManagementService.invitePlayers(competition.getId(), List.of(email));
        Long participationId = participationRepository.findByCompetition_Id(competition.getId()).get(0).getId();
        List<Log> logsAfterTheInvite = logRepository.findAll();
        playerManagementService.removePlayer(competition.getId(), participationId);

        // then
        assertThat(logsAfterTheInvite)
                .anySatisfy(log -> assertThat(log.getLogType()).isEqualTo(LogType.LOGIN_LINK_ISSUED))
                .anySatisfy(log -> {
                    assertThat(log.getLogType()).isEqualTo(LogType.PARTICIPATION_STATUS_CHANGED);
                    assertThat(log.getRelatedObjectId()).isEqualTo(participationId);
                    assertThat(log.getMessage()).contains("EMAIL_SENT");
                });

        // The removal log outlives the participation row it refers to -- LOG.related_object_id
        // is deliberately not a real FK (der.md), precisely so an audit trail survives deletion.
        assertThat(participationRepository.findById(participationId)).isEmpty();
        assertThat(logRepository.findAll()).anySatisfy(log -> {
            assertThat(log.getLogType()).isEqualTo(LogType.PARTICIPATION_STATUS_CHANGED);
            assertThat(log.getRelatedObjectId()).isEqualTo(participationId);
            assertThat(log.getMessage()).contains("removed");
        });
    }

    private void authenticateAs(User user) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new UsernamePasswordAuthenticationToken(user.getEmail(), null, List.of()));
        SecurityContextHolder.setContext(context);
    }
}
