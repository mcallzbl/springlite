package com.mcallzbl.myspring.core.convert.support;

import com.mcallzbl.myspring.core.convert.ConversionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DefaultConversionService的测试类
 */
class DefaultConversionServiceTest {

    private DefaultConversionService conversionService;

    @BeforeEach
    void setUp() {
        conversionService = new DefaultConversionService();
    }

    @Test
    void testConstructor() {
        // 构造函数应该自动添加默认转换器
        assertNotNull(conversionService);
        assertTrue(conversionService.canConvert(String.class, Boolean.class));
    }

    @Test
    void testStringToBooleanConversion() {
        // 测试true值转换
        assertEquals(Boolean.TRUE, conversionService.convert("true", Boolean.class));
        assertEquals(Boolean.TRUE, conversionService.convert("TRUE", Boolean.class));
        assertEquals(Boolean.TRUE, conversionService.convert("yes", Boolean.class));
        assertEquals(Boolean.TRUE, conversionService.convert("YES", Boolean.class));
        assertEquals(Boolean.TRUE, conversionService.convert("y", Boolean.class));
        assertEquals(Boolean.TRUE, conversionService.convert("Y", Boolean.class));
        assertEquals(Boolean.TRUE, conversionService.convert("1", Boolean.class));
        assertEquals(Boolean.TRUE, conversionService.convert("on", Boolean.class));
        assertEquals(Boolean.TRUE, conversionService.convert("ON", Boolean.class));

        // 测试false值转换
        assertEquals(Boolean.FALSE, conversionService.convert("false", Boolean.class));
        assertEquals(Boolean.FALSE, conversionService.convert("FALSE", Boolean.class));
        assertEquals(Boolean.FALSE, conversionService.convert("no", Boolean.class));
        assertEquals(Boolean.FALSE, conversionService.convert("NO", Boolean.class));
        assertEquals(Boolean.FALSE, conversionService.convert("n", Boolean.class));
        assertEquals(Boolean.FALSE, conversionService.convert("N", Boolean.class));
        assertEquals(Boolean.FALSE, conversionService.convert("0", Boolean.class));
        assertEquals(Boolean.FALSE, conversionService.convert("off", Boolean.class));
        assertEquals(Boolean.FALSE, conversionService.convert("OFF", Boolean.class));

        // 测试未知值默认为false
        assertEquals(Boolean.FALSE, conversionService.convert("unknown", Boolean.class));
    }

    @Test
    void testStringToBooleanNullHandling() {
        // 测试null值
        assertNull(conversionService.convert(null, Boolean.class));

        // 测试空字符串
        assertNull(conversionService.convert("", Boolean.class));

        // 测试只有空格的字符串
        assertNull(conversionService.convert("   ", Boolean.class));
    }

    @Test
    void testStringToBooleanTrimAndCaseInsensitive() {
        // 测试前后空格处理
        assertEquals(Boolean.TRUE, conversionService.convert("  true  ", Boolean.class));
        assertEquals(Boolean.FALSE, conversionService.convert("  false  ", Boolean.class));

        // 测试大小写不敏感
        assertEquals(Boolean.TRUE, conversionService.convert("True", Boolean.class));
        assertEquals(Boolean.TRUE, conversionService.convert("TRUE", Boolean.class));
        assertEquals(Boolean.TRUE, conversionService.convert("TrUe", Boolean.class));
        assertEquals(Boolean.FALSE, conversionService.convert("False", Boolean.class));
        assertEquals(Boolean.FALSE, conversionService.convert("FALSE", Boolean.class));
        assertEquals(Boolean.FALSE, conversionService.convert("FaLsE", Boolean.class));
    }

    @Test
    void testCanConvert() {
        // 测试类型转换判断
        assertTrue(conversionService.canConvert(String.class, Boolean.class));
        assertTrue(conversionService.canConvert(null, Boolean.class));

        // 测试不能转换的情况
        assertFalse(conversionService.canConvert(Integer.class, Boolean.class));
        assertFalse(conversionService.canConvert(Boolean.class, String.class));
        assertFalse(conversionService.canConvert(Double.class, Boolean.class));
    }

    @Test
    void testGetSharedInstance() {
        // 测试单例模式
        ConversionService instance1 = DefaultConversionService.getSharedInstance();
        ConversionService instance2 = DefaultConversionService.getSharedInstance();

        assertSame(instance1, instance2);
        assertTrue(instance1.canConvert(String.class, Boolean.class));
        assertTrue(instance2.canConvert(String.class, Boolean.class));

        // 验证共享实例也包含默认转换器
        assertEquals(Boolean.TRUE, instance1.convert("true", Boolean.class));
        assertNotEquals(Boolean.TRUE, instance2.convert("false", Boolean.class));
    }

    @Test
    void testGetSharedInstanceThreadSafety() throws InterruptedException {
        // 简单的线程安全测试
        ConversionService[] instances = new ConversionService[10];
        Thread[] threads = new Thread[10];

        for (int i = 0; i < 10; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                instances[index] = DefaultConversionService.getSharedInstance();
            });
        }

        for (Thread thread : threads) {
            thread.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        // 验证所有线程获得的是同一个实例
        for (int i = 1; i < instances.length; i++) {
            assertSame(instances[0], instances[i]);
        }
    }

    @Test
    void testAddDefaultConverters() {
        // 创建一个新的转换服务，不使用构造函数中的默认转换器
        GenericConversionService emptyService = new GenericConversionService();

        // 应该不能转换 String 到 Boolean
        assertFalse(emptyService.canConvert(String.class, Boolean.class));

        // 添加默认转换器后应该可以转换
        DefaultConversionService.addDefaultConverters(emptyService);
        assertTrue(emptyService.canConvert(String.class, Boolean.class));
        assertEquals(Boolean.TRUE, emptyService.convert("yes", Boolean.class));
    }
}