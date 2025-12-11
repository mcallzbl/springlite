package com.mcallzbl.springlite.core.convert;

import org.jspecify.annotations.Nullable;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/5
 * 类型转换服务接口
 */
public interface ConversionService {

    /**
     * 判断是否可以将源类型对象转换为目标类型
     *
     * @param sourceType 源类型
     * @param targetType 目标类型
     * @return 如果可以转换则返回true
     */
    boolean canConvert(@Nullable Class<?> sourceType, Class<?> targetType);

    /**
     * 将源对象转换为目标类型
     *
     * @param source     源对象
     * @param targetType 目标类型
     * @param <T>        目标类型泛型
     * @return 转换后的目标类型对象
     * @throws ConversionException 如果转换失败
     */
    <T> @Nullable T convert(@Nullable Object source, Class<T> targetType);
}