package com.mcallzbl.springlite.aop;

import java.lang.reflect.Method;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/8
 */
public interface MethodBeforeAdvice extends BeforeAdvice {

    /**
     * 在目标方法执行前被调用
     *
     * @param method 正在被调用的方法
     * @param args   方法的参数
     * @param target 目标对象
     * @throws Throwable 可能抛出的异常
     */
    void before(Method method, Object[] args, Object target) throws Throwable;
}