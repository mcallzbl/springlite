package com.mcallzbl.springlite.core.io;

import org.jspecify.annotations.Nullable;

/**
 * 协议解析器接口
 * 用于扩展Spring的资源加载机制，支持自定义协议的资源解析
 *
 * <p>这是一个函数式接口，可以使用lambda表达式实现
 * 允许开发者注册自定义的协议解析器来处理特定协议的资源位置
 *
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/7
 */
@FunctionalInterface
public interface ProtocolResolver {

    /**
     * 根据给定的资源加载器解析资源位置
     * 如果此实现的协议与给定位置匹配，则返回相应的资源对象
     *
     * <p>当资源位置无法被标准资源加载器处理时，
     * 会遍历已注册的协议解析器来尝试解析
     *
     * @param location       用户指定的资源位置（如"classpath:"、"file:"等）
     * @param resourceLoader 关联的资源加载器
     * @return 如果给定位置匹配此解析器的协议，则返回对应的Resource对象，
     * 否则返回{@code null}
     */
    @Nullable Resource resolve(String location, ResourceLoader resourceLoader);
}