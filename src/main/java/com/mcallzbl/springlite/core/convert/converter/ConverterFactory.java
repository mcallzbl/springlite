package com.mcallzbl.springlite.core.convert.converter;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/8
 */
public interface ConverterFactory<S, R> {

    <T extends R> Converter<S, T> getConverter(Class<T> targetType);

}
