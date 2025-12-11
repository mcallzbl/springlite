package com.mcallzbl.springlite.core.io;

import com.mcallzbl.springlite.util.ResourceUtils;

import java.io.File;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.JarURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * 抽象文件解析资源类
 * 扩展AbstractResource，提供将资源解析为文件的能力
 * 支持文件系统URL、HTTP连接和JAR文件的存在性检查
 *
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/7
 */
public abstract class AbstractFileResolvingResource extends AbstractResource {
    /**
     * 检查资源是否存在
     * 根据不同类型的URL采用不同的检查策略：
     * - 文件系统URL：直接检查文件是否存在
     * - HTTP URL：使用HEAD请求检查资源
     * - JAR URL：检查JAR条目是否存在
     *
     * @return 如果资源存在返回true，否则返回false
     */
    @Override
    public boolean exists() {
        try {
            URL url = getURL();
            if (ResourceUtils.isFileURL(url)) {
                // 继续文件系统解析
                return getFile().exists();
            } else {
                // 尝试URL连接content-length头检查
                URLConnection con = url.openConnection();
                customizeConnection(con);

                HttpURLConnection httpCon = (con instanceof HttpURLConnection huc ? huc : null);
                if (httpCon != null) {
                    httpCon.setRequestMethod("HEAD");
                    int code = httpCon.getResponseCode();
                    if (code == HttpURLConnection.HTTP_OK) {
                        return true;
                    } else if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                        return false;
                    } else if (code == HttpURLConnection.HTTP_BAD_METHOD) {
                        // HEAD方法不支持，尝试GET方法
                        con = url.openConnection();
                        customizeConnection(con);
                        if (con instanceof HttpURLConnection newHttpCon) {
                            code = newHttpCon.getResponseCode();
                            if (code == HttpURLConnection.HTTP_OK) {
                                return true;
                            } else if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                                return false;
                            }
                            httpCon = newHttpCon;
                        }
                    }
                }

                if (con instanceof JarURLConnection jarCon) {
                    // 对于JarURLConnection，不检查content-length而是检查条目的存在性
                    // （如果没有条目名则检查JAR根目录）
                    // 调用getJarFile()强制检查JAR文件的存在性
                    // 否则抛出NoSuchFileException（下面转为false）
                    JarFile jarFile = jarCon.getJarFile();
                    try {
                        return (jarCon.getEntryName() == null || jarCon.getJarEntry() != null);
                    } finally {
                        if (!jarCon.getUseCaches()) {
                            jarFile.close();
                        }
                    }
                } else if (con.getContentLengthLong() > 0) {
                    return true;
                }

                if (httpCon != null) {
                    // 没有HTTP OK状态，也没有content-length头：放弃
                    httpCon.disconnect();
                    return false;
                } else {
                    // 回退到流存在性检查：能否打开流？
                    getInputStream().close();
                    return true;
                }
            }
        } catch (IOException ex) {
            return false;
        }
    }

    @Override
    public boolean isReadable() {
        try {
            return checkReadable(getURL());
        } catch (IOException ex) {
            return false;
        }
    }

    boolean checkReadable(URL url) {
        try {
            if (ResourceUtils.isFileURL(url)) {
                // Proceed with file system resolution
                File file = getFile();
                return (file.canRead() && !file.isDirectory());
            } else {
                // Try InputStream resolution for jar resources
                URLConnection con = url.openConnection();
                customizeConnection(con);
                if (con instanceof HttpURLConnection httpCon) {
                    httpCon.setRequestMethod("HEAD");
                    int code = httpCon.getResponseCode();
                    if (code == HttpURLConnection.HTTP_BAD_METHOD) {
                        con = url.openConnection();
                        customizeConnection(con);
                        if (!(con instanceof HttpURLConnection newHttpCon)) {
                            return false;
                        }
                        code = newHttpCon.getResponseCode();
                        httpCon = newHttpCon;
                    }
                    if (code != HttpURLConnection.HTTP_OK) {
                        httpCon.disconnect();
                        return false;
                    }
                } else if (con instanceof JarURLConnection jarCon) {
                    JarEntry jarEntry = jarCon.getJarEntry();
                    if (jarEntry == null) {
                        return false;
                    } else {
                        return !jarEntry.isDirectory();
                    }
                }
                long contentLength = con.getContentLengthLong();
                if (contentLength > 0) {
                    return true;
                } else if (contentLength == 0) {
                    // Empty file or directory -> not considered readable...
                    return false;
                } else {
                    // Fall back to stream existence: can we open the stream?
                    getInputStream().close();
                    return true;
                }
            }
        } catch (IOException ex) {
            return false;
        }
    }

    @Override
    public boolean isFile() {
        try {
            URL url = getURL();
            return ResourceUtils.URL_PROTOCOL_FILE.equals(url.getProtocol());
        } catch (IOException ex) {
            return false;
        }
    }

    /**
     * 自定义URL连接设置
     * 根据连接类型进行相应的配置
     *
     * @param con URL连接对象
     * @throws IOException 如果连接配置过程中发生IO异常
     */
    protected void customizeConnection(URLConnection con) throws IOException {
        useCachesIfNecessary(con);
        if (con instanceof HttpURLConnection httpCon) {
            customizeConnection(httpCon);
        }
    }

    /**
     * 自定义HTTP连接设置
     * 可以在子类中重写以配置请求头和超时时间
     *
     * @param con 要自定义的HttpURLConnection
     * @throws IOException 如果从HttpURLConnection方法抛出异常
     */
    protected void customizeConnection(HttpURLConnection con) throws IOException {
    }

    /**
     * 根据需要设置连接缓存
     * 委托给ResourceUtils进行处理
     *
     * @param con URL连接对象
     */
    void useCachesIfNecessary(URLConnection con) {
        ResourceUtils.useCachesIfNecessary(con);
    }

}
