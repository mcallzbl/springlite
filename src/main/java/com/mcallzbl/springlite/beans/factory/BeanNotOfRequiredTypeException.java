package com.mcallzbl.springlite.beans.factory;

import com.mcallzbl.springlite.beans.BeansException;
import com.mcallzbl.springlite.util.ClassUtils;

/**
 * Bean类型不匹配异常
 * 当请求的Bean实例类型与所需类型不符时抛出此异常
 *
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/9
 */
public class BeanNotOfRequiredTypeException extends BeansException {

    /**
     * 类型错误的Bean实例名称
     */
    private final String beanName;

    /**
     * 所需的类型
     */
    private final Class<?> requiredType;

    /**
     * 实际的类型（不匹配的类型）
     */
    private final Class<?> actualType;


    /**
     * 创建一个新的Bean类型不匹配异常
     *
     * @param beanName     请求的Bean名称
     * @param requiredType 所需的类型
     * @param actualType   实际返回的类型，与期望类型不匹配
     */
    public BeanNotOfRequiredTypeException(String beanName, Class<?> requiredType, Class<?> actualType) {
        super("名为 '" + beanName + "' 的Bean期望类型为 '" + ClassUtils.getQualifiedName(requiredType) +
                "' 但实际类型为 '" + ClassUtils.getQualifiedName(actualType) + "'");
        this.beanName = beanName;
        this.requiredType = requiredType;
        this.actualType = actualType;
    }


    /**
     * 获取类型错误的Bean实例名称
     */
    public String getBeanName() {
        return this.beanName;
    }

    /**
     * 获取Bean的期望类型
     */
    public Class<?> getRequiredType() {
        return this.requiredType;
    }

    /**
     * 获取找到的实例的实际类型
     */
    public Class<?> getActualType() {
        return this.actualType;
    }

}