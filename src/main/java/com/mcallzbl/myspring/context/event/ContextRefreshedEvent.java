package com.mcallzbl.myspring.context.event;

import com.mcallzbl.myspring.context.ApplicationContext;
import com.mcallzbl.myspring.context.ApplicationEvent;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/6
 * 当ApplicationContext被初始化或刷新时发布
 */
public class ContextRefreshedEvent extends ApplicationEvent {

    /**
     * 构造函数
     *
     * @param source 事件源（应用上下文）
     */
    public ContextRefreshedEvent(ApplicationContext source) {
        super(source);
    }

    /**
     * 获取应用上下文
     *
     * @return 应用上下文
     */
    public ApplicationContext getApplicationContext() {
        return (ApplicationContext) getSource();
    }
}