package com.mcallzbl.springlite.core.convert.support;

import com.mcallzbl.springlite.core.convert.ConversionService;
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

        // 验证String到Number转换器也被自动添加
        assertTrue(conversionService.canConvert(String.class, Integer.class));
        assertTrue(conversionService.canConvert(String.class, Double.class));
        assertTrue(conversionService.canConvert(String.class, Long.class));
        assertTrue(conversionService.canConvert(String.class, Float.class));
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
    void testStringToNumberConversion() {
        // 测试Integer转换
        assertEquals(123, conversionService.convert("123", Integer.class));
        assertEquals(-456, conversionService.convert("-456", Integer.class));

        // 测试Long转换
        assertEquals(123456789L, conversionService.convert("123456789", Long.class));
        assertEquals(-987654321L, conversionService.convert("-987654321", Long.class));

        // 测试Double转换
        assertEquals(123.45, conversionService.convert("123.45", Double.class), 0.001);
        assertEquals(-67.89, conversionService.convert("-67.89", Double.class), 0.001);

        // 测试Float转换
        assertEquals(12.34f, conversionService.convert("12.34", Float.class), 0.001f);
        assertEquals(-56.78f, conversionService.convert("-56.78", Float.class), 0.001f);

        // 测试Byte转换
        assertEquals((byte) 127, conversionService.convert("127", Byte.class));
        assertEquals((byte) -128, conversionService.convert("-128", Byte.class));

        // 测试Short转换
        assertEquals((short) 32767, conversionService.convert("32767", Short.class));
        assertEquals((short) -32768, conversionService.convert("-32768", Short.class));
    }

    @Test
    void testStringToNumberSpecialValues() {
        // 测试十六进制数字
        assertEquals(255, conversionService.convert("0xFF", Integer.class));
        assertEquals(255, conversionService.convert("0Xff", Integer.class));
        assertEquals(255, conversionService.convert("#ff", Integer.class));

        // 测试空值处理
        assertNull(conversionService.convert("", Integer.class));  // 空字符串返回null
        assertThrows(NumberFormatException.class, () -> {
            conversionService.convert("   ", Integer.class);  // 空格字符串抛出异常
        });
    }

    @Test
    void testStringToNumberNumberFormatException() {
        // 测试无效数字格式
        assertThrows(NumberFormatException.class, () -> {
            conversionService.convert("abc", Integer.class);
        });

        assertThrows(NumberFormatException.class, () -> {
            conversionService.convert("12.34", Integer.class);
        });

        assertThrows(NumberFormatException.class, () -> {
            conversionService.convert("invalid", Double.class);
        });
    }

    @Test
    void testAddDefaultConverters() {
        // 创建一个新的转换服务，不使用构造函数中的默认转换器
        GenericConversionService emptyService = new GenericConversionService();

        // 应该不能转换 String 到 Boolean
        assertFalse(emptyService.canConvert(String.class, Boolean.class));

        // 应该不能转换 String 到 Number
        assertFalse(emptyService.canConvert(String.class, Integer.class));
        assertFalse(emptyService.canConvert(String.class, Double.class));

        // 添加默认转换器后应该可以转换
        DefaultConversionService.addDefaultConverters(emptyService);
        assertTrue(emptyService.canConvert(String.class, Boolean.class));
        assertEquals(Boolean.TRUE, emptyService.convert("yes", Boolean.class));

        // 验证String到Number转换器也被添加
        assertTrue(emptyService.canConvert(String.class, Integer.class));
        assertTrue(emptyService.canConvert(String.class, Double.class));
        assertTrue(emptyService.canConvert(String.class, Long.class));
        assertTrue(emptyService.canConvert(String.class, Float.class));

        assertEquals(123, emptyService.convert("123", Integer.class));
        assertEquals(456.78, emptyService.convert("456.78", Double.class), 0.001);
    }
}