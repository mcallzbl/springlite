package com.mcallzbl.springlite.core.io;

import com.mcallzbl.springlite.util.ResourceUtils;
import org.jspecify.annotations.Nullable;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/4
 */
public interface ResourceLoader {

    /**
     * Classpath URL前缀
     */
    String CLASSPATH_URL_PREFIX = ResourceUtils.CLASSPATH_URL_PREFIX;

    /**
     * 获取资源
     *
     * @param location 资源位置
     * @return 资源对象
     */
    Resource getResource(String location);

    /**
     * 获取类加载器
     *
     * @return 类加载器
     */
    @Nullable ClassLoader getClassLoader();
}
