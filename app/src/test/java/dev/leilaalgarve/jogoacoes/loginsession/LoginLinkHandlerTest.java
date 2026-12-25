package dev.leilaalgarve.jogoacoes.loginsession;

import dev.leilaalgarve.jogoacoes.link.LinkOutcome;
import dev.leilaalgarve.jogoacoes.link.dto.LinkPayload;
import dev.leilaalgarve.jogoacoes.user.Role;
import dev.leilaalgarve.jogoacoes.user.RoleName;
import dev.leilaalgarve.jogoacoes.user.UserRepository;
import dev.leilaalgarve.jogoacoes.user.UserRole;
import dev.leilaalgarve.jogoacoes.user.UserRoleRepository;
import dev.leilaalgarve.jogoacoes.user.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static dev.leilaalgarve.jogoacoes.common.testsupport.TestEmails.fixed;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.when;

/** The dedicated verification test spec 05-003 requires for every LinkHandler implementation. */
@ExtendWith(MockitoExtension.class)
class LoginLinkHandlerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserRoleRepository userRoleRepository;

    @Test
    void keyIsLogin() {
        // given
        LoginLinkHandler handler = new LoginLinkHandler(new UserService(userRepository, userRoleRepository));

        // when
        String key = handler.key();

        // then
        assertThat(key).isEqualTo(LoginLinkHandler.KEY);
    }

    @Test
    void consumeRedirectsARegisteredPlayerToTheCompetitionsList() {
        // given
        when(userRoleRepository.findByUser_Id(1L)).thenReturn(List.of(userRoleWithRole(RoleName.PLAYER)));
        LoginLinkHandler handler = new LoginLinkHandler(new UserService(userRepository, userRoleRepository));

        // when
        LinkOutcome outcome = handler.consume(new LinkPayload(1L, fixed("player"), Map.of()));

        // then
        assertThat(outcome.isPending()).isFalse();
        assertThat(outcome.userId()).isEqualTo(1L);
        assertThat(outcome.redirectData()).containsEntry("redirectTo", "/competitions/mine");
    }

    @Test
    void consumeRedirectsAnAdministratorToTheAdminPage() {
        // given
        when(userRoleRepository.findByUser_Id(2L)).thenReturn(List.of(userRoleWithRole(RoleName.ADMINISTRATOR)));
        LoginLinkHandler handler = new LoginLinkHandler(new UserService(userRepository, userRoleRepository));

        // when
        LinkOutcome outcome = handler.consume(new LinkPayload(2L, fixed("admin"), Map.of()));

        // then
        assertThat(outcome.redirectData()).containsEntry("redirectTo", "/admin");
    }

    @Test
    void alreadyAuthenticatedRedirectsUsingTheCurrentSessionUserNotThePayloadsOwner() {
        // given
        when(userRoleRepository.findByUser_Id(2L)).thenReturn(List.of(userRoleWithRole(RoleName.ADMINISTRATOR)));
        LoginLinkHandler handler = new LoginLinkHandler(new UserService(userRepository, userRoleRepository));

        // when
        // payload targets user 1 (a plain player), but user 2 (an administrator) is already
        // authenticated on this device -- the redirect must reflect user 2, per login.feature.
        LinkOutcome outcome = handler.alreadyAuthenticated(2L, new LinkPayload(1L, fixed("player"), Map.of()));

        // then
        assertThat(outcome.userId()).isEqualTo(2L);
        assertThat(outcome.redirectData()).containsEntry("redirectTo", "/admin");
    }

    @Test
    void consumeHonorsAnAlreadyValidatedReturnToOverTheRoleBasedDefault() {
        // given
        LoginLinkHandler handler = new LoginLinkHandler(new UserService(userRepository, userRoleRepository));

        // when
        LinkOutcome outcome = handler.consume(new LinkPayload(1L, fixed("player"), Map.of("returnTo", "/competitions/42")));

        // then
        assertThat(outcome.redirectData()).containsEntry("redirectTo", "/competitions/42");
    }

    @Test
    void consumeRejectsAPayloadWithoutAUserId() {
        // given
        LoginLinkHandler handler = new LoginLinkHandler(new UserService(userRepository, userRoleRepository));

        // when
        Throwable thrown = catchThrowable(() -> handler.consume(new LinkPayload(null, fixed("someone"), Map.of())));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    private UserRole userRoleWithRole(String roleName) {
        Role role = new Role();
        role.setName(roleName);
        UserRole userRole = new UserRole();
        userRole.setRole(role);
        userRole.setAssignedAt(LocalDateTime.now());
        return userRole;
    }
}
