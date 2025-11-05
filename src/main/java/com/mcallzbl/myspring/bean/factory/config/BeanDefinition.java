package com.mcallzbl.myspring.bean.factory.config;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/3
 */
public class BeanDefinition {
    private Class<?> beanClass;

    private boolean singleton;

    public BeanDefinition(Class<?> beanClass) {
        this.beanClass = beanClass;
        this.singleton = true;
    }

    public boolean isSingleton() {
        return singleton;
    }

    public void setSingleton(boolean singleton) {
        this.singleton = singleton;
    }

    public Class<?> getBeanClass() {
        return beanClass;
    }

    public void setBeanClass(Class<?> beanClass) {
        this.beanClass = beanClass;
    }
}
