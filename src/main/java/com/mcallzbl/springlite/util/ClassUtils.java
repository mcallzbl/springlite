package com.mcallzbl.springlite.util;

import org.jspecify.annotations.Nullable;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/4
 */
public abstract class ClassUtils {

    /**
     * 获取默认的类加载器
     * <p>
     * 按优先级顺序尝试获取类加载器：
     * 1. 线程上下文类加载器
     * 2. 当前类的类加载器
     * 3. 系统类加载器
     *
     * @return 可用的类加载器，如果都不可用则返回null
     */
    public static @Nullable ClassLoader getDefaultClassLoader() {
        ClassLoader cl = null;
        try {
            cl = Thread.currentThread().getContextClassLoader();
        } catch (Throwable ex) {
            // 无法访问线程上下文类加载器 - 回退到其他方式
        }
        if (cl == null) {
            // 没有线程上下文类加载器 -> 使用当前类的类加载器
            cl = ClassUtils.class.getClassLoader();
            if (cl == null) {
                // getClassLoader()返回null表示启动类加载器
                try {
                    cl = ClassLoader.getSystemClassLoader();
                } catch (Throwable ex) {
                    // 无法访问系统类加载器 - 也许调用者可以接受null值
                }
            }
        }
        return cl;
    }

    public static String getQualifiedName(Class<?> clazz) {
        Assert.notNull(clazz, "Class 不能为空");
        return clazz.getTypeName();
    }
}
