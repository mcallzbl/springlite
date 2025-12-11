package com.mcallzbl.springlite.core.convert.support;

import com.mcallzbl.springlite.core.convert.converter.Converter;
import org.jspecify.annotations.Nullable;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/8
 */
final class StringToCharacterConverter implements Converter<String, @Nullable Character> {

    @Override
    public @Nullable Character convert(String source) {
        if (source.isEmpty()) {
            return null;
        }
        if (source.length() > 1) {
            throw new IllegalArgumentException(
                    "只能将长度为1的[字符串]转换为[字符]；字符串值 '" + source + "' 的长度为 " + source.length());
        }
        return source.charAt(0);
    }

}