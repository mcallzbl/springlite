package com.mcallzbl.springlite.beans.factory.support;

import com.mcallzbl.springlite.beans.BeansException;
import com.mcallzbl.springlite.beans.factory.DisposableBean;
import com.mcallzbl.springlite.beans.factory.ObjectFactory;
import com.mcallzbl.springlite.beans.factory.config.SingletonBeanRegistry;
import com.mcallzbl.springlite.util.Assert;
import com.mcallzbl.springlite.util.StringUtils;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/3
 */
public class DefaultSingletonBeanRegistry implements SingletonBeanRegistry {

    final Lock singletonLock = new ReentrantLock();
    /**
     * 一级缓存：完全初始化好的
     */
    private final Map<String, Object> singletonObjects = new ConcurrentHashMap<>(256);

    /**
     * 二级缓存： 提前曝光的单例对象（未完全初始化）
     */
    private final Map<String, Object> earlySingletonObjects = new HashMap<>(16);

    /**
     * 三级缓存：单例工厂缓存，用于保存bean创建工厂，以便后面利用工厂为bean创建代理对象
     */
    private final Map<String, ObjectFactory<?>> singletonFactories = new HashMap<>(16);

    /**
     * 正在创建中的单例Bean名称集合
     */
    private final Set<String> singletonsCurrentlyInCreation = ConcurrentHashMap.newKeySet(16);


    /**
     * 需要销毁的Bean容器
     * 使用LinkedHashMap保证销毁顺序与注册顺序相反
     */
    private final Map<String, DisposableBean> disposableBeans = new LinkedHashMap<>();
    protected Logger log = LoggerFactory.getLogger(getClass());
    private volatile boolean singletonsCurrentlyInDestruction = false;

    /**
     * 获取单例Bean
     *
     * @param beanName Bean名称
     * @return Bean实例
     */
    @Override
    public @Nullable Object getSingleton(String beanName) {
        Object singletonObject = singletonObjects.get(beanName);

        if (singletonObject == null && isSingletonCurrentlyInCreation(beanName)) {
            singletonObject = this.earlySingletonObjects.get(beanName);

            if (singletonObject == null) {
                if (!this.singletonLock.tryLock()) {
                    return null;
                }
                try {
                    singletonObject = this.singletonObjects.get(beanName);
                    if (singletonObject == null) {
                        singletonObject = this.earlySingletonObjects.get(beanName);
                        if (singletonObject == null) {
                            ObjectFactory<?> singletonFactory = this.singletonFactories.get(beanName);
                            if (singletonFactory != null) {
                                singletonObject = singletonFactory.getObject();
                                if (this.singletonFactories.remove(beanName) != null) {
                                    this.earlySingletonObjects.put(beanName, singletonObject);
                                } else {
                                    singletonObject = this.singletonObjects.get(beanName);
                                }
                            }
                        }
                    }
                } finally {
                    this.singletonLock.unlock();
                }
            }
        }
        return singletonObject;
    }

    // TODO 创建单例
    public Object getSingleton(String beanName, ObjectFactory<?> singletonFactory) {
        synchronized (this.singletonObjects) {
            Object singletonObject = singletonObjects.get(beanName);
            if (singletonObject == null) {
                beforeSingletonCreation(beanName);

                try {
                    singletonObject = singletonFactory.getObject();
                } catch (Exception ex) {
                    throw new BeansException("创建单例Bean[" + beanName + "]失败", ex);
                } finally {
                    // 清除正在创建标记
                    afterSingletonCreation(beanName);
                }
                addSingleton(beanName, singletonObject);
            }

            return singletonObject;
        }
    }

    /**
     * 添加单例工厂到三级缓存
     *
     * @param beanName         Bean名称
     * @param singletonFactory 单例工厂
     */
    protected void addSingletonFactory(String beanName, ObjectFactory<?> singletonFactory) {
        // TODO spring原版不带锁,需要考虑一下
        synchronized (this.singletonObjects) {
            if (!this.singletonObjects.containsKey(beanName)) {
                this.singletonFactories.put(beanName, singletonFactory);
                this.earlySingletonObjects.remove(beanName);
            }
        }

    }

    /**
     * 添加单例Bean到一级缓存，并清除二三级缓存
     *
     * @param beanName        Bean名称
     * @param singletonObject 单例Bean
     */
    protected void addSingleton(String beanName, Object singletonObject) {
        Object oldObject = this.singletonObjects.putIfAbsent(beanName, singletonObject);
        if (oldObject != null) {
            throw new IllegalStateException("Could not register object [" + singletonObject +
                    "] under bean name '" + beanName + "': there is already object [" + oldObject + "] bound");
        }
        this.singletonFactories.remove(beanName);
        this.earlySingletonObjects.remove(beanName);
//        this.registeredSingletons.add(beanName);
    }

    /**
     * 标记指定的Bean正在创建中
     *
     * @param beanName Bean名称
     */
    protected void beforeSingletonCreation(String beanName) {
        if (!this.singletonsCurrentlyInCreation.add(beanName)) {
            throw new BeansException("Bean[" + beanName + "]已经在创建中");
        }
    }

    /**
     * 标记指定的Bean创建完成
     *
     * @param beanName Bean名称
     */
    protected void afterSingletonCreation(String beanName) {
        if (!this.singletonsCurrentlyInCreation.remove(beanName)) {
            throw new BeansException("Bean[" + beanName + "]不在创建中，无法结束创建过程");
        }
    }

    /**
     * 当前Bean是否正在创建中
     *
     * @param beanName Bean名称
     * @return 是否正在创建中
     */
    public boolean isSingletonCurrentlyInCreation(@Nullable String beanName) {
        return this.singletonsCurrentlyInCreation.contains(beanName);
    }

    /**
     * 注册单例Bean
     *
     * @param beanName        Bean名称
     * @param singletonObject Bean实例
     */
    @Override
    public void registerSingleton(String beanName, Object singletonObject) {
        Assert.notNull(beanName, "Bean名称不能为空");
        Assert.notNull(singletonObject, "单例对象不能为空");
        this.singletonLock.lock();
        try {
            addSingleton(beanName, singletonObject);
        } finally {
            this.singletonLock.unlock();
        }
    }

    /**
     * 注册需要销毁的Bean
     *
     * @param beanName Bean名称
     * @param bean     需要销毁的Bean
     */
    public void registerDisposableBean(String beanName, DisposableBean bean) {
        synchronized (this.disposableBeans) {
            this.disposableBeans.put(beanName, bean);
        }
    }

    /**
     * 销毁单例Bean
     * 按照注册的相反顺序销毁Bean
     */
    public void destroySingletons() {
        if (log.isTraceEnabled()) {
            log.trace("Destroying singletons in {}", this);
        }
        this.singletonsCurrentlyInDestruction = true;

        Set<String> beanNames = this.disposableBeans.keySet();
        String[] disposableBeanNames;
        synchronized (this.disposableBeans) {
            disposableBeanNames = StringUtils.toStringArray(this.disposableBeans.keySet());
        }
        for (int i = disposableBeanNames.length - 1; i >= 0; i--) {
            String beanName = disposableBeanNames[i];
            DisposableBean disposableBean = disposableBeans.remove(beanName);
            try {
                disposableBean.destroy();
            } catch (Exception e) {
                throw new BeansException("销毁Bean[" + beanName + "]时发生异常", e);
            }
        }
        this.singletonLock.lock();
        try {
            clearSingletonCache();
        } finally {
            this.singletonLock.unlock();
        }

    }

    public void destroySingleton(String beanName) {
        // TODO 完成单例的销毁

    }

    protected void clearSingletonCache() {
        this.singletonObjects.clear();
        this.singletonFactories.clear();
        this.earlySingletonObjects.clear();
        this.singletonsCurrentlyInDestruction = false;
    }

    /**
     * 判断是否包含指定名称的单例Bean
     *
     * @param beanName Bean名称
     * @return 是否包含
     */
    protected boolean containsSingleton(String beanName) {
        return singletonObjects.containsKey(beanName);
    }
}
