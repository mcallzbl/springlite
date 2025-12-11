package com.mcallzbl.springlite.core.convert.support;

import com.mcallzbl.springlite.core.convert.converter.Converter;
import com.mcallzbl.springlite.core.convert.converter.ConverterFactory;
import com.mcallzbl.springlite.util.NumberUtils;
import org.jspecify.annotations.Nullable;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/8
 */
final class StringToNumberConverterFactory implements ConverterFactory<String, Number> {

    @Override
    public <T extends Number> Converter<String, T> getConverter(Class<T> targetType) {
        return new StringToNumber<>(targetType);
    }


    private static final class StringToNumber<T extends Number> implements Converter<String, @Nullable T> {

        private final Class<T> targetType;

        public StringToNumber(Class<T> targetType) {
            this.targetType = targetType;
        }

        @Override
        public @Nullable T convert(String source) {
            if (source.isEmpty()) {
                return null;
            }
            return NumberUtils.parseNumber(source, this.targetType);
        }
    }

}
