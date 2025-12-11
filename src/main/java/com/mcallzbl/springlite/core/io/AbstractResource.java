package com.mcallzbl.springlite.core.io;

import com.mcallzbl.springlite.util.ResourceUtils;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.function.Supplier;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/7
 */
public abstract class AbstractResource implements Resource {

    @Override
    public boolean exists() {
        // 尝试文件存在性检查：能在文件系统中找到文件吗？
        if (isFile()) {
            try {
                return getFile().exists();
            } catch (IOException ex) {
                debug(() -> "无法获取文件进行存在性检查：" + getDescription(), ex);
            }
        }
        // 回退到流存在性检查：能打开流吗？
        try {
            getInputStream().close();
            return true;
        } catch (Throwable ex) {
            debug(() -> "无法获取输入流进行存在性检查：" + getDescription(), ex);
            return false;
        }
    }

    /**
     * 此实现抛出FileNotFoundException，
     * 假设资源无法解析为绝对文件路径
     */
    @Override
    public File getFile() throws IOException {
        throw new FileNotFoundException(getDescription() + " 无法解析为绝对文件路径");
    }

    /**
     * 此实现始终返回 {@code false}。
     */
    @Override
    public boolean isFile() {
        return false;
    }

    @Override
    public Resource createRelative(String relativePath) throws IOException {
        throw new FileNotFoundException("Cannot create a relative resource for " + getDescription());
    }

    /**
     * 此实现抛出 FileNotFoundException，假设该资源无法解析为 URL。
     */
    @Override
    public URL getURL() throws IOException {
        throw new FileNotFoundException(getDescription() + " 无法解析为URL");
    }

    /**
     * 此实现通过获取URL并转换为URI来返回资源的URI句柄
     * 如果URI语法无效，将抛出IOException包装原始异常
     */
    @Override
    public URI getURI() throws IOException {
        URL url = getURL();
        try {
            return ResourceUtils.toURI(url);
        } catch (URISyntaxException ex) {
            throw new IOException("无效的URI [" + url + "]", ex);
        }
    }

    /**
     * 延迟获取日志记录器，用于在异常情况下进行调试日志记录
     *
     * @param message 日志消息提供者
     * @param ex      异常对象
     */
    private void debug(Supplier<String> message, Throwable ex) {
        Logger logger = LoggerFactory.getLogger(getClass());
        logger.atDebug()
                .setCause(ex)
                .log(message);
    }

    /**
     * 此实现比较描述字符串
     *
     * @see #getDescription()
     */
    @Override
    public boolean equals(@Nullable Object other) {
        return (this == other || (other instanceof Resource that &&
                getDescription().equals(that.getDescription())));
    }

    /**
     * 此实现返回描述的哈希码
     *
     * @see #getDescription()
     */
    @Override
    public int hashCode() {
        return getDescription().hashCode();
    }

    /**
     * 此实现返回此资源的描述
     *
     * @see #getDescription()
     */
    @Override
    public String toString() {
        return getDescription();
    }

}
