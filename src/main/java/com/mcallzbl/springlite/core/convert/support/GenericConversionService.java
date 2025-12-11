package com.mcallzbl.springlite.core.convert.support;

import com.mcallzbl.springlite.core.DecoratingProxy;
import com.mcallzbl.springlite.core.convert.ConversionException;
import com.mcallzbl.springlite.core.convert.ResolvableType;
import com.mcallzbl.springlite.core.convert.converter.*;
import com.mcallzbl.springlite.util.Assert;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/8
 */
public class GenericConversionService implements ConfigurableConversionService {

    private final Map<GenericConverter.ConvertiblePair, GenericConverter> converters
            = new ConcurrentHashMap<>(256);

    private final Map<Class<?>, Map<Class<?>, GenericConverter>> converterCache
            = new ConcurrentHashMap<>(256);

    /**
     * 判断是否可以将源类型对象转换为目标类型
     *
     * @param sourceType 源类型
     * @param targetType 目标类型
     * @return 如果可以转换则返回true
     */
    @Override
    public boolean canConvert(@Nullable Class<?> sourceType, Class<?> targetType) {
        if (sourceType == null) {
            return true;
        }
        if (targetType == null) {
            throw new IllegalArgumentException("Target type to convert to cannot be null");
        }
        Assert.notNull(targetType, "目标类型不能为空");

        // 如果源类型可分配给目标类型，不需要转换
        if (targetType.isAssignableFrom(sourceType)) {
            return true;
        }

        // 查找转换器，如果找到则可以转换
        return getConverter(sourceType, targetType) != null;
    }

    /**
     * 获取源类型到目标类型的转换器
     *
     * @param sourceType 源类型
     * @param targetType 目标类型
     * @return 找到的转换器，如果没有找到则返回null
     */
    protected GenericConverter getConverter(Class<?> sourceType, Class<?> targetType) {
        // 先从缓存中查找
        Map<Class<?>, GenericConverter> targetConverters = this.converterCache.get(sourceType);
        if (targetConverters != null) {
            GenericConverter converter = targetConverters.get(targetType);
            if (converter != null) {
                return converter;
            }
        }

        // 查找所有可能的转换器
        GenericConverter converter = find(sourceType, targetType);
        if (converter != null) {
            // 缓存找到的转换器
            if (targetConverters == null) {
                targetConverters = new ConcurrentHashMap<>(4);
                this.converterCache.put(sourceType, targetConverters);
            }
            targetConverters.put(targetType, converter);
        }

        return converter;
    }

    /**
     * 查找所有可能的转换器
     *
     * @param sourceType 源类型
     * @param targetType 目标类型
     * @return 找到的转换器，如果没有找到则返回null
     */
    private GenericConverter find(Class<?> sourceType, Class<?> targetType) {
        // 遍历所有转换器，查找匹配的转换器
        List<Class<?>> sourceCandidates = getClassHierarchy(sourceType);
        List<Class<?>> targetCandidates = getClassHierarchy(targetType);

        for (Class<?> sourceCandidate : sourceCandidates) {
            for (Class<?> targetCandidate : targetCandidates) {
                GenericConverter.ConvertiblePair convertiblePair = new GenericConverter.ConvertiblePair(sourceCandidate, targetCandidate);
                GenericConverter converter = this.converters.get(convertiblePair);
                if (converter != null) {
                    // 检查有条件转换器的匹配条件
                    if (!(converter instanceof ConditionalConverter) ||
                            ((ConditionalConverter) converter).matches(sourceType, targetType)) {
                        return converter;
                    }
                }
            }
        }

        return null;
    }

    /**
     * 获取类及其所有父类和接口的层次结构
     *
     * @param type 要处理的类型
     * @return 类层次结构列表
     */
    private List<Class<?>> getClassHierarchy(Class<?> type) {
        List<Class<?>> hierarchy = new ArrayList<>();
        Set<Class<?>> visited = new HashSet<>();
        collectClassHierarchy(type, hierarchy, visited);
        return hierarchy;
    }

    /**
     * 递归收集类及其所有父类和接口
     *
     * @param type      要处理的类型
     * @param hierarchy 类层次结构列表
     * @param visited   已访问过的类型集合
     */
    private void collectClassHierarchy(Class<?> type, List<Class<?>> hierarchy, Set<Class<?>> visited) {
        if (type == null || visited.contains(type)) {
            return;
        }

        visited.add(type);
        hierarchy.add(type);

        // 收集接口
        for (Class<?> interfaceType : type.getInterfaces()) {
            collectClassHierarchy(interfaceType, hierarchy, visited);
        }

        // 收集父类
        collectClassHierarchy(type.getSuperclass(), hierarchy, visited);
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
        if (source == null) {
            return null;
        }

        Class<?> sourceType = source.getClass();

        // 如果源类型可分配给目标类型，直接转换
        if (targetType.isAssignableFrom(sourceType)) {
            @SuppressWarnings("unchecked")
            T result = (T) source;
            return result;
        }
        GenericConverter converter = getConverter(sourceType, targetType);
        if (converter == null) {
            throw new ConversionException("No converter found for converting from " + sourceType.getName() + " to " + targetType.getName());
        }
        // 执行转换
        @SuppressWarnings("unchecked")
        T result = (T) converter.convert(source, sourceType, targetType);
        return result;
    }

    @Override
    public void addConverter(Converter<?, ?> converter) {
        ResolvableType[] typeInfo = getRequiredTypeInfo(converter.getClass(), Converter.class);
        if (typeInfo == null && converter instanceof DecoratingProxy decoratingProxy) {
            typeInfo = getRequiredTypeInfo(decoratingProxy.getDecoratedClass(), Converter.class);
        }
        if (typeInfo == null) {
            throw new IllegalArgumentException("Unable to determine source type <S> and target type <T> for your " +
                    "Converter [" + converter.getClass().getName() + "]; does the class parameterize those types?");
        }
        addConverter(new ConverterAdapter(converter, typeInfo[0], typeInfo[1]));
    }

    public void addConverter(GenericConverter converter) {
        Set<GenericConverter.ConvertiblePair> convertibleTypes = converter.getConvertibleTypes();
        if (convertibleTypes != null) {
            for (GenericConverter.ConvertiblePair convertiblePair : convertibleTypes) {
                this.converters.put(convertiblePair, converter);
                this.converterCache.clear();
            }
        }
    }

    @Override
    public void removeConvertible(Class<?> sourceType, Class<?> targetType) {
        Assert.notNull(sourceType, "源类型不能为空");
        Assert.notNull(targetType, "目标类型不能为空");

        // 创建转换对
        GenericConverter.ConvertiblePair convertiblePair = new GenericConverter.ConvertiblePair(sourceType, targetType);

        // 从主转换器映射中移除
        GenericConverter removedConverter = this.converters.remove(convertiblePair);

        if (removedConverter != null) {
            // 清除相关缓存
            this.converterCache.clear();
        }
    }

    @Override
    public void addConverterFactory(ConverterFactory<?, ?> factory) {
        ResolvableType[] typeInfo = getRequiredTypeInfo(factory.getClass(), ConverterFactory.class);
        Class<?> sourceType = typeInfo[0].resolve();
        Class<?> targetType = typeInfo[1].resolve();

        addConverter(new ConverterFactoryAdapter(factory, sourceType, targetType));
    }

    private ResolvableType @Nullable [] getRequiredTypeInfo(Class<?> converterClass, Class<?> genericIfc) {
        ResolvableType resolvableType = ResolvableType.forClass(converterClass).as(genericIfc);
        ResolvableType[] generics = resolvableType.getGenerics();
        if (generics.length < 2) {
            return null;
        }
        Class<?> sourceType = generics[0].resolve();
        Class<?> targetType = generics[1].resolve();
        if (sourceType == null || targetType == null) {
            return null;
        }
        return generics;
    }

    /**
     * Converter适配器，将Converter适配为GenericConverter
     */
    private final class ConverterAdapter implements ConditionalGenericConverter {
        private final Converter<Object, Object> converter;
        private final GenericConverter.ConvertiblePair typeInfo;

        @SuppressWarnings("unchecked")
        public ConverterAdapter(Converter<?, ?> converter, ResolvableType sourceType, ResolvableType targetType) {
            this.converter = (Converter<Object, Object>) converter;
            this.typeInfo = new ConvertiblePair(sourceType.toClass(), targetType.toClass());
        }

        @Override
        public Set<GenericConverter.ConvertiblePair> getConvertibleTypes() {
            return Collections.singleton(this.typeInfo);
        }

        @Override
        public boolean matches(Class<?> sourceType, Class<?> targetType) {
            // 简单实现，始终返回true，表示无条件匹配
            return true;
        }

        @Override
        public Object convert(Object source, Class<?> sourceType, Class<?> targetType) {
            if (source == null) {
                //简单实现 直接返回null
                return null;
            }
            return this.converter.convert(source);
        }
    }

    private final class ConverterFactoryAdapter implements ConditionalGenericConverter {
        private final ConverterFactory<Object, Object> converterFactory;
        private final Class<?> sourceType;
        private final Class<?> targetType;

        @SuppressWarnings("unchecked")
        public ConverterFactoryAdapter(ConverterFactory<?, ?> converterFactory, Class<?> sourceType, Class<?> targetType) {
            this.converterFactory = (ConverterFactory<Object, Object>) converterFactory;
            this.sourceType = sourceType;
            this.targetType = targetType;
        }

        @Override
        public Set<GenericConverter.ConvertiblePair> getConvertibleTypes() {
            return Collections.singleton(new GenericConverter.ConvertiblePair(this.sourceType, this.targetType));
        }

        @Override
        public boolean matches(Class<?> sourceType, Class<?> targetType) {
            // 检查targetType是否是targetType的子类
            return this.sourceType.isAssignableFrom(sourceType) && this.targetType.isAssignableFrom(targetType);
        }

        @Override
        public Object convert(Object source, Class<?> sourceType, Class<?> targetType) {
            if (source == null) {
                return null;
            }
            return this.converterFactory.getConverter(targetType).convert(source);
        }
    }

}
