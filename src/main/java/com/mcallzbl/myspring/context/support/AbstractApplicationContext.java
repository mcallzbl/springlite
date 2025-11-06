package com.mcallzbl.myspring.context.support;

import com.mcallzbl.myspring.bean.factory.BeansException;
import com.mcallzbl.myspring.bean.factory.ConfigurableListableBeanFactory;
import com.mcallzbl.myspring.context.ConfigurableApplicationContext;
import com.mcallzbl.myspring.context.event.ApplicationEventMulticaster;
import com.mcallzbl.myspring.core.env.ConfigurableEnvironment;
import com.mcallzbl.myspring.core.env.StandardEnvironment;
import com.mcallzbl.myspring.core.io.DefaultResourceLoader;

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

}
