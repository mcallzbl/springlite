package com.mcallzbl.springlite.core.convert.support;

import com.mcallzbl.springlite.core.convert.converter.Converter;
import org.jspecify.annotations.Nullable;

import java.util.Locale;
import java.util.Set;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/8
 */
public class StringToBooleanConverter implements Converter<String, Boolean> {

    private static final Set<String> trueValues = Set.of("true", "on", "yes", "1", "y");

    private static final Set<String> falseValues = Set.of("false", "off", "no", "0", "n", "unknown");

    @Override
    public @Nullable Boolean convert(String source) {
        String value = source.trim();
        if (value.isEmpty()) {
            return null;
        }
        value = value.toLowerCase(Locale.ROOT);
        if (trueValues.contains(value)) {
            return Boolean.TRUE;
        } else if (falseValues.contains(value)) {
            return Boolean.FALSE;
        } else {
            throw new IllegalArgumentException("无效的布尔值'" + source + "'");
        }
    }
}
