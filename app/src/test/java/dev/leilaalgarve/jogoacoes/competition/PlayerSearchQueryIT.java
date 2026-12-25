package dev.leilaalgarve.jogoacoes.competition;

import dev.leilaalgarve.jogoacoes.common.testsupport.CompetitionFixtures;
import dev.leilaalgarve.jogoacoes.common.testsupport.UserMother;
import dev.leilaalgarve.jogoacoes.user.User;
import dev.leilaalgarve.jogoacoes.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Spec 05-039 (T003): {@link ParticipationRepository#searchPlayerSummaries} against the real
 * Postgres. The database is shared, so every test scopes its users with its own e-mail domain;
 * the competition-type and ownership filters are checked combined with that domain.
 */
@SpringBootTest
class PlayerSearchQueryIT {

    @Autowired
    private ParticipationRepository participationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserMother userMother;

    @Autowired
    private CompetitionFixtures competitionFixtures;

    private final String domain = "search-" + UUID.randomUUID().toString().substring(0, 8) + ".test";

    @Test
    void withoutFiltersEveryUserMatches() {
        // given
        player("Someone");

        // when
        Page<PlayerSummaryView> page = participationRepository.searchPlayerSummaries(null, null, null, PageRequest.of(0, 20));

        // then
        assertThat(page.getTotalElements()).isEqualTo(userRepository.count());
    }

    @Test
    void competitionTypeKeepsOnlyConfirmedEntriesOfThatType() {
        // given
        User publicPlayer = player("Public");
        participate(publicPlayer, CompetitionType.PUBLIC, ParticipationStatus.IN_COMPETITION);
        User privatePlayer = player("Private");
        participate(privatePlayer, CompetitionType.PRIVATE, ParticipationStatus.IN_COMPETITION);
        User pendingPlayer = player("Pending");
        participate(pendingPlayer, CompetitionType.PUBLIC, ParticipationStatus.LINK_CLICKED);

        // when
        List<Long> inPublic = search(CompetitionType.PUBLIC, domain, null);
        List<Long> inPrivate = search(CompetitionType.PRIVATE, domain, null);

        // then
        assertThat(inPublic).containsExactly(publicPlayer.getId());
        assertThat(inPrivate).containsExactly(privatePlayer.getId());
    }

    @Test
    void emailDomainIsExactAndIgnoresLetterCase() {
        // given
        User lower = player("Lower");
        User upper = userMother.registeredPlayer("Upper", "upper@" + domain.toUpperCase(Locale.ROOT));
        userMother.registeredPlayer("Subdomain", "sub@sub." + domain);

        // when
        List<Long> found = search(null, domain.toUpperCase(Locale.ROOT), null);

        // then
        assertThat(found).containsExactlyInAnyOrder(lower.getId(), upper.getId());
    }

    @Test
    void ownerFilterSplitsCreatorsFromEveryoneElse() {
        // given
        User creator = player("Creator");
        competitionFixtures.createdBy(creator, CompetitionType.PUBLIC, CompetitionStatus.OPEN);
        User nonCreator = player("Non-creator");

        // when
        List<Long> owners = search(null, domain, true);
        List<Long> others = search(null, domain, false);

        // then
        assertThat(owners).containsExactly(creator.getId());
        assertThat(others).containsExactly(nonCreator.getId());
    }

    @Test
    void pagesAreOrderedByNameThenIdAndAPagePastTheEndIsEmpty() {
        // given
        User b = player("B");
        User a1 = player("A");
        User a2 = player("A");

        // when
        Page<PlayerSummaryView> first = participationRepository.searchPlayerSummaries(null, domain, null, PageRequest.of(0, 2));
        Page<PlayerSummaryView> second = participationRepository.searchPlayerSummaries(null, domain, null, PageRequest.of(1, 2));
        Page<PlayerSummaryView> past = participationRepository.searchPlayerSummaries(null, domain, null, PageRequest.of(5, 2));

        // then
        assertThat(first.getContent()).extracting(PlayerSummaryView::userId).containsExactly(a1.getId(), a2.getId());
        assertThat(second.getContent()).extracting(PlayerSummaryView::userId).containsExactly(b.getId());
        assertThat(past.getContent()).isEmpty();
        assertThat(past.getTotalElements()).isEqualTo(3);
    }

    @Test
    void itemsCarryTheSameCountsAsTheSingleSummary() {
        // given
        User player = player("Counted");
        participate(player, CompetitionType.PUBLIC, ParticipationStatus.IN_COMPETITION);
        participate(player, CompetitionType.PRIVATE, ParticipationStatus.IN_COMPETITION);

        // when
        PlayerSummaryView fromSearch = participationRepository
                .searchPlayerSummaries(null, domain, null, PageRequest.of(0, 20)).getContent().get(0);

        // then
        assertThat(fromSearch).isEqualTo(participationRepository.findPlayerSummaryById(player.getId()).orElseThrow());
    }

    private java.util.List<Long> search(CompetitionType type, String emailDomain, Boolean owner) {
        return participationRepository.searchPlayerSummaries(type, emailDomain, owner, PageRequest.of(0, 100))
                .getContent().stream().map(PlayerSummaryView::userId).toList();
    }

    private User player(String name) {
        return userMother.registeredPlayer(name, UUID.randomUUID() + "@" + domain);
    }

    private void participate(User user, CompetitionType type, ParticipationStatus status) {
        Participation participation = new Participation();
        participation.setCompetition(competitionFixtures.custom(type, CompetitionStatus.OPEN));
        participation.setUser(user);
        participation.setEmail(user.getEmail());
        participation.setStatus(status);
        participation.setRequestType(type == CompetitionType.PUBLIC ? RequestType.REQUEST : RequestType.INVITE);
        participation.setJoinedAt(status == ParticipationStatus.IN_COMPETITION ? LocalDate.now() : null);
        participationRepository.save(participation);
    }
}
