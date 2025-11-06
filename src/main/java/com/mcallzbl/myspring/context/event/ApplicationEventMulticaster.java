package com.mcallzbl.myspring.context.event;

import com.mcallzbl.myspring.context.ApplicationEvent;
import com.mcallzbl.myspring.context.ApplicationListener;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/4
 * 应用事件多播器接口
 * 负责将事件广播给所有注册的监听器
 */
public interface ApplicationEventMulticaster {

    /**
     * 添加事件监听器
     *
     * @param listener 要添加的监听器
     */
    void addApplicationListener(ApplicationListener<ApplicationEvent> listener);

    /**
     * 移除事件监听器
     *
     * @param listener 要移除的监听器
     */
    void removeApplicationListener(ApplicationListener<ApplicationEvent> listener);

    /**
     * 删除所有监听器
     */
    void removeAllListeners();

    /**
     * 将事件多播给所有匹配的监听器
     *
     * @param event 要多播的事件
     */
    void multicastEvent(ApplicationEvent event);
}
