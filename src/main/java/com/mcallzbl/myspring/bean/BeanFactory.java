package com.mcallzbl.myspring.bean;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/3
 */
public interface BeanFactory {

    /**
     *
     * @param beanName Bean名称
     * @return 返回bean实例
     */
    Object getBean(String beanName);

    /**
     *
     * @param beanClass bean的类型
     * @return 返回bean实例
     * @param <T> bean类型参数
     */
    <T> T getBean(Class<T> beanClass);
}
