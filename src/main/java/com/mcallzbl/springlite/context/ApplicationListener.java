package com.mcallzbl.springlite.context;

import java.util.EventListener;

/**
 * @param <E> 事件类型
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/4
 * 应用事件监听器接口
 */
public interface ApplicationListener<E extends ApplicationEvent> extends EventListener {
    /**
     * 处理应用事件
     *
     * @param event 要处理的事件
     */
    void onApplicationEvent(E event);
}