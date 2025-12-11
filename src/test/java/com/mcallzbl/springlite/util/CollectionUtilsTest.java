package com.mcallzbl.springlite.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * CollectionUtils工具类的单元测试
 *
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/7
 */
@DisplayName("CollectionUtils工具类测试")
class CollectionUtilsTest {

    @Test
    @DisplayName("测试isEmpty方法 - null集合")
    void testIsEmptyWithNull() {
        assertTrue(CollectionUtils.isEmpty(null), "null集合应该返回true");
    }

    @Test
    @DisplayName("测试isEmpty方法 - 空集合")
    void testIsEmptyWithEmptyCollection() {
        assertTrue(CollectionUtils.isEmpty(Collections.emptyList()), "空List应该返回true");
        assertTrue(CollectionUtils.isEmpty(Collections.emptySet()), "空Set应该返回true");
        assertTrue(CollectionUtils.isEmpty(new ArrayList<>()), "新建的空ArrayList应该返回true");
        assertTrue(CollectionUtils.isEmpty(new HashSet<>()), "新建的空HashSet应该返回true");
    }

    @Test
    @DisplayName("测试isEmpty方法 - 非空集合")
    void testIsEmptyWithNonEmptyCollection() {
        List<String> list = Arrays.asList("a", "b", "c");
        assertFalse(CollectionUtils.isEmpty(list), "非空List应该返回false");

        Set<String> set = new HashSet<>(Arrays.asList("x", "y"));
        assertFalse(CollectionUtils.isEmpty(set), "非空Set应该返回false");

        List<Integer> singleElementList = Collections.singletonList(42);
        assertFalse(CollectionUtils.isEmpty(singleElementList), "单元素List应该返回false");
    }

    @Test
    @DisplayName("测试isEmpty方法 - 包含null元素的集合")
    void testIsEmptyWithNullElements() {
        List<String> listWithNull = Arrays.asList("hello", null, "world");
        assertFalse(CollectionUtils.isEmpty(listWithNull), "包含null元素的非空集合应该返回false");

        List<String> onlyNullList = Collections.singletonList(null);
        assertFalse(CollectionUtils.isEmpty(onlyNullList), "只包含null元素的集合应该返回false");
    }

    @Test
    @DisplayName("测试isEmpty方法 - 不同类型的集合")
    void testIsEmptyWithDifferentCollectionTypes() {
        // 测试不同类型的集合
        Vector<String> vector = new Vector<>();
        assertTrue(CollectionUtils.isEmpty(vector), "空Vector应该返回true");
        vector.add("test");
        assertFalse(CollectionUtils.isEmpty(vector), "非空Vector应该返回false");

        Stack<String> stack = new Stack<>();
        assertTrue(CollectionUtils.isEmpty(stack), "空Stack应该返回true");
        stack.push("test");
        assertFalse(CollectionUtils.isEmpty(stack), "非空Stack应该返回false");

        // 测试LinkedList
        LinkedList<String> linkedList = new LinkedList<>();
        assertTrue(CollectionUtils.isEmpty(linkedList), "空LinkedList应该返回true");
        linkedList.add("test");
        assertFalse(CollectionUtils.isEmpty(linkedList), "非空LinkedList应该返回false");

        // 测试TreeSet
        TreeSet<String> treeSet = new TreeSet<>();
        assertTrue(CollectionUtils.isEmpty(treeSet), "空TreeSet应该返回true");
        treeSet.add("test");
        assertFalse(CollectionUtils.isEmpty(treeSet), "非空TreeSet应该返回false");
    }

    @Test
    @DisplayName("测试isEmpty方法 - 边界情况")
    void testIsEmptyEdgeCases() {
        // 测试包含空字符串的集合
        List<String> listWithEmptyString = Arrays.asList("", " ", "\t");
        assertFalse(CollectionUtils.isEmpty(listWithEmptyString), "包含空字符串的集合不为空");

        // 测试包含数字0的集合
        List<Integer> listWithZero = Arrays.asList(0, -1, 1);
        assertFalse(CollectionUtils.isEmpty(listWithZero), "包含数字0的集合不为空");

        // 测试包含布尔值的集合
        List<Boolean> listWithBoolean = Arrays.asList(true, false);
        assertFalse(CollectionUtils.isEmpty(listWithBoolean), "包含布尔值的集合不为空");
    }

    @Test
    @DisplayName("测试isEmpty方法 - 性能相关")
    void testIsEmptyPerformance() {
        // 测试大集合
        List<Integer> largeList = new ArrayList<>();
        for (int i = 0; i < 10000; i++) {
            largeList.add(i);
        }
        assertFalse(CollectionUtils.isEmpty(largeList), "大集合应该返回false");

        // 清空大集合后
        largeList.clear();
        assertTrue(CollectionUtils.isEmpty(largeList), "清空后的大集合应该返回true");
    }

    @Test
    @DisplayName("测试isEmpty方法 - 不可变集合")
    void testIsEmptyWithImmutableCollections() {
        // 使用Collections创建的不可变空集合
        List<String> immutableEmptyList = Collections.emptyList();
        assertTrue(CollectionUtils.isEmpty(immutableEmptyList), "不可变空集合应该返回true");

        // 使用Collections创建的不可变单元素集合
        List<String> immutableSingletonList = Collections.singletonList("test");
        assertFalse(CollectionUtils.isEmpty(immutableSingletonList), "不可变单元素集合应该返回false");

        // 使用Collections创建的不可变多元素集合
        List<String> immutableList = List.of("a", "b");
        assertFalse(CollectionUtils.isEmpty(immutableList), "不可变多元素集合应该返回false");
    }
}