package com.mcallzbl.myspring.util;

import java.net.JarURLConnection;
import java.net.URL;
import java.net.URLConnection;

/**
 * 资源工具类
 * 提供资源URL处理和判断的实用方法
 *
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/7
 */
public class ResourceUtils {
    /**
     * 类路径URL前缀: "classpath:"
     */
    public static final String CLASSPATH_URL_PREFIX = "classpath:";

    /**
     * 文件协议标识符: "file"
     */
    public static final String URL_PROTOCOL_FILE = "file";

    /**
     * VFS文件协议标识符: "vfsfile" (虚拟文件系统)
     */
    public static final String URL_PROTOCOL_VFSFILE = "vfsfile";

    /**
     * VFS协议标识符: "vfs" (虚拟文件系统)
     */
    public static final String URL_PROTOCOL_VFS = "vfs";

    /**
     * 判断给定的URL是否为文件系统URL
     * 支持标准文件协议和虚拟文件系统协议
     *
     * @param url 要检查的URL对象
     * @return 如果是文件系统URL返回true，否则返回false
     */
    public static boolean isFileURL(URL url) {
        String protocol = url.getProtocol();
        return (URL_PROTOCOL_FILE.equals(protocol) || URL_PROTOCOL_VFSFILE.equals(protocol) ||
                URL_PROTOCOL_VFS.equals(protocol));
    }

    /**
     * 根据需要设置URL连接的缓存策略
     * 对于非JAR连接，禁用缓存以避免潜在的文件锁定问题
     *
     * @param con URL连接对象
     */
    public static void useCachesIfNecessary(URLConnection con) {
        if (!(con instanceof JarURLConnection)) {
            con.setUseCaches(false);
        }
    }
}
