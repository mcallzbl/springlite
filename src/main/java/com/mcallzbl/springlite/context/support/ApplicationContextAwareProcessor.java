package com.mcallzbl.springlite.context.support;

import com.mcallzbl.springlite.beans.BeansException;
import com.mcallzbl.springlite.beans.factory.config.BeanPostProcessor;
import com.mcallzbl.springlite.context.ApplicationContext;
import com.mcallzbl.springlite.context.ApplicationContextAware;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/6
 * 处理实现了ApplicationContextAware接口的Bean
 */
public record ApplicationContextAwareProcessor(
        ApplicationContext applicationContext
) implements BeanPostProcessor {

    /**
     * 构造函数
     *
     * @param applicationContext 应用上下文
     */
    public ApplicationContextAwareProcessor {
    }

    /**
     * 在Bean初始化前处理
     *
     * @param bean     Bean实例
     * @param beanName Bean名称
     * @return 处理后的Bean
     * @throws BeansException 如果处理过程中发生错误
     */
    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof ApplicationContextAware) {
            ((ApplicationContextAware) bean).setApplicationContext(applicationContext);
        }
        return bean;
    }

    /**
     * 在Bean初始化后处理
     *
     * @param bean     Bean实例
     * @param beanName Bean名称
     * @return 处理后的Bean
     * @throws BeansException 如果处理过程中发生错误
     */
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        return bean;
    }


}
