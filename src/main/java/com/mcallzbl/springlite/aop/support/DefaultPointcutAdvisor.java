package com.mcallzbl.springlite.aop.support;

import com.mcallzbl.springlite.aop.Advice;
import com.mcallzbl.springlite.aop.Pointcut;
import com.mcallzbl.springlite.aop.PointcutAdvisor;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/9
 */
public class DefaultPointcutAdvisor implements PointcutAdvisor {

    private Advice advice;
    private Pointcut pointcut = Pointcut.TRUE;

    /**
     * 创建一个空的DefaultPointcutAdvisor
     * 通知必须通过setAdvice方法设置
     */
    public DefaultPointcutAdvisor() {
    }

    /**
     * 使用给定的通知创建一个DefaultPointcutAdvisor
     * 将使用默认的Pointcut.TRUE切点
     *
     * @param advice 要使用的通知
     */
    public DefaultPointcutAdvisor(Advice advice) {
        this.advice = advice;
    }

    /**
     * 使用给定的切点和通知创建一个DefaultPointcutAdvisor
     *
     * @param pointcut 要使用的切点
     * @param advice   要使用的通知
     */
    public DefaultPointcutAdvisor(Pointcut pointcut, Advice advice) {
        this.pointcut = pointcut;
        this.advice = advice;
    }

    @Override
    public Advice getAdvice() {
        return this.advice;
    }

    /**
     * 设置此切面的通知
     *
     * @param advice 要设置的通知
     */
    public void setAdvice(Advice advice) {
        this.advice = advice;
    }

    @Override
    public Pointcut getPointcut() {
        return this.pointcut;
    }

    /**
     * 设置此切面的切点
     *
     * @param pointcut 要设置的切点
     */
    public void setPointcut(Pointcut pointcut) {
        this.pointcut = (pointcut != null ? pointcut : Pointcut.TRUE);
    }

    @Override
    public boolean isPerInstance() {
        return true;
    }
}