package com.mcallzbl.myspring.context.support;

import com.mcallzbl.myspring.bean.factory.BeansException;
import com.mcallzbl.myspring.bean.factory.ConfigurableListableBeanFactory;
import com.mcallzbl.myspring.bean.factory.config.BeanFactoryPostProcessor;
import com.mcallzbl.myspring.bean.factory.config.BeanPostProcessor;
import com.mcallzbl.myspring.context.ConfigurableApplicationContext;
import com.mcallzbl.myspring.context.event.ApplicationEventMulticaster;
import com.mcallzbl.myspring.core.env.ConfigurableEnvironment;
import com.mcallzbl.myspring.core.env.StandardEnvironment;
import com.mcallzbl.myspring.core.io.DefaultResourceLoader;

import java.util.Map;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/4
 */
public abstract class AbstractApplicationContext extends DefaultResourceLoader
        implements ConfigurableApplicationContext {

    /**
     * 应用上下文名称
     */
    private final String applicationName = "";

    /**
     * 应用上下文启动时间
     */
    private long startupDate;

    /**
     * 事件多播器
     */
    private ApplicationEventMulticaster applicationEventMulticaster;

    /**
     * 环境对象
     */
    private ConfigurableEnvironment environment;

    /**
     * 默认构造函数
     */
    public AbstractApplicationContext() {
    }

    @Override
    public void refresh() throws BeansException {
        // TODO
        // 1. 准备刷新上下文环境
        prepareRefresh();

        // 2. 创建BeanFactory，并加载BeanDefinition
        ConfigurableListableBeanFactory beanFactory = obtainFreshBeanFactory();

        // 3. 准备BeanFactory，设置类加载器等
        prepareBeanFactory(beanFactory);

        try {
            // 4. 允许子类在标准初始化后修改应用上下文的内部BeanFactory
            postProcessBeanFactory(beanFactory);

            // 5. 调用BeanFactoryPostProcessor，修改BeanDefinition
            invokeBeanFactoryPostProcessors(beanFactory);

            // 6. 注册BeanPostProcessor，这些处理器在Bean初始化时使用
            registerBeanPostProcessors(beanFactory);


        } catch (BeansException e) {
            // 12. 销毁已创建的单例Bean
            destroyBeans();

            // 13. 重置上下文活动标志
            cancelRefresh(e);

            throw e;
        }
    }

    /**
     * 准备刷新上下文环境
     */
    protected void prepareRefresh() {
        // 记录启动时间
        this.startupDate = System.currentTimeMillis();

        // 初始化环境变量
        initPropertySources();

        // 获取环境并校验必要的属性
        getEnvironment();
    }

    /**
     * 初始化属性源
     * 子类可以重写此方法以自定义初始化逻辑
     */
    protected void initPropertySources() {
        // TODO 默认实现为空，子类可以覆盖
    }

    /**
     * 获取当前环境对象
     * 如果不存在，则创建标准环境
     *
     * @return 环境对象
     */
    @Override
    public ConfigurableEnvironment getEnvironment() {
        if (this.environment == null) {
            this.environment = createEnvironment();
        }
        return this.environment;
    }

    /**
     * 设置环境对象
     *
     * @param environment 环境对象
     */
    @Override
    public void setEnvironment(ConfigurableEnvironment environment) {
        this.environment = environment;
    }

    /**
     * 创建环境对象
     * 子类可以重写此方法以提供自定义环境
     *
     * @return 新创建的环境对象
     */
    protected ConfigurableEnvironment createEnvironment() {
        return new StandardEnvironment();
    }

    /**
     * 获取新的BeanFactory
     *
     * @return 可配置的ListableBeanFactory
     */
    protected abstract ConfigurableListableBeanFactory obtainFreshBeanFactory();

    /**
     * 准备BeanFactory
     *
     * @param beanFactory BeanFactory
     */
    public void prepareBeanFactory(ConfigurableListableBeanFactory beanFactory) {
        beanFactory.addBeanPostProcessor(new ApplicationContextAwareProcessor(this));
    }

    /**
     * 允许子类在标准初始化后修改应用上下文的内部BeanFactory
     *
     * @param beanFactory BeanFactory
     * @throws BeansException 如果处理过程中发生错误
     */
    protected abstract void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory);

    /**
     * 调用BeanFactoryPostProcessor，修改BeanDefinition
     *
     * @param beanFactory BeanFactory
     * @throws BeansException 如果处理过程中发生错误
     */
    protected void invokeBeanFactoryPostProcessors(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        Map<String, BeanFactoryPostProcessor> postProcessors = beanFactory.getBeansOfType(BeanFactoryPostProcessor.class);
        for (BeanFactoryPostProcessor postProcessor : postProcessors.values()) {
            postProcessor.postProcessBeanFactory(beanFactory);
        }
    }

    /**
     * 注册BeanPostProcessor，这些处理器在Bean初始化时使用
     *
     * @param beanFactory BeanFactory
     * @throws BeansException 如果处理过程中发生错误
     */
    protected void registerBeanPostProcessors(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        // 获取所有BeanPostProcessor类型的bean
        Map<String, BeanPostProcessor> postProcessorMap = beanFactory.getBeansOfType(BeanPostProcessor.class);
        for (BeanPostProcessor postProcessor : postProcessorMap.values()) {
            beanFactory.addBeanPostProcessor(postProcessor);
        }
    }


    /**
     * 销毁已创建的单例Bean
     */
    protected void destroyBeans() {
        getBeanFactory().destroySingletons();
    }

    /**
     * 重置上下文活动标志
     *
     * @param ex 导致取消的异常
     */
    protected abstract void cancelRefresh(BeansException ex);

    /**
     * 获取Bean工厂
     *
     * @return ConfigurableListableBeanFactory
     * @throws IllegalStateException 如果工厂尚未创建
     */
    public abstract ConfigurableListableBeanFactory getBeanFactory() throws IllegalStateException;

}
