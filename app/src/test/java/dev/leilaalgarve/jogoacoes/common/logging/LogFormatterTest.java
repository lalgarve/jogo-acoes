package dev.leilaalgarve.jogoacoes.common.logging;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class LogFormatterTest {

    @Test
    void truncatesAListOfMoreThanOneItemToTheFirstPlusRemainingCount() {
        List<String> emails = List.of("joao@exemplo.com", "maria@exemplo.com", "ana@exemplo.com",
                "carlos@exemplo.com", "beatriz@exemplo.com", "lucas@exemplo.com", "paula@exemplo.com",
                "rafael@exemplo.com", "sofia@exemplo.com", "tiago@exemplo.com");

        assertThat(LogFormatter.summarize(emails)).isEqualTo("joao@***+[9]");
    }

    @Test
    void truncatesAMapOfMoreThanOneItemToTheFirstEntryPlusRemainingCount() {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Sec-CH-UA-Platform", "Windows");
        headers.put("Sec-CH-UA-Mobile", "?0");

        assertThat(LogFormatter.summarize(headers)).isEqualTo("Sec-CH-UA-Platform=Windows+[1]");
    }

    @Test
    void aCollectionWithZeroItemsIsNotTruncated() {
        assertThat(LogFormatter.summarize(List.of())).isEqualTo("[]");
    }

    @Test
    void aCollectionWithOneItemIsNotTruncated() {
        assertThat(LogFormatter.summarize(List.of("joao@exemplo.com"))).isEqualTo("[\"joao@***\"]");
    }

    @Test
    void anOrdinaryObjectIsSerializedWhole() {
        record Point(int x, int y) {
        }

        assertThat(LogFormatter.summarize(new Point(1, 2))).isEqualTo("{\"x\":1,\"y\":2}");
    }

    @Test
    void anObjectWithACyclicReferenceFallsBackToToStringInsteadOfThrowing() {
        Node a = new Node("a");
        Node b = new Node("b");
        a.other = b;
        b.other = a;

        assertThatCode(() -> LogFormatter.summarize(a)).doesNotThrowAnyException();
        assertThat(LogFormatter.summarize(a)).isEqualTo(a.toString());
    }

    @Test
    void omitsSensitiveFieldsAtAnyDepthAndKeepsTheOthers() {
        // given
        record Link(long id, String token) {
        }
        record Session(long id, String httpSessionId, Link linkRecord) {
        }

        // when
        String summary = LogFormatter.summarize(new Session(1, "session-secret", new Link(2, "token-secret")));

        // then
        assertThat(summary).isEqualTo("{\"id\":1,\"linkRecord\":{\"id\":2}}");
    }

    @Test
    void omitsSensitiveFieldsOfTheItemKeptFromATruncatedList() {
        // given
        record Email(String email, String link) {
        }
        Email first = new Email("joao@exemplo.com", "https://exemplo.com/login-links/token-secret");

        // when
        String summary = LogFormatter.summarize(List.of(first, first, first));

        // then
        assertThat(summary).isEqualTo("{\"email\":\"joao@***\"}+[2]");
    }

    @Test
    void omitsTheValueOfSensitiveArgumentsAndKeepsTheirPosition() {
        // given
        String[] names = {"id", "token", "httpSessionId", "captchaToken", "email"};
        Object[] values = {1L, "token-secret", "session-secret", "captcha-secret", "joao@exemplo.com"};

        // when
        String summary = LogFormatter.summarizeArguments(names, values);

        // then
        assertThat(summary).isEqualTo("1, [omitted], [omitted], [omitted], joao@***");
    }

    @Test
    void omitsEveryArgumentWhenTheParameterNamesAreUnknown() {
        // given
        Object[] values = {1L, "token-secret"};

        // when
        String summary = LogFormatter.summarizeArguments(null, values);

        // then
        assertThat(summary).isEqualTo("[omitted], [omitted]");
    }

    @Test
    void hidesTheDomainOfAnEmailAddressInsideAText() {
        // given
        record Entry(String message) {
        }

        // when
        String summary = LogFormatter.summarize(new Entry("Login link issued to joao+teste@mail.exemplo.com.br."));

        // then
        assertThat(summary).isEqualTo("{\"message\":\"Login link issued to joao+teste@***.\"}");
    }

    @Test
    void hidesTheDomainOfAnEmailAddressWithAQuotedLocalPart() {
        // given
        String email = "\"joao\"@exemplo.com";

        // when
        String summary = LogFormatter.summarize(email);

        // then
        assertThat(summary).isEqualTo("\"joao\"@***");
    }

    @Test
    void hidesTheDomainOfAnEmailAddressWithAQuotedLocalPartInsideAnObject() {
        // given
        record Request(String email) {
        }

        // when
        String summary = LogFormatter.summarize(new Request("\"joao\"@exemplo.com"));

        // then
        assertThat(summary).isEqualTo("{\"email\":\"\\\"joao\\\"@***\"}");
    }

    @Test
    void anAtSignThatIsNotAnEmailAddressIsKept() {
        // given
        String text = "Node@1f2e3d and @exemplo.com";

        // when
        String summary = LogFormatter.summarize(text);

        // then
        assertThat(summary).isEqualTo(text);
    }

    // Public fields -- Jackson's default visibility only auto-detects public fields, and this
    // needs it to actually attempt the cyclic traversal (and hit the depth-limit guard that
    // makes it throw) instead of finding nothing serializable and returning "{}".
    static class Node {
        public String name;
        public Node other;

        Node(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "Node{" + name + "}";
        }
    }
}
