package dev.leilaalgarve.jogoacoes.common.logging;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.catchThrowable;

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

    @ParameterizedTest
    @ValueSource(strings = {
            "@exemplo.com",
            "Liga @exemplo.com",
            "Liga '@exemplo.com'",
            "Liga \"@exemplo.com\"",
            "Liga \"A\" e \"@exemplo.com\"",
            "{\"name\":\"@exemplo.com\"}",
            "Liga name=@exemplo.com",
            "Copa (@exemplo.com)",
            "Copa,@exemplo.com",
            "Copa:@exemplo.com",
            "Copa;@exemplo.com",
            "Copa)@exemplo.com",
            "Copa]@exemplo.com",
            "Copa>@exemplo.com",
            "Copa\\@exemplo.com",
            "Copa.@exemplo.com",
            "Copa 5\"@exemplo.com",
            "Copa\n@exemplo.com",
            "Liga: @exemplo.com, @exemplo.org",
            "Liga do joao @ exemplo.com",
            "Node@1f2e3d"
    })
    void aTextThatHasNoEmailAddressIsKept(String text) {
        // given
        record Competition(String name) {
        }

        // when
        List<String> summaries = List.of(
                LogFormatter.summarize(text),
                LogFormatter.summarize(new Competition(text)).transform(LogFormatterTest::onlyValue),
                LogFormatter.summarize(Map.of("name", text)).transform(LogFormatterTest::onlyValue));

        // then
        assertThat(summaries).containsOnly(text);
    }

    @Test
    void aMapKeyThatHasNoEmailAddressIsKept() {
        // given
        Map<String, Integer> playersByDomain = Map.of("@exemplo.com", 3);

        // when
        String summary = LogFormatter.summarize(playersByDomain);

        // then
        assertThat(summary).isEqualTo("{\"@exemplo.com\":3}");
    }

    @Test
    void aTextWithoutEmailAddressIsKeptWhenTheObjectFallsBackToToString() {
        // given
        Node node = new Node("@exemplo.com");
        node.other = node;

        // when
        String summary = LogFormatter.summarize(node);

        // then
        assertThat(summary).isEqualTo("Node{@exemplo.com}");
    }

    @ParameterizedTest
    @ValueSource(strings = {"joao", "joao+teste", "joao.silva", "j", "joão", "_", "joao'", "joao=", "*", "\"joao\"",
            "\"joao silva\"", "\"joao@casa\"", "\" \""})
    void hidesTheDomainOfAnyValidEmailAddress(String localPart) {
        // given
        record Request(String email) {
        }
        String email = localPart + "@mail.exemplo.com.br";

        // when
        List<String> summaries = List.of(
                LogFormatter.summarize(email),
                LogFormatter.summarize(new Request(email)).transform(LogFormatterTest::onlyValue),
                LogFormatter.summarize(Map.of("email", email)).transform(LogFormatterTest::onlyValue));

        // then
        assertThat(summaries).containsOnly(localPart + "@***");
    }

    @ParameterizedTest
    @ValueSource(strings = {"joao", "joao+teste", "joão", "joao'", "\"joao\"", "\"joao silva\""})
    void hidesTheDomainOfAnEmailAddressInTheMiddleOfAText(String localPart) {
        // given
        String text = "Login link issued to %s@exemplo.com.".formatted(localPart);

        // when
        String summary = LogFormatter.summarize(text);

        // then
        assertThat(summary).isEqualTo("Login link issued to %s@***.".formatted(localPart));
    }

    @Test
    void hidesTheDomainOfAnEmailAddressInAMapKey() {
        // given
        Map<String, Integer> entriesByEmail = Map.of("joao@exemplo.com", 3);

        // when
        String summary = LogFormatter.summarize(entriesByEmail);

        // then
        assertThat(summary).isEqualTo("{\"joao@***\":3}");
    }

    @Test
    void hidesTheDomainOfAnEmailAddressInAValueThatIsNotAString() {
        // given
        record Contact(URI address, StringBuilder note) {
        }
        Contact contact = new Contact(URI.create("mailto:joao@exemplo.com"), new StringBuilder("ana@exemplo.com"));

        // when
        String summary = LogFormatter.summarize(contact);

        // then
        assertThat(summary).isEqualTo("{\"address\":\"mailto:joao@***\",\"note\":\"ana@***\"}");
    }

    @Test
    void hidesTheDomainOfAnEmailAddressWhenTheObjectFallsBackToToString() {
        // given
        Node node = new Node("joao@exemplo.com");
        node.other = node;

        // when
        String summary = LogFormatter.summarize(node);

        // then
        assertThat(summary).isEqualTo("Node{joao@***}");
    }

    @ParameterizedTest
    @ValueSource(strings = {"x@a", "\"x\"@a"})
    void aHugeDomainIsHiddenWithoutOverflowingTheStack(String start) {
        // given
        String email = start + ".a".repeat(100_000);

        // when
        String[] summary = new String[1];
        Throwable failure = catchThrowable(() -> summary[0] = LogFormatter.summarize(email));

        // then
        assertThat(failure).isNull();
        assertThat(summary[0]).isEqualTo(start.replace("@a", "@***"));
    }

    @Test
    void aHugeTextWithoutEmailAddressIsKeptWithoutOverflowingTheStack() {
        // given
        record Competition(String name) {
        }
        String name = "@a" + ".a".repeat(100_000);

        // when
        String[] summary = new String[1];
        Throwable failure = catchThrowable(() -> summary[0] = LogFormatter.summarize(new Competition(name)));

        // then
        assertThat(failure).isNull();
        assertThat(summary[0]).isEqualTo("{\"name\":\"" + name + "\"}");
    }

    /** The text of the only field of a JSON object, as it was before being escaped. */
    private static String onlyValue(String json) {
        return JsonMapper.shared().readTree(json).iterator().next().asString();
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
