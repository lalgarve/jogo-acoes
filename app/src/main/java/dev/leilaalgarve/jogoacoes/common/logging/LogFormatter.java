package dev.leilaalgarve.jogoacoes.common.logging;

import tools.jackson.databind.BeanDescription;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.SerializationConfig;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;
import tools.jackson.databind.ser.BeanPropertyWriter;
import tools.jackson.databind.ser.ValueSerializerModifier;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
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

    /** Needs a dot, so Object.toString()'s {@code Node@1f2e3d} isn't taken for an address. */
    private static final Pattern EMAIL_DOMAIN =
            Pattern.compile("(?<=[^\\s\"@])@[\\p{L}\\p{N}-]+(?:\\.[\\p{L}\\p{N}-]+)+");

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
        return EMAIL_DOMAIN.matcher(toText(value)).replaceAll("@***");
    }

    private static String toText(Object value) {
        if (value instanceof String string) {
            return string;
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(value);
        } catch (RuntimeException e) {
            // e.g. a cyclic JPA relationship -- the log line is expendable, the real call
            // this wraps is not, so fall back instead of propagating.
            return String.valueOf(value);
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
