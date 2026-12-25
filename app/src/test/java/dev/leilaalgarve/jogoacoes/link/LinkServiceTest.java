package dev.leilaalgarve.jogoacoes.link;

import dev.leilaalgarve.jogoacoes.link.exception.LoginLinkInvalidException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import static dev.leilaalgarve.jogoacoes.common.testsupport.TestEmails.fixed;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Covers the risk plan.md calls out for the two-phase flow: {@code complete} must fail in a
 * controlled way when called on a token that isn't in the "pending" state anymore (whether
 * because it was already completed, or because {@code consume} already resolved it outright).
 */
@ExtendWith(MockitoExtension.class)
class LinkServiceTest {

    @Mock
    private LinkRecordRepository linkRecordRepository;

    @Mock
    private LinkRouter linkRouter;

    @Mock
    private LinkSessionService linkSessionService;

    @Test
    void completeFailsWhenTheLinkIsAlreadyUsed() {
        // given
        LinkRecord record = new LinkRecord();
        record.setToken("some-token");
        record.setServiceKey("competition-entry");
        record.setEmail(fixed("player"));
        record.setExpiresAt(LocalDateTime.now().plusDays(1));
        record.setUsedAt(LocalDateTime.now().minusMinutes(1));
        when(linkRecordRepository.findByToken("some-token")).thenReturn(Optional.of(record));
        LinkService linkService = new LinkService(linkRecordRepository, linkRouter, linkSessionService, jacksonObjectMapper(),
                new LinksProperties("http://localhost:8080/api"));

        // when
        Throwable thrown = catchThrowable(() -> linkService.complete("some-token", Map.of("name", "New Player")));

        // then
        assertThat(thrown).isInstanceOf(LoginLinkInvalidException.class);
        verifyNoInteractions(linkRouter, linkSessionService);
    }

    private tools.jackson.databind.ObjectMapper jacksonObjectMapper() {
        return tools.jackson.databind.json.JsonMapper.builder().build();
    }
}
