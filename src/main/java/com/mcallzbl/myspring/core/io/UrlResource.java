package com.mcallzbl.myspring.core.io;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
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
public class UrlResource implements Resource {
    private final URL url;

    public UrlResource(URL url) {
        if (url == null) {
            throw new IllegalArgumentException("url不能为空");
        }
        this.url = url;
    }

    public UrlResource(String url) throws IOException {
        if (url == null) {
            throw new IllegalArgumentException("url不能为空");
        }
        // TODO
        this.url = new URL(url);
    }

    @Override
    public boolean exists() {
        try {
            URLConnection conn = url.openConnection();
            if (conn instanceof HttpURLConnection httpConn) {
                httpConn.setRequestMethod("HEAD");
                int code = httpConn.getResponseCode();
                return (code >= 200 && code < 300);
            }
            try (InputStream _ = conn.getInputStream()) {
                return true;
            }
        } catch (IOException ex) {
            return false;
        }
    }

    @Override
    public boolean isReadable() {
        // TODO
        return true;
    }

    @Override
    public InputStream getInputStream() throws IOException {
        URLConnection conn = url.openConnection();
        try {
            return conn.getInputStream();
        } catch (IOException ex) {
            if (conn instanceof HttpURLConnection httpConn) {
                httpConn.disconnect();
            }
            throw ex;
        }
    }

    @Override
    public String getDescription() {
        return "URL资源 [" + url + "]";
    }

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
}
