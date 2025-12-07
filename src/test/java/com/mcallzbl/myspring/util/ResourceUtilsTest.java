package com.mcallzbl.myspring.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ResourceUtils工具类的单元测试
 * 测试资源URL处理和转换的各种场景
 */
@DisplayName("ResourceUtils工具类测试")
class ResourceUtilsTest {

    @Test
    @DisplayName("测试isFileURL方法 - 文件协议URL")
    void testIsFileURLWithFileProtocol() throws MalformedURLException {
        URL fileUrl = new URL("file:/test/path/file.txt");
        assertTrue(ResourceUtils.isFileURL(fileUrl), "file协议URL应该返回true");
    }

    @Test
    @DisplayName("测试isFileURL方法 - HTTP协议URL")
    void testIsFileURLWithHttpProtocol() throws MalformedURLException {
        URL httpUrl = new URL("http://example.com/file.txt");
        assertFalse(ResourceUtils.isFileURL(httpUrl), "http协议URL应该返回false");
    }

    @Test
    @DisplayName("测试isFileURL方法 - HTTPS协议URL")
    void testIsFileURLWithHttpsProtocol() throws MalformedURLException {
        URL httpsUrl = new URL("https://example.com/file.txt");
        assertFalse(ResourceUtils.isFileURL(httpsUrl), "https协议URL应该返回false");
    }

    @Test
    @DisplayName("测试isFileURL方法 - JAR协议URL")
    void testIsFileURLWithJarProtocol() throws MalformedURLException {
        URL jarUrl = new URL("jar:file:/test.jar!/test.txt");
        assertFalse(ResourceUtils.isFileURL(jarUrl), "jar协议URL应该返回false");
    }

    @Test
    @DisplayName("测试useCachesIfNecessary方法 - 非JarURLConnection")
    void testUseCachesIfNecessaryWithNonJarConnection() throws IOException {
        URL url = new URL("http://example.com/test.txt");
        URLConnection connection = url.openConnection();

        // 验证初始状态
        assertTrue(connection.getUseCaches(), "新连接默认应该启用缓存");

        // 调用方法
        ResourceUtils.useCachesIfNecessary(connection);

        // 验证缓存被禁用
        assertFalse(connection.getUseCaches(), "非JAR连接应该禁用缓存");
    }

    @Test
    @DisplayName("测试toURI方法 - URL转换")
    void testToURIWithURL() throws Exception {
        URL url = new URL("http://example.com/test file.txt");
        URI uri = ResourceUtils.toURI(url);

        assertNotNull(uri, "转换后的URI不应为null");
        assertEquals("http", uri.getScheme(), "URI协议应该是http");
        assertEquals("example.com", uri.getHost(), "URI主机应该是example.com");
        assertTrue(uri.toString().contains("%20"), "空格应该被编码为%20");
    }

    @Test
    @DisplayName("测试toURI方法 - 字符串转换（包含空格）")
    void testToURIWithStringContainingSpaces() throws Exception {
        String location = "file:/test path with spaces/file.txt";
        URI uri = ResourceUtils.toURI(location);

        assertNotNull(uri, "转换后的URI不应为null");
        assertEquals("file", uri.getScheme(), "URI协议应该是file");
        assertTrue(uri.toString().contains("%20"), "空格应该被编码为%20");
        assertFalse(uri.toString().contains(" "), "URI不应包含未编码的空格");
    }

    @Test
    @DisplayName("测试toURI方法 - 字符串转换（不包含空格）")
    void testToURIWithStringWithoutSpaces() throws Exception {
        String location = "http://example.com/test/file.txt";
        URI uri = ResourceUtils.toURI(location);

        assertNotNull(uri, "转换后的URI不应为null");
        assertEquals("http://example.com/test/file.txt", uri.toString(), "URI应该与原始字符串相同");
    }

    @Test
    @DisplayName("测试toURI方法 - 无效URI字符串")
    void testToURIWithInvalidString() {
        String invalidLocation = "http://[invalid-ipv6";

        assertThrows(URISyntaxException.class, () ->
                ResourceUtils.toURI(invalidLocation), "无效URI字符串应该抛出URISyntaxException");
    }

    @Test
    @DisplayName("测试toURL方法 - 正常字符串转换")
    void testToURLWithNormalString() throws Exception {
        String location = "http://example.com/test.txt";
        URL url = ResourceUtils.toURL(location);

        assertNotNull(url, "转换后的URL不应为null");
        assertEquals("http", url.getProtocol(), "URL协议应该是http");
        assertEquals("example.com", url.getHost(), "URL主机应该是example.com");
        assertEquals("/test.txt", url.getPath(), "URL路径应该是/test.txt");
    }

    @Test
    @DisplayName("测试toURL方法 - 包含空格的字符串")
    void testToURLWithStringWithSpaces() throws Exception {
        String location = "file:/test path/file.txt";
        URL url = ResourceUtils.toURL(location);

        assertNotNull(url, "转换后的URL不应为null");
        assertEquals("file", url.getProtocol(), "URL协议应该是file");
        assertTrue(url.toString().contains("%20"), "空格应该被编码为%20");
    }

    @Test
    @DisplayName("测试toURL方法 - 包含特殊字符的字符串")
    void testToURLWithSpecialCharacters() throws Exception {
        String location = "http://example.com/test%20file.txt";
        URL url = ResourceUtils.toURL(location);

        assertNotNull(url, "转换后的URL不应为null");
        assertEquals("http://example.com/test%20file.txt", url.toString(), "包含百分号的字符串应该使用URL构造函数处理");
    }

    @Test
    @DisplayName("测试toURL方法 - 无效URL字符串")
    void testToURLWithInvalidString() {
        String invalidLocation = "not a valid url";

        assertThrows(MalformedURLException.class, () ->
                ResourceUtils.toURL(invalidLocation), "无效URL字符串应该抛出MalformedURLException");
    }

    @Test
    @DisplayName("测试常量值")
    void testConstants() {
        assertEquals("classpath:", ResourceUtils.CLASSPATH_URL_PREFIX, "CLASSPATH_URL_PREFIX应该正确");
        assertEquals("file", ResourceUtils.URL_PROTOCOL_FILE, "URL_PROTOCOL_FILE应该正确");
        assertEquals("vfsfile", ResourceUtils.URL_PROTOCOL_VFSFILE, "URL_PROTOCOL_VFSFILE应该正确");
        assertEquals("vfs", ResourceUtils.URL_PROTOCOL_VFS, "URL_PROTOCOL_VFS应该正确");
    }
}