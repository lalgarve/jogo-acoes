package dev.leilaalgarve.jogoacoes.loginsession;

import dev.leilaalgarve.jogoacoes.user.RoleName;
import dev.leilaalgarve.jogoacoes.user.User;
import dev.leilaalgarve.jogoacoes.user.UserProvisioningService;
import dev.leilaalgarve.jogoacoes.user.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;

import java.util.List;
import java.util.Optional;

import static dev.leilaalgarve.jogoacoes.common.testsupport.TestEmails.unique;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

// Real PostgreSQL, same setup as LogRepositoryIT (specs/05-028-testes-exigem-docker-real).
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DataJpaTest
@Import({CurrentUserService.class, UserService.class, UserProvisioningService.class})
// The only class with this configuration: closing its context frees its database connections
// for the rest of the suite (each cached context keeps a pool of its own).
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class CurrentUserServiceIT {

    @Autowired
    private CurrentUserService currentUserService;

    @Autowired
    private UserProvisioningService userProvisioningService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void anonymousRequestHasNoCurrentUser() {
        // given
        SecurityContextHolder.getContext().setAuthentication(new AnonymousAuthenticationToken(
                "key", "anonymousUser", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS")));

        // when
        Optional<Long> currentUserId = currentUserService.currentUserId();
        boolean administrator = currentUserService.currentUserIsAdministrator();
        Throwable thrown = catchThrowable(() -> currentUserService.currentUser());

        // then
        assertThat(currentUserId).isEmpty();
        assertThat(administrator).isFalse();
        assertThat(thrown).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void noAuthenticationAtAllHasNoCurrentUser() {
        // when
        Optional<Long> currentUserId = currentUserService.currentUserId();
        boolean administrator = currentUserService.currentUserIsAdministrator();
        Throwable thrown = catchThrowable(() -> currentUserService.currentUser());

        // then
        assertThat(currentUserId).isEmpty();
        assertThat(administrator).isFalse();
        assertThat(thrown).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void authenticatedPlayerIsResolvedByTheEmailInTheAuthentication() {
        // given
        User player = userProvisioningService.createUser(unique("player"), "Player", List.of(RoleName.PLAYER));
        authenticateAs(player, RoleName.PLAYER);

        // when
        User currentUser = currentUserService.currentUser();
        Optional<Long> currentUserId = currentUserService.currentUserId();
        boolean administrator = currentUserService.currentUserIsAdministrator();

        // then
        assertThat(currentUser).isEqualTo(player);
        assertThat(currentUserId).contains(player.getId());
        assertThat(administrator).isFalse();
    }

    @Test
    void authenticatedAdministratorIsRecognizedAsSuch() {
        // given
        User admin = userProvisioningService.createUser(unique("admin"), "Admin", List.of(RoleName.ADMINISTRATOR));
        authenticateAs(admin, RoleName.ADMINISTRATOR);

        // when
        User currentUser = currentUserService.currentUser();
        boolean administrator = currentUserService.currentUserIsAdministrator();

        // then
        assertThat(currentUser).isEqualTo(admin);
        assertThat(administrator).isTrue();
    }

    // Same shape LoginLinkSessionService.establish() builds: name = e-mail, authorities = ROLE_*.
    private static void authenticateAs(User user, String roleName) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                user.getEmail(), null, AuthorityUtils.createAuthorityList("ROLE_" + roleName)));
    }
}
