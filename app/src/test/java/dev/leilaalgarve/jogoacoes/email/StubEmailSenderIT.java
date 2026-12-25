package dev.leilaalgarve.jogoacoes.email;

import dev.leilaalgarve.jogoacoes.email.SentEmail;
import dev.leilaalgarve.jogoacoes.email.SentEmailRepository;
import dev.leilaalgarve.jogoacoes.user.User;
import dev.leilaalgarve.jogoacoes.user.UserRepository;
import dev.leilaalgarve.jogoacoes.user.UserRoleRepository;
import dev.leilaalgarve.jogoacoes.user.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.Map;
import java.util.UUID;

import static dev.leilaalgarve.jogoacoes.common.testsupport.TestEmails.fixed;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

// Guards against @DataJpaTest's default behavior of swapping in an embedded database --
// not that one is even on the classpath to swap in (specs/05-028-testes-exigem-docker-real/
// plan.md: no H2 dependency anywhere in this project), but explicit is cheaper than relying on
// that absence. flyway.locations points at the Postgres-specific migrations (GRANT/REVOKE),
// which only work against the real PostgreSQL this is meant to keep using.
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DataJpaTest
class StubEmailSenderIT {

    @Autowired
    private SentEmailRepository sentEmailRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    private EmailSender emailSender;

    // sent_email is insert-only (no UPDATE/DELETE grant in production, see
    // memory/constitution.md) and lives in the same real PostgreSQL database shared by every
    // test class in the same Maven run (and across runs -- specs/05-028-testes-exigem-docker-
    // real/plan.md) -- Cucumber's @SpringBootTest scenarios hit real HTTP endpoints and commit
    // for real, unlike this @DataJpaTest's own rolled-back transaction. So the table can
    // already hold rows from other tests by the time these run; assertions below look up the
    // exact row this test created (by its own unique link) and check the count grew by
    // exactly one, instead of assuming the table starts empty.
    @Test
    void recordsTheSendWithTheAssociatedUser() {
        // given
        emailSender = newStubEmailSender();
        User user = userRepository.save(newUser(fixed("alice")));
        long before = sentEmailRepository.count();
        String link = "https://jogo-acoes.example/login/" + UUID.randomUUID();

        // when
        emailSender.send(new TestEmail(user.getId(), fixed("alice"), link, "login-link"));

        // then
        assertThat(sentEmailRepository.count()).isEqualTo(before + 1);
        SentEmail sent = sentEmailRepository.findByLink(link).orElseThrow();
        assertThat(sent.getUser().getId()).isEqualTo(user.getId());
        assertThat(sent.getEmail()).isEqualTo(fixed("alice"));
        assertThat(sent.getLink()).isEqualTo(link);
        assertThat(sent.getTemplate()).isEqualTo("login-link");
        assertThat(sent.getSentAt()).isNotNull();
    }

    @Test
    void recordsTheSendWithoutAUserWhenRecipientHasNoAccountYet() {
        // given
        emailSender = newStubEmailSender();
        long before = sentEmailRepository.count();
        String link = "https://jogo-acoes.example/entry/" + UUID.randomUUID();

        // when
        emailSender.send(new TestEmail(null, fixed("bob"), link, "registration-link"));

        // then
        assertThat(sentEmailRepository.count()).isEqualTo(before + 1);
        SentEmail sent = sentEmailRepository.findByLink(link).orElseThrow();
        assertThat(sent.getUser()).isNull();
        assertThat(sent.getTemplate()).isEqualTo("registration-link");
    }

    @Test
    void rejectsAnUnknownUserId() {
        // given
        emailSender = newStubEmailSender();

        // when
        // Long.MAX_VALUE, not a low fixed ID like 999L: this shared database accumulates
        // rows across the whole test run (see class-level note above), so a low ID could
        // eventually collide with a real user once enough tests have run before this one.
        Throwable thrown = catchThrowable(() -> emailSender.send(new TestEmail(Long.MAX_VALUE, fixed("carol"),
                "https://jogo-acoes.example/invite/qqq", "invite")));

        // then
        assertThat(thrown).isInstanceOf(IllegalStateException.class);
    }

    /** Spec 05-061: the stub only records; which client built the e-mail doesn't matter here. */
    private record TestEmail(Long userId, String recipient, String link, String templateName) implements OutgoingEmail {
        @Override
        public Map<String, Object> templateData() {
            return Map.of("link", link);
        }
    }

    private EmailSender newStubEmailSender() {
        UserService userService = new UserService(userRepository, userRoleRepository);
        return new StubEmailSender(new SentEmailRecorder(sentEmailRepository, userService));
    }

    private static User newUser(String email) {
        User user = new User();
        user.setName("Test User");
        user.setEmail(email);
        user.setRegistered(true);
        return user;
    }
}
