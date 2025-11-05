package com.mcallzbl.myspring.bean.factory;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/3
 */
public class BeansException extends RuntimeException {

    /**
     * 创建一个新的Bean异常
     *
     * @param message 异常消息
     */
    public BeansException(String message) {
        super(message);
    }

    /**
     * 创建一个新的Bean异常
     *
     * @param message 异常消息
     * @param cause   原始异常
     */
    public BeansException(String message, Throwable cause) {
        super(message, cause);
    }
}