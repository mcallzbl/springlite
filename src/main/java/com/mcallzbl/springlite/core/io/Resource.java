package com.mcallzbl.springlite.core.io;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URL;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/4
 * 资源访问接口
 * 定义了资源的基本操作方法
 */
public interface Resource extends InputStreamSource {

    /**
     * 检查资源是否存在
     *
     * @return 资源是否存在
     */
    boolean exists();

    /**
     * 检查资源是否可读
     *
     * @return 资源是否可读
     */
    default boolean isReadable() {
        return exists();
    }

    /**
     * 获取资源的描述信息
     *
     * @return 资源的描述信息
     */
    String getDescription();

    /**
     * 检查资源是否已打开
     *
     * @return 如果资源已打开返回true，默认返回false
     */
    default boolean isOpen() {
        return false;
    }

    /**
     * 检查资源是否为文件
     *
     * @return 默认返回false
     */
    default boolean isFile() {
        return false;
    }

    /**
     * 获取资源的File对象
     *
     * @return 资源的File对象
     * @throws IOException 如果资源不是文件系统资源或无法获取文件
     */
    File getFile() throws IOException;

    /**
     * 返回资源的URL句柄
     *
     * @return 资源的URL对象
     * @throws IOException 如果资源无法解析为URL，即资源不可用作为描述符时抛出
     */
    URL getURL() throws IOException;

    /**
     * 返回资源的URI句柄
     *
     * @return 资源的URI对象
     * @throws IOException 如果资源无法解析为URI，即资源不可用作为描述符时抛出
     */
    URI getURI() throws IOException;

    /**
     * 创建相对于当前资源的资源
     *
     * @param relativePath 相对路径
     * @return 新的资源对象
     * @throws IOException 如果创建相对资源失败
     */
    Resource createRelative(String relativePath) throws IOException;
}
