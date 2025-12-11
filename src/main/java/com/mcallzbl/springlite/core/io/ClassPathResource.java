package com.mcallzbl.springlite.core.io;

import com.mcallzbl.springlite.util.ClassUtils;
import com.mcallzbl.springlite.util.StringUtils;
import org.jspecify.annotations.Nullable;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/4
 */
public class ClassPathResource extends AbstractFileResolvingResource {

    private final String path;

    private final String absolutePath;

    private final @Nullable ClassLoader classLoader;

    private final @Nullable Class<?> clazz;

    public ClassPathResource(String path) {
        this(path, null);
    }

    public ClassPathResource(String path, @Nullable ClassLoader classLoader) {
        if (path == null) {
            throw new IllegalArgumentException("path 不能为空");
        }
        String pathToUse = StringUtils.cleanPath(path);
        if (pathToUse.startsWith("/")) {
            pathToUse = pathToUse.substring(1);
        }
        this.path = pathToUse;
        this.absolutePath = pathToUse;
        this.classLoader = (classLoader != null ? classLoader : ClassUtils.getDefaultClassLoader());
        this.clazz = null;
    }

    @Override
    public boolean exists() {
        return (resolveURL() != null);
    }

    @Override
    public boolean isReadable() {
        URL url = resolveURL();
        return (url != null && checkReadable(url));
    }

    @Override
    public InputStream getInputStream() throws IOException {
        InputStream is;
        if (this.clazz != null) {
            is = this.clazz.getResourceAsStream(this.path);
        } else if (this.classLoader != null) {
            is = this.classLoader.getResourceAsStream(this.absolutePath);
        } else {
            is = ClassLoader.getSystemResourceAsStream(this.absolutePath);
        }
        if (is == null) {
            throw new FileNotFoundException(getDescription() + " 无法打开，因为它不存在");
        }
        return is;
    }

    @Override
    public String getDescription() {
        return "类路径资源 [" + path + "]";
    }

    /**
     * 解析底层类路径资源的URL
     * 按照优先级顺序尝试不同的类加载器：
     * 1. 如果指定了类，使用类的getResource()方法
     * 2. 如果指定了类加载器，使用类加载器的getResource()方法
     * 3. 否则使用系统类加载器的getResource()方法
     *
     * @return 解析后的URL，如果无法解析则返回{@code null}
     */
    protected @Nullable URL resolveURL() {
        try {
            if (this.clazz != null) {
                return this.clazz.getResource(this.path);
            } else if (this.classLoader != null) {
                return this.classLoader.getResource(this.absolutePath);
            } else {
                return ClassLoader.getSystemResource(this.absolutePath);
            }
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
