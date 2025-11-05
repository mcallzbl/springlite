package com.mcallzbl.myspring.core.io;

import com.mcallzbl.myspring.util.ClassUtils;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/4
 */
public class ClassPathResource implements Resource {

    private final String path;

    private final ClassLoader classLoader;

    public ClassPathResource(String path) {
        this(path, null);
    }

    public ClassPathResource(String path, ClassLoader classLoader) {
        if (path == null) {
            throw new IllegalArgumentException("path 不能为空");
        }
        this.path = path.startsWith("/") ? path.substring(1) : path;
        this.classLoader = classLoader != null ? classLoader : ClassUtils.getDefaultClassLoader();
    }

    @Override
    public boolean exists() {
        return classLoader.getResource(path) != null;
    }

    @Override
    public boolean isReadable() {
        // TODO
        return true;
    }

    @Override
    public InputStream getInputStream() throws IOException {
        InputStream inputStream = classLoader.getResourceAsStream(path);
        if (inputStream == null) {
            throw new FileNotFoundException(path);
        }
        return inputStream;
    }

    @Override
    public String getDescription() {
        return "类路径资源 [" + path + "]";
    }

    public String getPath() {
        return path;
    }

    public ClassLoader getClassLoader() {
        return classLoader;
    }


}
