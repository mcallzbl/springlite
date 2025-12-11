package com.mcallzbl.springlite.beans.factory.xml;

import com.mcallzbl.springlite.beans.BeansException;
import com.mcallzbl.springlite.beans.factory.support.BeanDefinitionRegistry;
import org.dom4j.Element;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/6
 * 命名空间处理器接口
 * 用于处理XML中的自定义命名空间
 */
public interface NamespaceHandler {

    /**
     * 初始化命名空间处理器
     */
    void init();

    /**
     * 解析命名空间元素
     *
     * @param element  要解析的元素
     * @param registry Bean定义注册表
     * @throws BeansException 如果解析过程中发生错误
     */
    void parse(Element element, BeanDefinitionRegistry registry) throws BeansException;

    /**
     * 解析自定义属性
     *
     * @param element       包含属性的元素
     * @param attributeName 属性名
     * @param registry      Bean定义注册表
     * @throws BeansException 如果解析过程中发生错误
     */
    void decorate(Element element, String attributeName, BeanDefinitionRegistry registry) throws BeansException;
}