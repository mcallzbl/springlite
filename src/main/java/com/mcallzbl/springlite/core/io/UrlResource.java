package com.mcallzbl.springlite.core.io;

import com.mcallzbl.springlite.util.ResourceUtils;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.util.Objects;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/4
 * URL资源实现类
 * 支持访问各种URL协议的资源，如http, https, ftp, file等
 */
public class UrlResource extends AbstractFileResolvingResource {
    private final URL url;

    public UrlResource(URL url) {
        if (url == null) {
            throw new IllegalArgumentException("url不能为空");
        }
        this.url = url;
    }

    /**
     * 通过打开URL连接获取输入流
     * 如果发生IO异常，会自动关闭HTTP连接（如果适用）
     *
     * @return URL资源的输入流
     * @throws IOException 如果打开流时发生错误
     */
    @Override
    public InputStream getInputStream() throws IOException {
        URLConnection con = this.url.openConnection();
        customizeConnection(con);
        try {
            return con.getInputStream();
        } catch (IOException ex) {
            // 关闭HTTP连接（如果适用）
            if (con instanceof HttpURLConnection httpCon) {
                httpCon.disconnect();
            }
            throw ex;
        }
    }

    @Override
    public String getDescription() {
        return "URL资源 [" + url + "]";
    }

    @Override
    public URL getURL() {
        return url;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) return false;
        UrlResource that = (UrlResource) obj;
        return Objects.equals(this.url, that.url);
    }

    @Override
    public int hashCode() {
        return Objects.hash(url);
    }

    protected URL createRelativeURL(String relativePath) throws MalformedURLException {
        if (relativePath.startsWith("/")) {
            relativePath = relativePath.substring(1);
        }
        return ResourceUtils.toRelativeURL(this.url, relativePath);
    }

    @Override
    public Resource createRelative(String relativePath) throws MalformedURLException {
        return new UrlResource(createRelativeURL(relativePath));
    }
}
