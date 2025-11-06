package com.mcallzbl.myspring.core.convert.converter;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/5
 */
@FunctionalInterface
public interface Converter<S, T> {
    /**
     * 将源对象转换为目标类型
     *
     * @param source 源对象，不会为null
     * @return 转换后的对象，可能为null
     */
    T convert(S source);
}
