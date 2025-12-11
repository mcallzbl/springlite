package com.mcallzbl.springlite.core.convert.support;

import com.mcallzbl.springlite.core.convert.converter.Converter;
import com.mcallzbl.springlite.core.convert.converter.ConverterFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * GenericConversionService的测试类
 */
class GenericConversionServiceTest {

    private GenericConversionService conversionService;

    @BeforeEach
    void setUp() {
        conversionService = new GenericConversionService();
    }

    @Test
    void testCanConvert_SameType() {
        assertTrue(conversionService.canConvert(String.class, String.class));
        assertTrue(conversionService.canConvert(Integer.class, Number.class));
    }

    @Test
    void testCanConvert_WithNullSourceType() {
        assertTrue(conversionService.canConvert(null, String.class));
    }

    @Test
    void testCanConvert_WithNullTargetType() {
        assertThrows(IllegalArgumentException.class, () -> {
            conversionService.canConvert(String.class, null);
        });
    }

    @Test
    void testAddConverter() {
        conversionService.addConverter(new StringToIntegerConverter());
        assertTrue(conversionService.canConvert(String.class, Integer.class));
    }

    @Test
    void testConvert() {
        conversionService.addConverter(new StringToIntegerConverter());

        Integer result = conversionService.convert("123", Integer.class);
        assertEquals(123, result);
    }

    @Test
    void testConvert_WithNullSource() {
        String result = conversionService.convert(null, String.class);
        assertNull(result);
    }

    @Test
    void testConvert_SameType() {
        String source = "hello";
        String result = conversionService.convert(source, String.class);
        assertEquals(source, result);
    }

    @Test
    void testConvert_NoConverterFound() {
        assertThrows(Exception.class, () -> {
            conversionService.convert("hello", Integer.class);
        });
    }

    @Test
    void testRemoveConvertible() {
        StringToIntegerConverter converter = new StringToIntegerConverter();
        conversionService.addConverter(converter);

        assertTrue(conversionService.canConvert(String.class, Integer.class));

        conversionService.removeConvertible(String.class, Integer.class);
        assertFalse(conversionService.canConvert(String.class, Integer.class));
    }

    @Test
    void testRemoveConvertible_NonExistent() {
        assertFalse(conversionService.canConvert(String.class, Double.class));

        conversionService.removeConvertible(String.class, Double.class);
        assertFalse(conversionService.canConvert(String.class, Double.class));
    }

    @Test
    void testAddConverterFactory() {
        conversionService.addConverterFactory(new StringToNumberConverterFactory());

        assertTrue(conversionService.canConvert(String.class, Integer.class));
        assertTrue(conversionService.canConvert(String.class, Double.class));

        Integer intValue = conversionService.convert("123", Integer.class);
        Double doubleValue = conversionService.convert("123.45", Double.class);

        assertEquals(123, intValue);
        assertEquals(123.45, doubleValue);
    }

    @Test
    void testComplexTypeHierarchy() {
        conversionService.addConverter(new StringToIntegerConverter());

        assertTrue(conversionService.canConvert(String.class, Integer.class));

        // 注意：只添加了 String -> Integer 转换器，不应该支持 String -> Number
        // 如果需要 String -> Number 转换，应该单独添加相应的转换器或 ConverterFactory
        assertFalse(conversionService.canConvert(String.class, Number.class));
    }

    /**
     * 测试用的String到Integer转换器
     */
    private static class StringToIntegerConverter implements Converter<String, Integer> {
        @Override
        public Integer convert(String source) {
            return Integer.parseInt(source);
        }
    }

    /**
     * 测试用的String到Number转换器工厂
     */
    private static class StringToNumberConverterFactory implements ConverterFactory<String, Number> {

        @Override
        public <T extends Number> Converter<String, T> getConverter(Class<T> targetType) {
            return new StringToNumberConverter<>(targetType);
        }
    }

    /**
     * 泛型的String到Number转换器
     */
    private static class StringToNumberConverter<T extends Number> implements Converter<String, T> {
        private final Class<T> targetType;

        public StringToNumberConverter(Class<T> targetType) {
            this.targetType = targetType;
        }

        @Override
        @SuppressWarnings("unchecked")
        public T convert(String source) {
            if (targetType == Integer.class) {
                return (T) Integer.valueOf(source);
            } else if (targetType == Double.class) {
                return (T) Double.valueOf(source);
            } else if (targetType == Long.class) {
                return (T) Long.valueOf(source);
            }
            throw new IllegalArgumentException("Unsupported target type: " + targetType);
        }
    }
}