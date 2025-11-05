package com.mcallzbl.myspring.bean.factory.support;

import com.mcallzbl.myspring.bean.factory.BeansException;
import com.mcallzbl.myspring.bean.factory.DisposableBean;
import com.mcallzbl.myspring.bean.factory.ObjectFactory;
import com.mcallzbl.myspring.bean.factory.config.SingletonBeanRegistry;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/3
 */
public class DefaultSingletonBeanRegistry implements SingletonBeanRegistry {

    /**
     * 一级缓存：完全初始化好的
     */
    private final Map<String, Object> singletonObjects = new ConcurrentHashMap<>();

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
    private final Set<String> singletonsCurrentlyInCreation = ConcurrentHashMap.newKeySet();


    /**
     * 需要销毁的Bean容器
     * 使用LinkedHashMap保证销毁顺序与注册顺序相反
     */
    private final Map<String, DisposableBean> disposableBeans = new LinkedHashMap<>();

    /**
     * 获取单例Bean
     *
     * @param beanName Bean名称
     * @return Bean实例
     */
    @Override
    public Object getSingleton(String beanName) {
        Object singletonObject = singletonObjects.get(beanName);

        if (singletonObject == null && isSingletonCurrentlyInCreation(beanName)) {
            synchronized (this.singletonObjects) {
                singletonObject = earlySingletonObjects.get(beanName);

                if (singletonObject == null) {
                    ObjectFactory<?> singletonFactory = singletonFactories.get(beanName);
                    if (singletonFactory != null) {
                        singletonObject = singletonFactory.getObject();

                        earlySingletonObjects.put(beanName, singletonObject);
                        singletonFactories.remove(beanName);
                    }
                }
            }
        }
        return singletonObject;
    }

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
        synchronized (this.singletonObjects) {
            this.singletonObjects.put(beanName, singletonObject);
            this.singletonFactories.remove(beanName);
            this.earlySingletonObjects.remove(beanName);
        }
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
    public boolean isSingletonCurrentlyInCreation(String beanName) {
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

    }

    /**
     * 注册需要销毁的Bean
     *
     * @param beanName Bean名称
     * @param bean     需要销毁的Bean
     */
    public void registerDisposableBean(String beanName, DisposableBean bean) {
        disposableBeans.put(beanName, bean);
    }

    /**
     * 销毁单例Bean
     * 按照注册的相反顺序销毁Bean
     */
    public void destroySingletons() {
        Set<String> beanNames = this.disposableBeans.keySet();
        String[] disposableBeanNames = beanNames.toArray(new String[0]);

        for (int i = disposableBeanNames.length - 1; i >= 0; i--) {
            String beanName = disposableBeanNames[i];
            DisposableBean disposableBean = disposableBeans.remove(beanName);
            try {
                disposableBean.destroy();
            } catch (Exception e) {
                throw new BeansException("销毁Bean[" + beanName + "]时发生异常", e);
            }
        }
        this.singletonObjects.clear();
        this.earlySingletonObjects.clear();
        this.singletonFactories.clear();
        this.singletonsCurrentlyInCreation.clear();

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
