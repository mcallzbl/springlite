package com.mcallzbl.myspring;

import com.mcallzbl.myspring.aop.MethodBeforeAdvice;
import com.mcallzbl.myspring.aop.aspectj.AspectJExpressionPointcut;
import com.mcallzbl.myspring.aop.framework.ProxyFactory;
import com.mcallzbl.myspring.aop.support.DefaultPointcutAdvisor;

import java.lang.reflect.Method;

interface ITestService {
    String sayHello();
}

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/10
 */
public class Main {
    static void main() {
        ProxyFactory pf = new ProxyFactory(new TestService());
        AspectJExpressionPointcut pointcut = new AspectJExpressionPointcut();
        pointcut.setExpression("execution(* com.mcallzbl.myspring.ITestService.*(..))");

        TestBeforeAdvice beforeAdvice = new TestBeforeAdvice();
        DefaultPointcutAdvisor advisor = new DefaultPointcutAdvisor(pointcut, beforeAdvice);

        pf.addAdvisor(advisor);
        ITestService testService = (ITestService) pf.getProxy();
        testService.sayHello();

    }
}

class TestService implements ITestService {
    @Override
    public String sayHello() {
        return "TestService.sayHello()";
    }
}

class TestBeforeAdvice implements MethodBeforeAdvice {
    private int counter = 0;

    @Override
    public void before(Method method, Object[] args, Object target) throws Throwable {
        counter++;
        System.out.println("TestBeforeAdvice.before called, counter = " + counter);
        System.out.println("Before method [" + method.getName() + "] on target [" + target.getClass().getName() + "]");
    }

    public int getCounter() {
        return counter;
    }
}