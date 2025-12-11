package com.mcallzbl.springlite.beans.factory.support;

import com.mcallzbl.springlite.beans.BeanInstantiationException;
import com.mcallzbl.springlite.beans.BeansException;
import com.mcallzbl.springlite.beans.factory.config.BeanDefinition;

import java.lang.reflect.Constructor;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/8
 * <p>
 * 简单实例化策略
 * 基于JDK反射机制实现的Bean实例化策略
 */
public class SimpleInstantiationStrategy implements InstantiationStrategy {

    @Override
    public Object instantiate(BeanDefinition beanDefinition, String beanName, Constructor<?> ctor, Object[] args) throws BeansException {
        Class<?> clazz = beanDefinition.getBeanClass();
        if (clazz.isInterface()) {
            throw new BeanInstantiationException(clazz, "指定的类是一个接口");
        }
        Constructor<?> constructorToUse;
        if (ctor != null) {
            constructorToUse = ctor;
        } else {
            try {
                constructorToUse = clazz.getDeclaredConstructor();
            } catch (Throwable ex) {
                throw new BeanInstantiationException(clazz, "未找到默认构造器", ex);
            }
        }
        if (args == null || args.length == 0) {
            return BeanUtils.instantiateClass(constructorToUse);
        }
        return BeanUtils.instantiateClass(constructorToUse, args);
    }
}