package com.mcallzbl.springlite.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/10
 * <p>
 * ParameterNameDiscoverer 接口测试类
 */
class ParameterNameDiscovererTest {

    private ParameterNameDiscoverer discoverer;

    @BeforeEach
    void setUp() {
        discoverer = new DefaultParameterNameDiscoverer();
    }

    @Test
    @DisplayName("测试获取方法的参数名称 - 有编译信息的情况")
    void testGetMethodParameterNames_WithNames() throws NoSuchMethodException {
        // 获取测试方法
        Method method = TestService.class.getMethod("testMethod", String.class, int.class, boolean.class);

        // 获取参数名称
        String[] parameterNames = discoverer.getParameterNames(method);

        // 验证结果
        assertNotNull(parameterNames);
        assertEquals(3, parameterNames.length);

        // 注意：实际参数名称取决于编译时是否保留了参数信息
        System.out.println("方法参数名称: " + Arrays.toString(parameterNames));
    }

    @Test
    @DisplayName("测试获取方法的参数名称 - 无参数的方法")
    void testGetMethodParameterNames_NoParameters() throws NoSuchMethodException {
        // 获取无参数方法
        Method method = TestService.class.getMethod("noParameterMethod");

        // 获取参数名称
        String[] parameterNames = discoverer.getParameterNames(method);

        // 验证结果
        assertNotNull(parameterNames);
        assertEquals(0, parameterNames.length);
    }

    @Test
    @DisplayName("测试获取构造函数的参数名称")
    void testGetConstructorParameterNames() throws NoSuchMethodException {
        // 获取测试构造函数
        Constructor<?> constructor = TestService.class.getConstructor(String.class, int.class);

        // 获取参数名称
        String[] parameterNames = discoverer.getParameterNames(constructor);

        // 验证结果
        assertNotNull(parameterNames);
        assertEquals(2, parameterNames.length);

        System.out.println("构造函数参数名称: " + Arrays.toString(parameterNames));
    }

    @Test
    @DisplayName("测试获取无参构造函数的参数名称")
    void testGetConstructorParameterNames_NoParameters() throws NoSuchMethodException {
        // 获取无参构造函数
        Constructor<?> constructor = TestService.class.getConstructor();

        // 获取参数名称
        String[] parameterNames = discoverer.getParameterNames(constructor);

        // 验证结果
        assertNotNull(parameterNames);
        assertEquals(0, parameterNames.length);
    }

    @Test
    @DisplayName("测试null值处理")
    void testNullHandling() {
        // 测试传入null方法
        String[] methodNames = discoverer.getParameterNames((Method) null);
        assertNotNull(methodNames);
        assertEquals(0, methodNames.length);

        // 测试传入null构造函数
        String[] constructorNames = discoverer.getParameterNames((Constructor<?>) null);
        assertNotNull(constructorNames);
        assertEquals(0, constructorNames.length);
    }

    @Test
    @DisplayName("测试参数名称生成逻辑")
    void testParameterNameGeneration() throws NoSuchMethodException {
        // 获取方法
        Method method = TestService.class.getMethod("testMethod", String.class, int.class, boolean.class);
        String[] parameterNames = discoverer.getParameterNames(method);

        // 验证参数名称不为空
        for (String name : parameterNames) {
            assertNotNull(name);
            assertFalse(name.trim().isEmpty());
        }
    }

    /**
     * 测试用的服务类
     */
    public static class TestService {
        private String name;
        private int age;

        public TestService() {
        }

        public TestService(String name, int age) {
            this.name = name;
            this.age = age;
        }

        public String testMethod(String name, int age, boolean active) {
            return name + " is " + age + " years old, active: " + active;
        }

        public void noParameterMethod() {
            // 无参数方法
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getAge() {
            return age;
        }

        public void setAge(int age) {
            this.age = age;
        }
    }
}