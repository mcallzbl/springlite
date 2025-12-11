package com.mcallzbl.springlite.util;

import org.jspecify.annotations.Nullable;

import java.util.*;

/**
 * 字符串工具类
 *
 * <p>该类提供了一系列实用的字符串操作方法，包括：
 * <ul>
 *   <li>字符串检查（如hasLength）</li>
 *   <li>路径清理和规范化</li>
 *   <li>字符串替换和删除</li>
 *   <li>集合与字符串之间的转换</li>
 *   <li>分割和连接操作</li>
 * </ul>
 *
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/7
 */
public abstract class StringUtils {

    /**
     * Windows文件夹分隔符字符
     */
    private static final char WINDOWS_FOLDER_SEPARATOR_CHAR = '\\';

    /**
     * 双反斜杠字符串
     */
    private static final String DOUBLE_BACKSLASHES = "\\\\";

    /**
     * 文件夹分隔符
     */
    private static final String FOLDER_SEPARATOR = "/";

    /**
     * Windows文件夹分隔符
     */
    private static final String WINDOWS_FOLDER_SEPARATOR = "\\";

    /**
     * 点字符
     */
    private static final char DOT_CHAR = '.';

    /**
     * 空字符串数组
     */
    private static final String[] EMPTY_STRING_ARRAY = {};

    /**
     * 上级路径标识
     */
    private static final String TOP_PATH = "..";

    /**
     * 当前路径标识
     */
    private static final String CURRENT_PATH = ".";

    /**
     * 文件夹分隔符字符
     */
    private static final char FOLDER_SEPARATOR_CHAR = '/';


    /**
     * 检查字符串是否有长度（不为null且不为空）
     *
     * @param str 要检查的字符串
     * @return 如果字符串不为null且不为空返回true，否则返回false
     */
    public static boolean hasLength(@Nullable String str) {
        return (str != null && !str.isEmpty());
    }

    public static boolean hasLength(@Nullable CharSequence str) {
        return (str != null && !str.isEmpty());  // as of JDK 15
    }

    /**
     * 清理路径，规范化路径格式
     *
     * <p>该方法会：
     * <ul>
     *   <li>统一路径分隔符为"/"</li>
     *   <li>处理"."（当前目录）和".."（上级目录）</li>
     *   <li>保留URL前缀（如"file:"）</li>
     * </ul>
     *
     * @param path 要清理的路径
     * @return 清理后的路径
     */
    public static String cleanPath(String path) {
        if (!hasLength(path)) {
            return path;
        }
        String normalizedPath;
        // 当没有反斜杠时进行优化
        if (path.indexOf(WINDOWS_FOLDER_SEPARATOR_CHAR) != -1) {
            normalizedPath = replace(path, DOUBLE_BACKSLASHES, FOLDER_SEPARATOR);
            normalizedPath = replace(normalizedPath, WINDOWS_FOLDER_SEPARATOR, FOLDER_SEPARATOR);
        } else {
            normalizedPath = path;
        }
        String pathToUse = normalizedPath;

        // 如果没有工作要做则直接返回
        if (pathToUse.indexOf(DOT_CHAR) == -1) {
            return pathToUse;
        }

        // 从要分析的路径中剥离前缀，以不将其视为第一个路径元素的一部分。
        // 这对于正确解析像"file:core/../core/io/Resource.class"这样的路径是必要的，
        // 其中".."应该只剥离第一个"core"目录，同时保留"file:"前缀。
        int prefixIndex = pathToUse.indexOf(':');
        String prefix = "";
        if (prefixIndex != -1) {
            prefix = pathToUse.substring(0, prefixIndex + 1);
            if (prefix.contains(FOLDER_SEPARATOR)) {
                prefix = "";
            } else {
                pathToUse = pathToUse.substring(prefixIndex + 1);
            }
        }
        if (pathToUse.startsWith(FOLDER_SEPARATOR)) {
            prefix = prefix + FOLDER_SEPARATOR;
            pathToUse = pathToUse.substring(1);
        }
        String[] pathArray = delimitedListToStringArray(pathToUse, FOLDER_SEPARATOR);
        // 我们需要的元素永远不会比pathArray多，在通常情况下数量相同
        Deque<String> pathElements = new ArrayDeque<>(pathArray.length);
        int tops = 0;
        for (int i = pathArray.length - 1; i >= 0; i--) {
            String element = pathArray[i];
            if (CURRENT_PATH.equals(element)) {
                // 指向当前目录 - 丢弃它
                continue;
            } else if (TOP_PATH.equals(element)) {
                // 注册找到的上层路径
                tops++;
            } else {
                if (tops > 0) {
                    // 将路径元素与对应上层路径的元素合并
                    tops--;
                } else {
                    // 找到正常路径元素
                    pathElements.addFirst(element);
                }
            }

        }

        // 所有路径元素保持不变 - 直接返回
        if (pathArray.length == pathElements.size()) {
            return normalizedPath;
        }
        // 需要保留剩余的上层路径
        for (int i = 0; i < tops; i++) {
            pathElements.addFirst(TOP_PATH);
        }
        // 如果没有其他内容，至少显式指向当前路径
        if (pathElements.size() == 1 && pathElements.getLast().isEmpty() && !prefix.endsWith(FOLDER_SEPARATOR)) {
            pathElements.addFirst(CURRENT_PATH);
        }

        String joined = collectionToDelimitedString(pathElements, FOLDER_SEPARATOR);
        // 避免与空前缀进行字符串连接
        return (prefix.isEmpty() ? joined : prefix + joined);
    }

    /**
     * 字符串替换方法
     *
     * <p>在输入字符串中查找所有旧模式的出现位置，并替换为新模式。
     * 使用StringBuilder进行高效的字符串构建。
     *
     * @param inString   输入字符串
     * @param oldPattern 要被替换的旧模式
     * @param newPattern 替换的新模式，如果为null则不进行替换
     * @return 替换后的字符串，如果参数无效则返回原字符串
     */
    public static String replace(String inString, String oldPattern, @Nullable String newPattern) {
        if (!hasLength(inString) || !hasLength(oldPattern) || newPattern == null) {
            return inString;
        }
        int index = inString.indexOf(oldPattern);
        if (index == -1) {
            // 没有找到匹配项 -> 可以直接返回原字符串
            return inString;
        }
        int capacity = inString.length();
        if (newPattern.length() > oldPattern.length()) {
            capacity += 16;
        }
        StringBuilder sb = new StringBuilder(capacity);
        int pos = 0;  // 在原字符串中的位置
        int patLen = oldPattern.length();
        while (index >= 0) {
            sb.append(inString, pos, index);
            sb.append(newPattern);
            pos = index + patLen;
            index = inString.indexOf(oldPattern, pos);
        }

        // 添加匹配项右侧的任何字符
        sb.append(inString, pos, inString.length());
        return sb.toString();
    }

    /**
     * 将分隔的字符串转换为字符串数组（不删除字符）
     *
     * @param str       输入字符串
     * @param delimiter 分隔符
     * @return 字符串数组
     */
    public static String[] delimitedListToStringArray(@Nullable String str, @Nullable String delimiter) {
        return delimitedListToStringArray(str, delimiter, null);
    }

    /**
     * 将用分隔符分隔的字符串列表转换为字符串数组
     *
     * <p>单个分隔符可以由多个字符组成，但仍被视为单个分隔符字符串，
     * 而不是一组潜在的分割字符
     *
     * @param str           输入字符串（可能为null或空）
     * @param delimiter     元素之间的分隔符（这是一个单个分隔符，
     *                      而不是一组分隔符字符）
     * @param charsToDelete 要删除的字符集合；用于删除不需要的
     *                      换行符：例如，"\r\n\f"将删除字符串中的所有换行符和换行符
     * @return 列表中的标记数组
     */
    public static String[] delimitedListToStringArray(
            @Nullable String str, @Nullable String delimiter, @Nullable String charsToDelete) {

        if (str == null) {
            return EMPTY_STRING_ARRAY;
        }
        if (delimiter == null) {
            return new String[]{str};
        }

        List<String> result = new ArrayList<>();
        if (delimiter.isEmpty()) {
            for (int i = 0; i < str.length(); i++) {
                result.add(deleteAny(str.substring(i, i + 1), charsToDelete));
            }
        } else {
            int pos = 0;
            int delPos;
            while ((delPos = str.indexOf(delimiter, pos)) != -1) {
                result.add(deleteAny(str.substring(pos, delPos), charsToDelete));
                pos = delPos + delimiter.length();
            }
            if (!str.isEmpty() && pos <= str.length()) {
                // 添加字符串的剩余部分，但不包括空输入的情况
                result.add(deleteAny(str.substring(pos), charsToDelete));
            }
        }
        return toStringArray(result);
    }

    /**
     * 删除给定字符串中的指定字符
     *
     * @param inString      原始字符串
     * @param charsToDelete 要删除的字符集合。
     *                      例如，"az\n"将删除'a'、'z'和换行符。
     * @return 处理后的字符串
     */
    public static String deleteAny(String inString, @Nullable String charsToDelete) {
        if (!hasLength(inString) || !hasLength(charsToDelete)) {
            return inString;
        }

        int lastCharIndex = 0;
        char[] result = new char[inString.length()];
        for (int i = 0; i < inString.length(); i++) {
            char c = inString.charAt(i);
            if (charsToDelete.indexOf(c) == -1) {
                result[lastCharIndex++] = c;
            }
        }
        if (lastCharIndex == inString.length()) {
            return inString;
        }
        return new String(result, 0, lastCharIndex);
    }

    /**
     * 将给定的集合复制为字符串数组
     *
     * <p>集合必须只包含字符串元素
     *
     * @param collection 要复制的集合（可能为null或空）
     * @return 字符串数组
     */
    public static String[] toStringArray(@Nullable Collection<String> collection) {
        return (!CollectionUtils.isEmpty(collection) ? collection.toArray(EMPTY_STRING_ARRAY) : EMPTY_STRING_ARRAY);
    }

    /**
     * 将集合转换为分隔字符串（例如CSV）
     *
     * <p>用于toString()实现
     *
     * @param coll  要转换的集合（可能为null或空）
     * @param delim 使用的分隔符（通常是","）
     * @return 分隔字符串
     */
    public static String collectionToDelimitedString(@Nullable Collection<?> coll, String delim) {
        return collectionToDelimitedString(coll, delim, "", "");
    }

    /**
     * 将集合转换为分隔字符串（例如CSV）
     *
     * <p>用于toString()实现。为每个元素添加前缀和后缀
     *
     * @param coll   要转换的集合（可能为null或空）
     * @param delim  使用的分隔符（通常是","）
     * @param prefix 每个元素开始时添加的字符串
     * @param suffix 每个元素结束时添加的字符串
     * @return 分隔字符串
     */
    public static String collectionToDelimitedString(
            @Nullable Collection<?> coll, String delim, String prefix, String suffix) {

        if (CollectionUtils.isEmpty(coll)) {
            return "";
        }

        int totalLength = coll.size() * (prefix.length() + suffix.length()) + (coll.size() - 1) * delim.length();
        for (Object element : coll) {
            totalLength += String.valueOf(element).length();
        }

        StringBuilder sb = new StringBuilder(totalLength);
        Iterator<?> it = coll.iterator();
        while (it.hasNext()) {
            sb.append(prefix).append(it.next()).append(suffix);
            if (it.hasNext()) {
                sb.append(delim);
            }
        }
        return sb.toString();
    }

    /**
     * 应用相对路径到给定路径
     * 将相对路径应用到指定路径上，生成新的路径
     *
     * <p>该方法会：
     * <ul>
     *   <li>找到原路径中最后一个分隔符的位置</li>
     *   <li>截取到该位置的路径部分</li>
     *   <li>根据相对路径是否以分隔符开头来决定连接方式</li>
     * </ul>
     *
     * @param path         原始路径
     * @param relativePath 要应用的相对路径
     * @return 应用相对路径后的新路径
     */
    public static String applyRelativePath(String path, String relativePath) {
        int separatorIndex = path.lastIndexOf(FOLDER_SEPARATOR_CHAR);
        if (separatorIndex != -1) {
            String newPath = path.substring(0, separatorIndex);
            if (!relativePath.startsWith(FOLDER_SEPARATOR)) {
                newPath += FOLDER_SEPARATOR_CHAR;
            }
            return newPath + relativePath;
        } else {
            return relativePath;
        }
    }

    public static String trimAllWhitespace(String str) {
        if (!hasLength(str)) {
            return str;
        }

        return trimAllWhitespace((CharSequence) str).toString();
    }

    public static CharSequence trimAllWhitespace(CharSequence str) {
        if (!hasLength(str)) {
            return str;
        }

        int len = str.length();
        StringBuilder sb = new StringBuilder(str.length());
        for (int i = 0; i < len; i++) {
            char c = str.charAt(i);
            if (!Character.isWhitespace(c)) {
                sb.append(c);
            }
        }
        return sb;
    }

}
