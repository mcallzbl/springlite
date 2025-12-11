package com.mcallzbl.springlite.core.convert.support;

import com.mcallzbl.springlite.core.convert.converter.Converter;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/8
 */
final class ObjectToStringConverter implements Converter<Object, String> {

    @Override
    public String convert(Object source) {
        return source.toString();
    }

}