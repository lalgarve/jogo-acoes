package dev.leilaalgarve.jogoacoes.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;

import java.util.List;
import java.util.Optional;

import static dev.leilaalgarve.jogoacoes.common.testsupport.TestEmails.unique;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

// Real PostgreSQL, same setup as LogRepositoryIT (specs/05-028-testes-exigem-docker-real).
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DataJpaTest
@Import({UserService.class, UserProvisioningService.class})
// The only class with this configuration: closing its context frees its database connections
// for the rest of the suite (each cached context keeps a pool of its own).
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class UserServiceIT {

    @Autowired
    private UserService userService;

    @Autowired
    private UserProvisioningService userProvisioningService;

    @Autowired
    private UserRepository userRepository;

    @Test
    void findByEmailReturnsTheUserWhetherOrNotRegistered() {
        // given
        User unregistered = unregisteredUser(unique("pending"));

        // when
        Optional<User> found = userService.findByEmail(unregistered.getEmail());
        Optional<User> unknown = userService.findByEmail(unique("nobody"));

        // then
        assertThat(found).contains(unregistered);
        assertThat(unknown).isEmpty();
    }

    @Test
    void findRegisteredByEmailIgnoresUsersWhoHaveNotFinishedRegistration() {
        // given
        User registered = userProvisioningService.createUser(unique("player"), "Player", List.of(RoleName.PLAYER));
        User unregistered = unregisteredUser(unique("pending"));

        // when
        Optional<User> foundRegistered = userService.findRegisteredByEmail(registered.getEmail());
        Optional<User> foundUnregistered = userService.findRegisteredByEmail(unregistered.getEmail());

        // then
        assertThat(foundRegistered).contains(registered);
        assertThat(foundUnregistered).isEmpty();
    }

    @Test
    void getByIdReturnsTheUserOrThrowsWhenItDoesNotExist() {
        // given
        User user = userProvisioningService.createUser(unique("player"), "Player", List.of(RoleName.PLAYER));

        // when
        User found = userService.getById(user.getId());
        Throwable thrown = catchThrowable(() -> userService.getById(Long.MAX_VALUE));

        // then
        assertThat(found).isEqualTo(user);
        assertThat(thrown).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void roleNamesOfAndHasRoleReflectEveryRoleTheUserHolds() {
        // given
        User both = userProvisioningService.createUser(unique("both"), "Both",
                List.of(RoleName.ADMINISTRATOR, RoleName.PLAYER));
        User player = userProvisioningService.createUser(unique("player"), "Player", List.of(RoleName.PLAYER));

        // when
        List<String> rolesOfBoth = userService.roleNamesOf(both.getId());
        boolean bothIsAdministrator = userService.hasRole(both.getId(), RoleName.ADMINISTRATOR);
        boolean playerIsAdministrator = userService.hasRole(player.getId(), RoleName.ADMINISTRATOR);
        boolean playerIsPlayer = userService.hasRole(player.getId(), RoleName.PLAYER);

        // then
        assertThat(rolesOfBoth).containsExactlyInAnyOrder(RoleName.ADMINISTRATOR, RoleName.PLAYER);
        assertThat(bothIsAdministrator).isTrue();
        assertThat(playerIsAdministrator).isFalse();
        assertThat(playerIsPlayer).isTrue();
    }

    private User unregisteredUser(String email) {
        User user = new User();
        user.setName("Pending");
        user.setEmail(email);
        user.setRegistered(false);
        return userRepository.save(user);
    }
}
