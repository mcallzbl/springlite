package com.mcallzbl.myspring.beans.factory.config;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/7
 */
public record BeanReference(String beanName) {

    /**
     * 创建一个Bean引用
     *
     * @param beanName 被引用的Bean名称
     */
    public BeanReference {
    }

    /**
     * 获取被引用的Bean名称
     *
     * @return Bean名称
     */
    @Override
    public String beanName() {
        return this.beanName;
    }

    @Override
    public String toString() {
        return "对Bean[" + this.beanName + "]的引用";
    }
}
