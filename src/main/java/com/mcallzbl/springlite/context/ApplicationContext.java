package com.mcallzbl.springlite.context;

import com.mcallzbl.springlite.beans.factory.ListableBeanFactory;
import com.mcallzbl.springlite.core.env.Environment;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/4
 */
public interface ApplicationContext extends ListableBeanFactory {

    /**
     * 获取应用上下文的名称
     *
     * @return 应用上下文名称
     */
    String getApplicationName();

    /**
     * 获取应用上下文的启动时间
     *
     * @return 启动时间（毫秒）
     */
    long getStartupDate();

    /**
     * 获取Environment
     *
     * @return Environment
     */
    Environment getEnvironment();
}