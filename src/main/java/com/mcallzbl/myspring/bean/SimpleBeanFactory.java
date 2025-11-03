package com.mcallzbl.myspring.bean;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/3
 */
public class SimpleBeanFactory implements BeanFactory {
    private final Map<Class<?>, Object> beans = new HashMap<>();
    /**
     *
     * @param beanName Bean名称
     * @return 返回bean实例
     */
    @Override
    public Object getBean(String beanName) {
        return null;
    }

    /**
     *
     * @param beanClass bean的类型
     * @return 返回bean实例
     */
    @Override
    public <T> T getBean(Class<T> beanClass) {
        if (beanClass == null) {
            return null;
        }
        if(beans.containsKey(beanClass)) {
            return (T) beans.get(beanClass);
        }else {
            try{
                Constructor<T> constructor = beanClass.getConstructor();
                T instance = constructor.newInstance();
                beans.put(beanClass, instance);
                return instance;
            }catch (NoSuchMethodException e){
                System.out.println(beanClass.getName() + "没有构造方法");
            } catch (InvocationTargetException | InstantiationException | IllegalAccessException e) {
                e.printStackTrace();
            }

        }
        return null;
    }
}
