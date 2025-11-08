package com.mcallzbl.myspring.beans.factory.support;

import com.mcallzbl.myspring.beans.BeansException;
import com.mcallzbl.myspring.beans.factory.AutowireCapableBeanFactory;
import com.mcallzbl.myspring.beans.factory.config.BeanDefinition;

import java.lang.reflect.Constructor;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/3
 */
public abstract class AbstractAutowireCapableBeanFactory extends AbstractBeanFactory
        implements AutowireCapableBeanFactory {

    @Override
    protected Object createBean(String beanName, BeanDefinition beanDefinition, Object[] args) throws BeansException {
        Object bean = null;
        bean = createBeanInstance(beanDefinition, beanName, args);

        try {
            if (beanDefinition.isSingleton()) {
                final Object finalBean = bean;
                addSingletonFactory(beanName, () -> getEarlyBeanReference(beanName, beanDefinition, finalBean));
                System.out.println("将Bean[" + beanName + "]提前曝光到三级缓存");
            }

            // TODO 创建Bean包装器  填充Bean属性

        } catch (Exception e) {
            throw new BeansException("创建Bean失败: " + beanName, e);
        }
        registerDisposableBeanIfNecessary(beanName, bean, beanDefinition);

        if (beanDefinition.isSingleton()) {
            registerSingleton(beanName, bean);
        }

        return bean;

    }

    protected Object createBeanInstance(BeanDefinition beanDefinition, String beanName, Object[] args) {
        System.out.println("创建Bean实例: " + beanName + ", 构造参数: " + (args != null ? args.length : 0));

        Constructor<?>[] declaredConstructors = beanDefinition.getBeanClass().getDeclaredConstructors();
        // TODO 暂时 无参构造
        try {
            return declaredConstructors[0].newInstance(args);
        } catch (Exception e) {
            throw new BeansException("没有无参构造函数");
        }
    }

    /**
     * 获取早期Bean引用，用于解决循环依赖
     * 主要用于AOP场景，普通Bean直接返回原始对象，AOP则返回代理对象
     *
     * @param beanName       Bean名称
     * @param beanDefinition Bean定义
     * @param bean           Bean实例
     * @return 早期引用
     */
    protected Object getEarlyBeanReference(String beanName, BeanDefinition beanDefinition, Object bean) {
        Object exposedObject = bean;
        // TODO 这里可以对Bean进行后续处理，比如创建代理对象等
        // 暂时简单实现，直接返回原始对象
        System.out.println("获取Bean[" + beanName + "]的早期引用");
        return exposedObject;
    }

    protected void registerDisposableBeanIfNecessary(String beanName, Object bean, BeanDefinition beanDefinition) {

        if (!beanDefinition.isSingleton()) {
        }

        // TODO
    }

    /**
     * 执行BeanPostProcessor的前置处理
     *
     * @param existingBean 现有的Bean实例
     * @param beanName     Bean名称
     * @return 处理后的Bean实例
     */
    @Override
    public Object applyBeanPostProcessorsBeforeInitialization(Object existingBean, String beanName) throws BeansException {
        Object result = existingBean;
//    TODO     for (BeanPostProcessor processor : getBeanPostProcessors()) {
//            Object current = processor.postProcessBeforeInitialization(result, beanName);
//            if (current == null) {
//                return result;
//            }
//            result = current;
//        }
        return result;
    }

    /**
     * 执行BeanPostProcessor的后置处理
     *
     * @param existingBean 现有的Bean实例
     * @param beanName     Bean名称
     * @return 处理后的Bean实例
     */
    @Override
    public Object applyBeanPostProcessorsAfterInitialization(Object existingBean, String beanName) throws BeansException {
        Object result = existingBean;
//      TODO  for (BeanPostProcessor processor : getBeanPostProcessors()) {
//            Object current = processor.postProcessAfterInitialization(result, beanName);
//            if (current == null) {
//                return result;
//            }
//            result = current;
//        }
        return result;
    }
}
