package com.mcallzbl.myspring.bean.factory.support;

import com.mcallzbl.myspring.bean.factory.BeanFactory;
import com.mcallzbl.myspring.bean.factory.BeansException;
import com.mcallzbl.myspring.bean.factory.config.BeanDefinition;
import com.mcallzbl.myspring.bean.factory.config.BeanPostProcessor;

import java.util.ArrayList;
import java.util.List;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/3
 */
public abstract class AbstractBeanFactory extends DefaultSingletonBeanRegistry implements BeanFactory {
    /**
     * BeanPostProcessor列表
     */
    private final List<BeanPostProcessor> beanPostProcessors = new ArrayList<>();

    /**
     * 添加BeanPostProcessor
     *
     * @param beanPostProcessor BeanPostProcessor
     */
    public void addBeanPostProcessor(BeanPostProcessor beanPostProcessor) {
        // 避免重复添加  TODO优化
        this.beanPostProcessors.remove(beanPostProcessor);
        this.beanPostProcessors.add(beanPostProcessor);
    }

    /**
     * 获取BeanPostProcessor列表
     *
     * @return BeanPostProcessor列表
     */
    public List<BeanPostProcessor> getBeanPostProcessors() {
        return this.beanPostProcessors;
    }

    @Override
    public Object getBean(String name) throws BeansException {
        return doGetBean(name, null, null);
    }

    @Override
    public <T> T getBean(String name, Class<T> requiredType) throws BeansException {
        return doGetBean(name, requiredType, null);
    }

    @Override
    public <T> T getBean(Class<T> requiredType) throws BeansException {
        return getBean(requiredType.getName(), requiredType);
    }

    @Override
    public Object getBean(String name, Object... args) throws BeansException {
        return doGetBean(name, null, args);
    }

    @Override
    public boolean containsBean(String name) {
        return containsSingleton(name) || containsBeanDefinition(name);
    }

    protected <T> T doGetBean(String name, Class<T> requiredType, Object[] args) throws BeansException {
        Object bean = getSingleton(name);
        if (bean != null) {
            System.out.println("从缓存中获取到Bean： " + name);
            return typeCheckAndCast(bean, requiredType, name);
        }

        BeanDefinition beanDefinition = getBeanDefinition(name);

        if (beanDefinition.isSingleton()) {
            bean = getSingleton(name, () -> {
                try {
                    return createBean(name, beanDefinition, args);
                } catch (Exception ex) {
                    throw new BeansException("创建Bean[" + name + "]失败", ex);
                }
            });
            System.out.println("创建并缓存单例bean: " + name);
        } else {
            bean = createBean(name, beanDefinition, args);
            System.out.println("创建原型Bean: " + name);
        }
        return typeCheckAndCast(bean, requiredType, name);
    }

    private <T> T typeCheckAndCast(Object bean, Class<T> requiredType, String beanName) {
        if (requiredType != null) {
            if (!requiredType.isInstance(bean)) {
                throw new BeansException("Bean '" + beanName + "'的类型不匹配。期望类型：" + requiredType.getName()
                        + ", 实际类型：" + bean.getClass().getName());
            }
            return requiredType.cast(bean); // 类型安全转换
        }

        // requiredType为null时，无法进行类型检查
        @SuppressWarnings("unchecked")
        T result = (T) bean;
        return result;
    }

    /**
     * 获取BeanDefinition
     *
     * @param beanName Bean名称
     * @return Bean定义
     * @throws BeansException 如果找不到BeanDefinition
     */
    protected abstract BeanDefinition getBeanDefinition(String beanName) throws BeansException;

    /**
     * 创建Bean实例
     *
     * @param beanName       Bean名称
     * @param beanDefinition Bean定义
     * @param args           构造参数
     * @return Bean实例
     * @throws BeansException 如果创建Bean失败
     */
    protected abstract Object createBean(String beanName, BeanDefinition beanDefinition, Object[] args) throws BeansException;

    /**
     * 判断是否包含指定名称的BeanDefinition
     *
     * @param beanName Bean名称
     * @return 是否包含
     */
    protected abstract boolean containsBeanDefinition(String beanName);

    /**
     * 执行BeanPostProcessor的前置处理
     *
     * @param existingBean 现有的Bean实例
     * @param beanName     Bean名称
     * @return 处理后的Bean实例
     */
    public abstract Object applyBeanPostProcessorsBeforeInitialization(Object existingBean, String beanName) throws BeansException;

    /**
     * 执行BeanPostProcessor的后置处理
     *
     * @param existingBean 现有的Bean实例
     * @param beanName     Bean名称
     * @return 处理后的Bean实例
     */
    public abstract Object applyBeanPostProcessorsAfterInitialization(Object existingBean, String beanName) throws BeansException;
}
