package com.mcallzbl.springlite.beans.factory.support;

import com.mcallzbl.springlite.beans.BeansException;
import com.mcallzbl.springlite.beans.factory.BeanFactory;
import com.mcallzbl.springlite.beans.factory.BeanNotOfRequiredTypeException;
import com.mcallzbl.springlite.beans.factory.ConfigurableBeanFactory;
import com.mcallzbl.springlite.beans.factory.config.BeanDefinition;
import com.mcallzbl.springlite.beans.factory.config.BeanPostProcessor;
import com.mcallzbl.springlite.beans.factory.config.Scope;
import com.mcallzbl.springlite.util.Assert;
import com.mcallzbl.springlite.util.StringUtils;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/3
 */
public abstract class AbstractBeanFactory extends DefaultSingletonBeanRegistry implements ConfigurableBeanFactory {

    protected final Logger log = LoggerFactory.getLogger(getClass());
    /**
     * BeanPostProcessor列表
     */
    private final List<BeanPostProcessor> beanPostProcessors = new CopyOnWriteArrayList<>();
    private final Map<String, Scope> scopes = new LinkedHashMap<>(8);
    private @Nullable BeanFactory parentBeanFactory;

    /**
     * 添加BeanPostProcessor
     *
     * @param beanPostProcessor BeanPostProcessor
     */
    public void addBeanPostProcessor(BeanPostProcessor beanPostProcessor) {
        Assert.notNull(beanPostProcessor, "BeanPostProcessor 必须不能为空");
        synchronized (this.beanPostProcessors) {
            this.beanPostProcessors.remove(beanPostProcessor);
            this.beanPostProcessors.add(beanPostProcessor);
        }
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

    // TODO 原版没有
    @Override
    public <T> T getBean(Class<T> requiredType) throws BeansException {
        return getBean(requiredType.getName(), requiredType);
    }

    @Override
    public Object getBean(String name, @Nullable Object @Nullable ... args) throws BeansException {
        return doGetBean(name, null, args);
    }

    @Override
    public boolean containsBean(String name) {
        if (containsSingleton(name) || containsBeanDefinition(name)) {
            return true;
        }
        BeanFactory parentBeanFactory = getParentBeanFactory();
        return (parentBeanFactory != null) && parentBeanFactory.containsBean(name);
    }

    // TODO 简单实现
    protected <T> T doGetBean(
            String beanName, @Nullable Class<T> requiredType, @Nullable Object @Nullable [] args)
            throws BeansException {
        Object bean = getSingleton(beanName);
        if (bean != null && args == null) {
            log.atTrace().log(() -> {
                if (isSingletonCurrentlyInCreation(beanName)) {
                    return String.format("返回缓存的单例Bean '%s' 实例，尚未完全初始化 - 这是循环引用的结果", beanName);
                } else {
                    return String.format("返回缓存的单例Bean '%s' 实例", beanName);
                }
            });
            return typeCheckAndCast(bean, requiredType, beanName);
        }

        BeanFactory parentBeanFactory = getParentBeanFactory();
        if (parentBeanFactory != null && !containsBeanDefinition(beanName)) {
            if (parentBeanFactory instanceof AbstractBeanFactory abf) {
                return abf.doGetBean(beanName, requiredType, args);
            } else if (args != null) {
                return (T) parentBeanFactory.getBean(beanName, args);
            } else {
                return (T) parentBeanFactory.getBean(beanName);
            }
        }

        BeanDefinition beanDefinition = getBeanDefinition(beanName);
        // TODO 解决依赖
        if (beanDefinition.isSingleton()) {
            bean = getSingleton(beanName, () -> {
                try {
                    return createBean(beanName, beanDefinition, args);
                } catch (BeansException ex) {
                    destroySingleton(beanName);
                    throw new BeansException("创建Bean[" + beanName + "]失败", ex);
                }
            });
            return typeCheckAndCast(bean, requiredType, beanName);
        } else if (beanDefinition.isPrototype()) {
            // TODO 需要给原型前后做标识
            bean = createBean(beanName, beanDefinition, args);
            System.out.println("创建原型Bean: " + beanName);
        } else {
            String scopeName = beanDefinition.getScope();
            if (!StringUtils.hasLength(scopeName)) {
                throw new IllegalStateException("'" + beanName + "'" + "没有scope定义");
            }
            Scope scope = scopes.get(scopeName);
            if (scope == null) {
                throw new IllegalStateException("没有为作用域名称 '" + scopeName + "' 注册Scope");
            }
            try {
                Object scopedInstance = scope.get(beanName, () -> {
                    // TODO 需要给原型前后做标识
                    return createBean(beanName, beanDefinition, args);
                });
            } catch (IllegalStateException ex) {
                throw new BeansException(beanName + " 作用域 '" + scopeName + "' 对当前线程未激活；如果您打算从单例中引用此Bean，请考虑" +
                        "为其定义一个作用域代理", ex);
            }
        }

        return typeCheckAndCast(bean, requiredType, beanName);
    }

    private <T> T typeCheckAndCast(Object bean, Class<T> requiredType, String beanName) {
        if (requiredType != null) {
            if (!requiredType.isInstance(bean)) {
                throw new BeanNotOfRequiredTypeException(beanName, requiredType, bean.getClass());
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
    protected abstract Object createBean(String beanName, BeanDefinition beanDefinition, @Nullable Object @Nullable [] args)
            throws BeansException;

    /**
     * 判断是否包含指定名称的BeanDefinition
     *
     * @param beanName Bean名称
     * @return 是否包含
     */
    protected abstract boolean containsBeanDefinition(String beanName);

    @Override
    public @Nullable BeanFactory getParentBeanFactory() {
        return this.parentBeanFactory;
    }

    @Override
    public void setParentBeanFactory(@Nullable BeanFactory parentBeanFactory) {
        if (this.parentBeanFactory != null && this.parentBeanFactory != parentBeanFactory) {
            throw new IllegalStateException("已经关联了父级BeanFactory: " + this.parentBeanFactory);
        }
        if (this == parentBeanFactory) {
            throw new IllegalStateException("不能将父级BeanFactory设置为自己");
        }
        this.parentBeanFactory = parentBeanFactory;
    }

    @Override
    public void registerScope(String scopeName, Scope scope) {
        Assert.notNull(scopeName, "作用域标识符不能为空");
        Assert.notNull(scope, "作用域不能为空");
        if (SCOPE_SINGLETON.equals(scopeName) || SCOPE_PROTOTYPE.equals(scopeName)) {
            throw new IllegalArgumentException("不能替换现有的作用域 'singleton' 和 'prototype'");
        }
        Scope previous = this.scopes.put(scopeName, scope);
        if (previous != null && previous != scope) {
            log.debug("替换作用域 '{}' 从 [{}] 到 [{}]", scopeName, previous, scope);
        } else {
            log.trace("注册作用域 '{}' 使用实现 [{}]", scopeName, scope);
        }
    }

    @Override
    public String[] getRegisteredScopeNames() {
        return StringUtils.toStringArray(this.scopes.keySet());
    }

    @Override
    public @Nullable Scope getRegisteredScope(String scopeName) {
        Assert.notNull(scopeName, "作用域标识符不能为空");
        return this.scopes.get(scopeName);
    }

}
