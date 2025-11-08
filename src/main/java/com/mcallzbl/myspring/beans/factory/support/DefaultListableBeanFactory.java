package com.mcallzbl.myspring.beans.factory.support;

import com.mcallzbl.myspring.beans.BeansException;
import com.mcallzbl.myspring.beans.factory.BeanFactory;
import com.mcallzbl.myspring.beans.factory.ConfigurableListableBeanFactory;
import com.mcallzbl.myspring.beans.factory.config.BeanDefinition;
import com.mcallzbl.myspring.beans.factory.config.ConfigurableBeanFactory;
import com.mcallzbl.myspring.beans.factory.config.Scope;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/3
 */
public class DefaultListableBeanFactory extends AbstractAutowireCapableBeanFactory implements ConfigurableListableBeanFactory, BeanDefinitionRegistry {
//    private final Map<Class<?>, Object> beanSingletonMap = new HashMap<>();

    private final Map<String, BeanDefinition> beanDefinitionMap = new HashMap<>();

    /**
     * 作用域容器
     */
    private final Map<String, Scope> scopes = new ConcurrentHashMap<>(8);

    /**
     * 父BeanFactory
     */
    private BeanFactory parentBeanFactory;

    /**
     *
     * @param beanName Bean名称
     * @return 返回bean实例
     */
//    @Override
//    public Object getBean(String beanName) {
//        BeanDefinition beanDefinition = getBeanDefinition(beanName);
//        return createBean(beanDefinition);
//    }

    /**
     * 根据Bean名称和类型获取Bean实例
     *
     * @param name         Bean名称
     * @param requiredType Bean类型
     * @return Bean实例
     * @throws BeansException 如果获取Bean失败
     */
//    @Override
//    public <T> T getBean(String name, Class<T> requiredType) throws BeansException {
//        return null;
//    }

    /**
     *
     * @param beanClass bean的类型
     * @return 返回bean实例
     */
//    @Override
//    public <T> T getBean(Class<T> beanClass) {
//        if (beanClass == null) {
//            return null;
//        }
//        BeanDefinition beanDefinition = new BeanDefinition(beanClass);
//
//        return (T) createBean(beanDefinition);
//    }

    /**
     * 根据Bean名称和构造参数获取Bean实例
     *
     * @param name Bean名称
     * @param args 构造参数
     * @return Bean实例
     * @throws BeansException 如果获取Bean失败
     */
//    @Override
//    public Object getBean(String name, Object... args) throws BeansException {
//        return null;
//    }

    /**
     * 判断是否包含指定名称的Bean
     *
     * @param name Bean名称
     * @return 是否包含
     */
//    @Override
//    public boolean containsBean(String name) {
//        return false;
//    }


//    protected Object createBean(BeanDefinition beanDefinition) {
//        Class<?> beanClass = beanDefinition.getBeanClass();
//        if (beanDefinition.isSingleton()) {
//            if (beanSingletonMap.containsKey(beanClass)) {
//                return beanSingletonMap.get(beanClass);
//            } else {
//                try {
//                    Constructor<?> constructor = beanClass.getConstructor();
//                    Object instance = constructor.newInstance();
//                    beanSingletonMap.put(beanClass, instance);
//                    return instance;
//                } catch (NoSuchMethodException e) {
//                    throw new BeansException(beanClass.getName() + "没有无参构造方法");
//                } catch (InvocationTargetException | InstantiationException | IllegalAccessException e) {
//                    e.printStackTrace();
//                }
//            }
//        } else {
//            try {
//                Constructor<?> constructor = beanClass.getConstructor();
//                Object instance = constructor.newInstance();
//                return instance;
//            } catch (NoSuchMethodException e) {
//                throw new BeansException(beanClass.getName() + "没有无参构造方法");
//            } catch (InvocationTargetException | InstantiationException | IllegalAccessException e) {
//                throw new BeansException(beanClass.getName() + "创建失败");
//            }
//        }
//        return null;
//    }

    /**
     *
     * @param beanName       bean名称
     * @param beanDefinition bean的定义
     */
    @Override
    public void registerBeanDefinition(String beanName, BeanDefinition beanDefinition) {
        beanDefinitionMap.put(beanName, beanDefinition);
    }

    /**
     *
     * @param beanName bean名称
     * @return bean定义
     */
    @Override
    public BeanDefinition getBeanDefinition(String beanName) throws BeansException {
        BeanDefinition beanDefinition = beanDefinitionMap.get(beanName);
        if (beanDefinition == null) {
            throw new BeansException("找不到名为 '" + beanName + "' 的BeanDefinition");
        }
        return beanDefinition;
    }

    /**
     *
     * @param beanName bean名称
     * @return 是否存在该名称的bean定义
     */
    @Override
    public boolean containsBeanDefinition(String beanName) {
        return beanDefinitionMap.containsKey(beanName);
    }

    /**
     * 获取所有已注册的Bean名称
     *
     * @return Bean名称数组
     */
    @Override
    public String[] getBeanDefinitionNames() {
        return beanDefinitionMap.keySet().toArray(new String[0]);
    }

    /**
     * 根据类型获取Bean名称
     *
     * @param type Bean类型
     * @return Bean名称数组
     */
    public String[] getBeanNamesForType(Class<?> type) {
        return beanDefinitionMap.entrySet().stream()
                .filter(entry -> type.isAssignableFrom(entry.getValue().getBeanClass()))
                .map(Map.Entry::getKey)
                .toArray(String[]::new);
    }

    /**
     * 根据类型获取Bean实例
     *
     * @param requiredType Bean类型
     * @param <T>          Bean类型
     * @return Bean实例
     * @throws BeansException 如果获取Bean失败
     */
    @Override
    public <T> T getBean(Class<T> requiredType) throws BeansException {
        String[] beanNames = getBeanNamesForType(requiredType);
        if (beanNames.length == 0) {
            throw new BeansException("找不到类型为 '" + requiredType.getName() + "' 的Bean");
        }
        if (beanNames.length > 1) {
            throw new BeansException("找到多个类型为 '" + requiredType.getName() + "' 的Bean: " + String.join(", ", beanNames));
        }
        return getBean(beanNames[0], requiredType);
    }

    @Override
    public <T> Map<String, T> getBeansOfType(Class<T> type) throws BeansException {
        Map<String, T> result = new HashMap<>();
        for (Map.Entry<String, BeanDefinition> entry : beanDefinitionMap.entrySet()) {
            String beanName = entry.getKey();
            BeanDefinition beanDefinition = entry.getValue();
            Class<?> beanClass = beanDefinition.getBeanClass();

            if (type.isAssignableFrom(beanClass)) {
                T bean = (T) getBean(beanName);
                result.put(beanName, bean);
            }
        }
        return result;
    }

    @Override
    public void preInstantiateSingletons() throws BeansException {
        for (String beanName : getBeanDefinitionNames()) {
            BeanDefinition beanDefinition = beanDefinitionMap.get(beanName);
            if (beanDefinition.isSingleton()) {
                getBean(beanName);
            }
        }
    }

    @Override
    public void autowireBean(Object existingBean, String beanName) throws BeansException {
        // TODO 简单实现，实际自动装配更复杂
        System.out.println("自动装配Bean: " + beanName);
    }

    @Override
    public BeanFactory getParentBeanFactory() {
        return this.parentBeanFactory;
    }

    /**
     * 设置父BeanFactory
     *
     * @param parentBeanFactory 父BeanFactory
     */
    public void setParentBeanFactory(BeanFactory parentBeanFactory) {
        this.parentBeanFactory = parentBeanFactory;
    }

    @Override
    public boolean containsLocalBean(String name) {
        return containsBeanDefinition(name);
    }

    @Override
    public Class<?> getType(String name) throws BeansException {
        BeanDefinition beanDefinition = getBeanDefinition(name);
        if (beanDefinition != null) {
            return beanDefinition.getBeanClass();
        }
        if (parentBeanFactory != null) {
            if (parentBeanFactory instanceof ConfigurableBeanFactory) {
                return ((ConfigurableBeanFactory) parentBeanFactory).getType(name);
            }
        }

        throw new BeansException("找不到名为 '" + name + "' 的Bean定义");
    }

    @Override
    public void registerScope(String scopeName, Scope scope) {
        this.scopes.put(scopeName, scope);
    }

    @Override
    public Scope getRegisteredScope(String scopeName) {
        return this.scopes.get(scopeName);
    }
}
