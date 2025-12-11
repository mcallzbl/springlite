package com.mcallzbl.springlite.core;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.stream.IntStream;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/10
 * <p>
 * 默认参数名称发现器
 */
public class DefaultParameterNameDiscoverer implements ParameterNameDiscoverer {
    /**
     * 获取方法的参数名称
     *
     * @param method 方法
     * @return 参数名称数组，如果无法获取则返回null
     */
    @Override
    public String[] getParameterNames(Method method) {
        if (method == null) {
            return new String[0];
        }
        return getParameterNames(method.getParameters());
    }

    /**
     * 获取构造函数的参数名称
     *
     * @param constructor 构造函数
     * @return 参数名称数组，如果无法获取则返回null
     */
    @Override
    public String[] getParameterNames(Constructor<?> constructor) {
        if (constructor == null) {
            return new String[0];
        }
        return getParameterNames(constructor.getParameters());
    }

    private String[] getParameterNames(Parameter[] parameters) {
        return IntStream.range(0, parameters.length)
                .mapToObj(i -> getParameterName(parameters[i], i))
                .toArray(String[]::new);
    }

    private String getParameterName(Parameter parameter, int index) {
        return parameter.isNamePresent() ? parameter.getName() : "arg" + index;
    }
}
