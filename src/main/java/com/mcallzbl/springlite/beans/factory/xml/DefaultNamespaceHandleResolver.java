package com.mcallzbl.springlite.beans.factory.xml;

import com.mcallzbl.springlite.util.ClassUtils;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/7
 * 默认的命名空间处理器解析器实现
 * 从配置文件中加载命名空间URI到处理器类的映射
 */
public class DefaultNamespaceHandleResolver implements NamespaceHandlerResolver {

    /**
     * 默认的处理器映射文件路径
     */
    public static final String DEFAULT_HANDLER_MAPPINGS_LOCATION = "META-INF/spring.handlers";

    /**
     * 命名空间URI到处理器类名的映射
     */
    private final Map<String, String> handlerMappings = new HashMap<>();

    /**
     * 已解析的处理器缓存
     */
    private final Map<String, NamespaceHandler> handlerCache = new HashMap<>();

    /**
     * 使用默认的处理器映射文件路径创建解析器
     */
    public DefaultNamespaceHandleResolver() {
        this(DEFAULT_HANDLER_MAPPINGS_LOCATION);
    }

    /**
     * 使用指定的处理器映射文件路径创建解析器
     *
     * @param handlerMappingsLocation 处理器映射文件路径
     */
    public DefaultNamespaceHandleResolver(String handlerMappingsLocation) {
        loadHandlerMappings(handlerMappingsLocation);
    }

    /**
     * 从配置文件加载处理器映射
     *
     * @param handlerMappingsLocation 处理器映射文件路径
     */
    private void loadHandlerMappings(String handlerMappingsLocation) {
        Properties mappings = new Properties();
        try (InputStream in = ClassUtils.getDefaultClassLoader().getResourceAsStream(handlerMappingsLocation)) {
            if (in != null) {
                mappings.load(in);
                for (Map.Entry<Object, Object> entry : mappings.entrySet()) {
                    String namespaceUri = entry.getKey().toString();
                    String handlerClassName = entry.toString();
                    handlerMappings.put(namespaceUri, handlerClassName);
                }
            }
        } catch (IOException ex) {
            throw new IllegalStateException("无法加载命名空间处理器映射: " + handlerMappingsLocation, ex);
        }
    }

    @Override
    public NamespaceHandler resolve(String namespaceUri) {
        NamespaceHandler handler = handlerCache.get(namespaceUri);
        if (handler != null) {
            return handler;
        }

        String handlerClassName = handlerMappings.get(namespaceUri);
        if (handlerClassName == null) {
            return null;
        }

        try {
            Class<?> handlerClass = Class.forName(handlerClassName);
            if (!NamespaceHandler.class.isAssignableFrom(handlerClass)) {
                throw new IllegalStateException("类 [" + handlerClassName + "] 不是 NamespaceHandler 的实现");
            }

            handler = (NamespaceHandler) handlerClass.getDeclaredConstructor().newInstance();
            handler.init();
            handlerCache.put(namespaceUri, handler);
            return handler;
        } catch (ClassNotFoundException ex) {
            throw new IllegalStateException("找不到命名空间处理器类: " + handlerClassName, ex);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("无法实例化命名空间处理器类: " + handlerClassName, ex);
        }
    }

}
