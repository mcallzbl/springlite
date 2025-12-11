package com.mcallzbl.springlite.beans.factory.support;

import com.mcallzbl.springlite.beans.BeansException;
import com.mcallzbl.springlite.beans.factory.config.BeanDefinition;

public interface BeanDefinitionRegistry {

    /**
     * 注册BeanDefinition
     *
     * @param beanName       Bean名称
     * @param beanDefinition Bean定义
     */
    void registerBeanDefinition(String beanName, BeanDefinition beanDefinition);

    /**
     * 获取BeanDefinition
     *
     * @param beanName Bean名称
     * @return Bean定义
     * @throws BeansException 如果找不到BeanDefinition
     */
    BeanDefinition getBeanDefinition(String beanName) throws BeansException;

    /**
     * 判断是否包含指定名称的BeanDefinition
     *
     * @param beanName Bean名称
     * @return 是否包含
     */
    boolean containsBeanDefinition(String beanName);

    /**
     * 获取所有已注册的Bean名称
     *
     * @return Bean名称数组
     */
    String[] getBeanDefinitionNames();
} 