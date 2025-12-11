package com.mcallzbl.springlite.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * ClassUtils类的单元测试
 *
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/7
 */
@DisplayName("ClassUtils工具类测试")
class ClassUtilsTest {

    @Test
    @DisplayName("测试获取默认类加载器")
    void testGetDefaultClassLoader() {
        // 当调用getDefaultClassLoader时，应该返回一个非null的类加载器
        ClassLoader classLoader = ClassUtils.getDefaultClassLoader();
        assertNotNull(classLoader, "默认类加载器不应该为null");

        // 返回的应该是系统类加载器或其父加载器
        assertNotNull(classLoader.toString(), "类加载器应该有名称");
    }

    @Test
    @DisplayName("测试多次获取类加载器的一致性")
    void testGetDefaultClassLoaderConsistency() {
        // 多次调用应该返回相同的类加载器
        ClassLoader classLoader1 = ClassUtils.getDefaultClassLoader();
        ClassLoader classLoader2 = ClassUtils.getDefaultClassLoader();

        assertEquals(classLoader1, classLoader2, "多次获取应该返回相同的类加载器");
    }

    @Test
    @DisplayName("测试类加载器是否可以加载当前类")
    void testClassLoaderCanLoadCurrentClass() throws ClassNotFoundException {
        ClassLoader classLoader = ClassUtils.getDefaultClassLoader();

        // 使用返回的类加载器尝试加载当前测试类
        assertNotNull(classLoader);
        Class<?> loadedClass = classLoader.loadClass("com.mcallzbl.springlite.util.ClassUtilsTest");

        assertNotNull(loadedClass, "应该能够加载当前测试类");
        assertEquals(ClassUtilsTest.class, loadedClass, "加载的类应该是当前测试类");
    }
}