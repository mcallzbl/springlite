package com.mcallzbl.myspring.core.convert.support;

import com.mcallzbl.myspring.core.convert.ConversionException;
import com.mcallzbl.myspring.core.convert.converter.Converter;
import com.mcallzbl.myspring.core.convert.converter.ConverterFactory;
import org.jspecify.annotations.Nullable;

import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/8
 */
public class GenericConversionService implements ConfigurableConversionService {

    private final Set<Converter<?, ?>> globalConverters = new CopyOnWriteArraySet<>();

    /**
     * 判断是否可以将源类型对象转换为目标类型
     *
     * @param sourceType 源类型
     * @param targetType 目标类型
     * @return 如果可以转换则返回true
     */
    @Override
    public boolean canConvert(@Nullable Class<?> sourceType, Class<?> targetType) {
        return false;
    }

    /**
     * 将源对象转换为目标类型
     *
     * @param source     源对象
     * @param targetType 目标类型
     * @return 转换后的目标类型对象
     * @throws ConversionException 如果转换失败
     */
    @Override
    public <T> @Nullable T convert(@Nullable Object source, Class<T> targetType) {
        return null;
    }

    @Override
    public void addConverter(Converter<?, ?> converter) {

    }

    @Override
    public void removeConvertible(Class<?> sourceType, Class<?> targetType) {

    }

    @Override
    public void addConverterFactory(ConverterFactory<?, ?> factory) {

    }
}
