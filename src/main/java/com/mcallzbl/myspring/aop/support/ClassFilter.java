package com.mcallzbl.myspring.aop.support;

/**
 *
 * 类过滤器接口，用于确定哪些类应该被代理
 *
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/4
 */
public interface ClassFilter {

    /**
     * 默认的类过滤器，匹配所有类
     */
    ClassFilter TRUE = clazz -> true;

    /**
     * 判断给定的类是否匹配
     *
     * @param clazz 要检查的类
     * @return 如果类匹配则返回true
     */
    boolean matches(Class<?> clazz);
}
