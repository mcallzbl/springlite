package com.mcallzbl.myspring.core.io;

import com.mcallzbl.myspring.util.ClassUtils;
import org.jspecify.annotations.Nullable;

import java.net.MalformedURLException;
import java.net.URL;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/4
 */
public class DefaultResourceLoader implements ResourceLoader {
    private final ClassLoader classLoader;

    public DefaultResourceLoader() {
        this.classLoader = ClassUtils.getDefaultClassLoader();
    }

    public DefaultResourceLoader(ClassLoader classLoader) {
        this.classLoader = classLoader;
    }

    @Override
    public Resource getResource(String location) {
        if (location == null || location.isEmpty()) {
            throw new IllegalArgumentException("资源路径不能为空");
        }

        if (location.startsWith(CLASSPATH_URL_PREFIX)) {
            // 加载classpath资源
            return new ClassPathResource(location.substring(CLASSPATH_URL_PREFIX.length()), getClassLoader());
        }
        // TODO 结构和替换URL 目前只支持UrlResource
        try {
            URL url = new URL(location);
            return new UrlResource(url);
        } catch (MalformedURLException ex) {
            return new FileSystemResource(location);
        }

    }

    @Override
    public @Nullable ClassLoader getClassLoader() {
        return (this.classLoader != null ? this.classLoader : ClassUtils.getDefaultClassLoader());
    }


}
