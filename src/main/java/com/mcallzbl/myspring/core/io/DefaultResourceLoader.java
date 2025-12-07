package com.mcallzbl.myspring.core.io;

import com.mcallzbl.myspring.util.ClassUtils;
import com.mcallzbl.myspring.util.ResourceUtils;
import org.jspecify.annotations.Nullable;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/4
 */
public class DefaultResourceLoader implements ResourceLoader {
    private final ClassLoader classLoader;

    private final Set<ProtocolResolver> protocolResolvers = new LinkedHashSet<>(4);

    public DefaultResourceLoader() {
        this.classLoader = ClassUtils.getDefaultClassLoader();
    }

    public DefaultResourceLoader(ClassLoader classLoader) {
        this.classLoader = classLoader;
    }

    public Collection<ProtocolResolver> getProtocolResolvers() {
        return this.protocolResolvers;
    }

    public void addProtocolResolver(ProtocolResolver resolver) {
        if (resolver == null) {
            throw new IllegalArgumentException("resolver不能为null");
        }
        this.protocolResolvers.add(resolver);
    }

    @Override
    public Resource getResource(String location) {
        if (location == null || location.isEmpty()) {
            throw new IllegalArgumentException("资源路径不能为空");
        }
        for (ProtocolResolver protocolResolver : getProtocolResolvers()) {
            Resource resource = protocolResolver.resolve(location, this);
            if (resource != null) {
                return resource;
            }
        }

        if (location.startsWith(CLASSPATH_URL_PREFIX)) {
            // 加载classpath资源
            return new ClassPathResource(location.substring(CLASSPATH_URL_PREFIX.length()), getClassLoader());
        }
        // TODO  目前只支持UrlResource和类路径
        try {
            // Try to parse the location as a URL...
            URL url = ResourceUtils.toURL(location);
            return (ResourceUtils.isFileURL(url) ? new FileUrlResource(url) : new UrlResource(url));
        } catch (MalformedURLException ex) {
            // No URL -> resolve as resource path.
//            return getResourceByPath(location);
            return null;
        }

    }

    @Override
    public @Nullable ClassLoader getClassLoader() {
        return (this.classLoader != null ? this.classLoader : ClassUtils.getDefaultClassLoader());
    }


}
