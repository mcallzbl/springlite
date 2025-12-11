package com.mcallzbl.springlite.core.convert.converter;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/8
 */
public interface ConverterRegistry {

    void addConverter(Converter<?, ?> converter);

    void removeConvertible(Class<?> sourceType, Class<?> targetType);

    void addConverterFactory(ConverterFactory<?, ?> factory);
}
