package com.mcallzbl.springlite.beans.factory;

import org.jspecify.annotations.Nullable;

public interface HierarchicalBeanFactory extends BeanFactory {

    /**
     * 获取父BeanFactory
     *
     * @return 父BeanFactory，如果没有则返回null
     */
    @Nullable BeanFactory getParentBeanFactory();

    /**
     * 检查本地BeanFactory是否包含指定名称的Bean
     *
     * @param name Bean名称
     * @return 如果本地包含返回true
     */
    boolean containsLocalBean(String name);
} 