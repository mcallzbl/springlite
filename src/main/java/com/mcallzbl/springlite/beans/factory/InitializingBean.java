package com.mcallzbl.springlite.beans.factory;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/8
 * <p>
 * Bean初始化接口
 * 实现此接口的Bean会在所有属性设置完成后执行afterPropertiesSet方法
 */
public interface InitializingBean {

    /**
     * 在Bean的所有属性设置完成后调用
     * 可以在此方法中执行自定义的初始化逻辑
     *
     * @throws Exception 初始化过程中可能抛出的异常
     */
    void afterPropertiesSet() throws Exception;
}
