package com.mcallzbl.springlite.core.convert.converter;

import com.mcallzbl.springlite.util.Assert;
import org.jspecify.annotations.Nullable;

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

    /**
     * 链式组合转换器，当前转换器作为前置转换
     *
     * @param after 后置转换器
     * @param <U>   最终转换类型
     * @return 组合后的转换器
     */
    default <U> Converter<S, @Nullable U> andThen(Converter<? super T, ? extends @Nullable U> after) {
        Assert.notNull(after, "'after' 不能为null");
        return (S s) -> {
            T initialResult = convert(s);
            return (initialResult != null ? after.convert(initialResult) : null);
        };
    }
}
