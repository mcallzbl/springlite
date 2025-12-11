package com.mcallzbl.springlite.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * StringUtils工具类的单元测试
 *
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/7
 */
@DisplayName("StringUtils工具类测试")
class StringUtilsTest {

    @Test
    @DisplayName("测试hasLength方法 - 正常情况")
    void testHasLengthWithValidStrings() {
        assertTrue(StringUtils.hasLength("hello"), "非空字符串应该返回true");
        assertTrue(StringUtils.hasLength("a"), "单字符字符串应该返回true");
        assertTrue(StringUtils.hasLength(" "), "空格字符串应该返回true");
        assertTrue(StringUtils.hasLength("\t\n"), "空白字符应该返回true");
    }

    @Test
    @DisplayName("测试hasLength方法 - null和空字符串")
    void testHasLengthWithNullOrEmpty() {
        assertFalse(StringUtils.hasLength(null), "null字符串应该返回false");
        assertFalse(StringUtils.hasLength(""), "空字符串应该返回false");
    }

    @Test
    @DisplayName("测试replace方法")
    void testReplace() {
        // 正常替换
        assertEquals("hello world", StringUtils.replace("hello java", "java", "world"));
        assertEquals("aaabbb", StringUtils.replace("xxxbbb", "xxx", "aaa"));

        // 没有匹配项
        assertEquals("hello world", StringUtils.replace("hello world", "java", "test"));

        // 替换多个匹配项
        assertEquals("hahahahahaha haha", StringUtils.replace("hahaha ha", "ha", "haha"));

        // 边界情况
        assertEquals("hello", StringUtils.replace("hello", "world", null));
        assertDoesNotThrow(() -> StringUtils.replace("hello", "", "world"));
        assertDoesNotThrow(() -> StringUtils.replace("", "hello", "world"));
    }

    @Test
    @DisplayName("测试delimitedListToStringArray方法")
    void testDelimitedListToStringArray() {
        // 基本分隔
        assertArrayEquals(new String[]{"a", "b", "c"}, StringUtils.delimitedListToStringArray("a,b,c", ","));

        // 带删除字符
        assertArrayEquals(new String[]{"a", "b", "c"}, StringUtils.delimitedListToStringArray("a,b,c", ",", ","));
        assertArrayEquals(new String[]{"a", "b", "c"}, StringUtils.delimitedListToStringArray("a, b, c", ",", " "));

        // 空分隔符
        assertArrayEquals(new String[]{"a", "b", "c"}, StringUtils.delimitedListToStringArray("abc", ""));

        // 边界情况
        assertArrayEquals(new String[0], StringUtils.delimitedListToStringArray(null, ","));
        assertArrayEquals(new String[]{"hello"}, StringUtils.delimitedListToStringArray("hello", null));
    }

    @Test
    @DisplayName("测试deleteAny方法")
    void testDeleteAny() {
        assertEquals("hello", StringUtils.deleteAny("he1l2l3o", "123"));
        assertEquals("hll", StringUtils.deleteAny("hello", "eo"));
        assertEquals("hello", StringUtils.deleteAny("hello", "xyz"));

        // 边界情况
        assertEquals("hello", StringUtils.deleteAny("hello", ""));
        assertEquals("", StringUtils.deleteAny("hello", "helo"));
        assertEquals("", StringUtils.deleteAny("", "abc"));
    }

    @Test
    @DisplayName("测试toStringArray方法")
    void testToStringArray() {
        List<String> list = Arrays.asList("a", "b", "c");
        assertArrayEquals(new String[]{"a", "b", "c"}, StringUtils.toStringArray(list));

        assertArrayEquals(new String[0], StringUtils.toStringArray(null));
        assertArrayEquals(new String[0], StringUtils.toStringArray(Collections.emptyList()));
    }

    @Test
    @DisplayName("测试collectionToDelimitedString方法")
    void testCollectionToDelimitedString() {
        List<String> list = Arrays.asList("a", "b", "c");

        // 基本测试
        assertEquals("a,b,c", StringUtils.collectionToDelimitedString(list, ","));
        assertEquals("a|b|c", StringUtils.collectionToDelimitedString(list, "|"));

        // 带前缀后缀
        assertEquals("[a],[b],[c]", StringUtils.collectionToDelimitedString(list, ",", "[", "]"));

        // 边界情况
        assertEquals("", StringUtils.collectionToDelimitedString(null, ","));
        assertEquals("", StringUtils.collectionToDelimitedString(Collections.emptyList(), ","));

        // 单元素
        assertEquals("item", StringUtils.collectionToDelimitedString(Collections.singletonList("item"), ","));
    }

    @Test
    @DisplayName("测试cleanPath方法")
    void testCleanPath() {
        // 基本路径清理
        assertEquals("/test/path", StringUtils.cleanPath("/test/path"));
        assertEquals("/test/path", StringUtils.cleanPath("\\test\\path"));

        // 处理当前目录
        assertEquals("/test/path", StringUtils.cleanPath("/test/./path"));

        // 处理上级目录
        assertEquals("/path", StringUtils.cleanPath("/test/../path"));
        assertEquals("../path", StringUtils.cleanPath("../path"));

        // 处理URL前缀
        assertEquals("file:/path", StringUtils.cleanPath("file:/test/../path"));

        // 边界情况
        assertEquals("", StringUtils.cleanPath(""));
        assertEquals("", StringUtils.cleanPath("."));
        assertEquals("..", StringUtils.cleanPath(".."));
    }

    @Test
    @DisplayName("测试hasLength方法 - 边界情况")
    void testHasLengthParameterized() {
        assertFalse(StringUtils.hasLength(""), "空字符串应该返回false");
        assertTrue(StringUtils.hasLength(" "), "空格字符串应该返回true");
        assertTrue(StringUtils.hasLength("a"), "单字符字符串应该返回true");
        assertTrue(StringUtils.hasLength("hello world"), "多词字符串应该返回true");
    }

    @Test
    @DisplayName("测试复杂路径清理场景")
    void testCleanPathComplexScenarios() {
        // 多级上级目录
        assertEquals("/path", StringUtils.cleanPath("/a/b/c/../../../path"));

        // 连续当前目录
        assertEquals("/a/b/path", StringUtils.cleanPath("/a/b/././path"));

        // 混合场景
        assertEquals("/a/path", StringUtils.cleanPath("/a/./b/../c/.././path"));

        // Windows路径
        assertEquals("C:/path", StringUtils.cleanPath("C:\\test\\..\\path"));

        // 根路径情况
        assertEquals("/../", StringUtils.cleanPath("/../"));
        assertEquals("/", StringUtils.cleanPath("/./"));
    }

    @Test
    @DisplayName("测试applyRelativePath方法 - 基本场景")
    void testApplyRelativePathBasicScenarios() {
        // 正常路径拼接
        assertEquals("/test/path/file.txt",
                StringUtils.applyRelativePath("/test/dir", "path/file.txt"));

        // 单级路径
        assertEquals("/test/file.txt",
                StringUtils.applyRelativePath("/test/dir", "file.txt"));

        // 空相对路径
        assertEquals("/",
                StringUtils.applyRelativePath("/test", ""));
    }

    @Test
    @DisplayName("测试applyRelativePath方法 - 分隔符处理")
    void testApplyRelativePathSeparatorHandling() {
        // 相对路径以分隔符开头
        assertEquals("/test/path/file.txt",
                StringUtils.applyRelativePath("/test/dir", "/path/file.txt"));

        // 相对路径不以分隔符开头
        assertEquals("/test/dir/path/file.txt",
                StringUtils.applyRelativePath("/test/dir/", "path/file.txt"));

        // 根路径情况
        assertEquals("/file.txt",
                StringUtils.applyRelativePath("/", "file.txt"));
    }

    @Test
    @DisplayName("测试applyRelativePath方法 - 无分隔符情况")
    void testApplyRelativePathWithoutSeparator() {
        // 原路径没有分隔符
        assertEquals("relative.txt",
                StringUtils.applyRelativePath("filename", "relative.txt"));

        // 原路径为空
        assertEquals("relative.txt",
                StringUtils.applyRelativePath("", "relative.txt"));
    }

    @Test
    @DisplayName("测试applyRelativePath方法 - 复杂场景")
    void testApplyRelativePathComplexScenarios() {
        // 多级路径
        assertEquals("/a/b/c/d.txt",
                StringUtils.applyRelativePath("/a/b/c/file.txt", "d.txt"));

        // URL风格路径
        assertEquals("http://example.com/path/file.txt",
                StringUtils.applyRelativePath("http://example.com/dir", "path/file.txt"));

        // Windows风格路径（虽然方法使用/，但可以处理Windows路径字符串）
        assertEquals("C:/test/path/file.txt",
                StringUtils.applyRelativePath("C:/test/dir", "path/file.txt"));
    }

    @Test
    @DisplayName("测试applyRelativePath方法 - 边界情况")
    void testApplyRelativePathEdgeCases() {
        // 相对路径只有分隔符
        assertEquals("/",
                StringUtils.applyRelativePath("/test", "/"));

        // 原路径以分隔符结尾
        assertEquals("/test/path/file.txt",
                StringUtils.applyRelativePath("/test/", "path/file.txt"));

        // 相对路径包含多个分隔符
        assertEquals("/test/a/b/c/file.txt",
                StringUtils.applyRelativePath("/test/dir", "a/b/c/file.txt"));
    }
}