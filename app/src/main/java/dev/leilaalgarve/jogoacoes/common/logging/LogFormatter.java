package dev.leilaalgarve.jogoacoes.common.logging;

import tools.jackson.core.JsonGenerator;
import tools.jackson.core.SerializableString;
import tools.jackson.core.util.JsonGeneratorDelegate;
import tools.jackson.databind.BeanDescription;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.SerializationConfig;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;
import tools.jackson.databind.ser.BeanPropertyWriter;
import tools.jackson.databind.ser.ValueSerializerModifier;

import java.io.StringWriter;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Truncates a long {@code Collection}/{@code Map} before it's logged (spec 05-011): more than
 * one item keeps only the first, followed by {@code +[N]} (N = remaining count) -- e.g. a list
 * of 10 e-mails becomes {@code joao@***+[9]}. Applied to one argument/return value at
 * a time by the three logging aspects, not recursively inside the kept first item.
 *
 * <p>Never writes a value that works as a credential (finding APP-004, spec 05-069): a field in
 * {@link #SENSITIVE_NAMES} is left out at any depth, and an argument with one of those names is
 * replaced by {@value #OMITTED}. E-mail addresses, wherever they appear, keep only the part
 * before the @.
 */
public final class LogFormatter {

    /** {@code link} is SentEmail's: the login URL, with the token in it. */
    private static final Set<String> SENSITIVE_NAMES = Set.of("token", "httpSessionId", "captchaToken", "link");
    private static final String OMITTED = "[omitted]";

    // Needs a dot, so Object.toString()'s Node@1f2e3d isn't taken for an address. Possessive
    // quantifiers (++): the others overflow the stack on a domain with thousands of dots.
    private static final Pattern AT_AND_DOMAIN = Pattern.compile("@[\\p{L}\\p{N}-]++(?:\\.[\\p{L}\\p{N}-]++)++");

    private static final String LETTER_OR_DIGIT = "[\\p{L}\\p{M}\\p{N}_]";
    private static final String UNQUOTED_CHAR = "[^\\s@\"(),.:;<>\\[\\]\\\\]";
    private static final String QUOTED_CHAR = "(?:[^\"\\\\]|\\\\.)";

    /** What the validation accepts before the @, when the address is the whole text. */
    private static final Pattern LOCAL_PART = Pattern.compile("%1$s(?:\\.%1$s)*".formatted(
            "(?:" + UNQUOTED_CHAR + "+|\"" + QUOTED_CHAR + "+\")"));

    /**
     * In the middle of a text, punctuation before the @ isn't a local part: '@exemplo.com',
     * name=@exemplo.com, Node{@exemplo.com}. It needs a letter or a digit, and can't end with a dot,
     * an equals sign or an opening brace.
     * A quoted one starts a word, so in "A" e "@exemplo.com" the quoted text isn't " e ".
     */
    private static final Pattern ENDS_WITH_LOCAL_PART = Pattern.compile(
            LETTER_OR_DIGIT + "(?:" + UNQUOTED_CHAR + "|\\.)*(?<![.={])\\z"
            + "|(?:\\A|[\\s<(\\[{,;:=|\\\\])\"" + QUOTED_CHAR + "*" + LETTER_OR_DIGIT + QUOTED_CHAR + "*\\\\?\"\\z");

    /** The longest valid local part (64), its quotes and the character before them. */
    private static final int LOCAL_PART_WINDOW = 67;

    private static final ObjectMapper OBJECT_MAPPER = JsonMapper.builder()
            .addModule(new SimpleModule().setSerializerModifier(new SensitiveFieldRemover()))
            .build();

    private LogFormatter() {
    }

    public static String summarize(Object value) {
        if (value instanceof Collection<?> collection && collection.size() > 1) {
            return serialize(collection.iterator().next()) + "+[" + (collection.size() - 1) + "]";
        }
        if (value instanceof Map<?, ?> map && map.size() > 1) {
            Map.Entry<?, ?> first = map.entrySet().iterator().next();
            return serialize(first.getKey()) + "=" + serialize(first.getValue()) + "+[" + (map.size() - 1) + "]";
        }
        return serialize(value);
    }

    /**
     * The arguments of a call, in order. {@code names} is null when the parameter names aren't
     * available: nothing tells a token from an id then, so every value is omitted.
     */
    public static String summarizeArguments(String[] names, Object[] values) {
        return IntStream.range(0, values.length)
                .mapToObj(i -> names == null || SENSITIVE_NAMES.contains(names[i]) ? OMITTED : summarize(values[i]))
                .collect(Collectors.joining(", "));
    }

    // A String logs as itself, not JSON-quoted -- matches the spec's own example
    // (joao@***+[9], not "joao@***"+[9]) and reads better in a DEBUG line than
    // an escaped-quotes JSON string would.
    private static String serialize(Object value) {
        if (value instanceof String string) {
            return hideEmailDomains(string);
        }
        StringWriter json = new StringWriter();
        try (JsonGenerator generator = new EmailDomainHidingGenerator(OBJECT_MAPPER.createGenerator(json))) {
            OBJECT_MAPPER.writeValue(generator, value);
        } catch (RuntimeException e) {
            // e.g. a cyclic JPA relationship -- the log line is expendable, the real call
            // this wraps is not, so fall back instead of propagating.
            return hideEmailDomains(String.valueOf(value));
        }
        return json.toString();
    }

    private static String hideEmailDomains(String text) {
        return AT_AND_DOMAIN.matcher(text).replaceAll(match ->
                followsLocalPart(text, match) ? "@***" : Matcher.quoteReplacement(match.group()));
    }

    /** Without a local part before it, @exemplo.com is not an e-mail address and is kept. */
    private static boolean followsLocalPart(String text, MatchResult domain) {
        String before = text.substring(Math.max(0, domain.start() - LOCAL_PART_WINDOW), domain.start());
        boolean wholeText = domain.end() == text.length() && before.length() == domain.start();
        return wholeText && LOCAL_PART.matcher(before).matches() || ENDS_WITH_LOCAL_PART.matcher(before).find();
    }

    /**
     * Hides the domains in each text before it becomes JSON: afterwards, the quotes around a text
     * look like part of it. Covers every value written as text, not only Strings, and map keys.
     */
    private static final class EmailDomainHidingGenerator extends JsonGeneratorDelegate {

        EmailDomainHidingGenerator(JsonGenerator generator) {
            super(generator);
        }

        @Override
        public JsonGenerator writeName(String name) {
            return super.writeName(hideEmailDomains(name));
        }

        @Override
        public JsonGenerator writeString(String value) {
            return super.writeString(value == null ? null : hideEmailDomains(value));
        }

        @Override
        public JsonGenerator writeString(char[] text, int offset, int length) {
            return writeString(new String(text, offset, length));
        }

        @Override
        public JsonGenerator writeString(SerializableString value) {
            return writeString(value.getValue());
        }
    }

    private static final class SensitiveFieldRemover extends ValueSerializerModifier {

        @Override
        public List<BeanPropertyWriter> changeProperties(SerializationConfig config, BeanDescription.Supplier beanDesc,
                                                         List<BeanPropertyWriter> beanProperties) {
            return beanProperties.stream()
                    .filter(property -> !SENSITIVE_NAMES.contains(property.getName()))
                    .toList();
        }
    }
}
