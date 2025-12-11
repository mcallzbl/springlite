package com.mcallzbl.springlite.aop;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/11/8
 * <p>
 * 具有切点的切面接口
 * 扩展了Advisor接口，添加了获取切点的方法
 */
public interface PointcutAdvisor extends Advisor {

    /**
     * 返回此切面的切点
     *
     * @return 切点对象
     */
    Pointcut getPointcut();
}