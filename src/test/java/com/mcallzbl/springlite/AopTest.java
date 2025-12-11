package com.mcallzbl.springlite;

import com.mcallzbl.springlite.aop.MethodBeforeAdvice;
import com.mcallzbl.springlite.aop.aspectj.AspectJExpressionPointcut;
import com.mcallzbl.springlite.aop.framework.ProxyFactory;
import com.mcallzbl.springlite.aop.support.DefaultPointcutAdvisor;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AOP功能测试
 *
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/11
 */
public class AopTest {

    /**
     * 测试AOP代理功能
     */
    @Test
    public void testAopProxy() {
        // 创建目标对象并保存引用
        TestService targetService = new TestService();

        // 创建代理工厂
        ProxyFactory pf = new ProxyFactory(targetService);

        // 创建切点表达式
        AspectJExpressionPointcut pointcut = new AspectJExpressionPointcut();
        pointcut.setExpression("execution(* com.mcallzbl.springlite.AopTest$ITestService.*(..))");

        // 创建前置通知
        TestBeforeAdvice beforeAdvice = new TestBeforeAdvice();

        // 创建顾问
        DefaultPointcutAdvisor advisor = new DefaultPointcutAdvisor(pointcut, beforeAdvice);

        // 添加顾问到代理工厂
        pf.addAdvisor(advisor);

        // 获取代理对象
        ITestService testService = (ITestService) pf.getProxy();

        // 测试方法调用
        String result1 = testService.sayHello();
        assertNotNull(result1);
        assertEquals("TestService.sayHello()", result1);
        assertEquals(1, targetService.getCount()); // 直接访问目标对象，避免触发AOP
        assertEquals(1, beforeAdvice.getCounter());

        // 测试带参数的方法
        String result2 = testService.sayHello("World");
        assertNotNull(result2);
        assertEquals("Hello, World!", result2);
        assertEquals(2, targetService.getCount()); // 直接访问目标对象，避免触发AOP
        assertEquals(2, beforeAdvice.getCounter());
    }

    /**
     * 测试切点表达式匹配
     */
    @Test
    public void testPointcutExpression() {
        AspectJExpressionPointcut pointcut = new AspectJExpressionPointcut();

        // 测试匹配所有ITestService方法
        pointcut.setExpression("execution(* com.mcallzbl.springlite.AopTest$ITestService.*(..))");

        try {
            Method sayHelloMethod = ITestService.class.getMethod("sayHello");
            Method sayHelloWithNameMethod = ITestService.class.getMethod("sayHello", String.class);
            Method getCountMethod = ITestService.class.getMethod("getCount");

            assertTrue(pointcut.matches(sayHelloMethod, ITestService.class));
            assertTrue(pointcut.matches(sayHelloWithNameMethod, ITestService.class));
            assertTrue(pointcut.matches(getCountMethod, ITestService.class));
        } catch (NoSuchMethodException e) {
            fail("Method should exist: " + e.getMessage());
        }
    }

    /**
     * 测试代理工厂配置
     */
    @Test
    public void testProxyFactoryConfiguration() throws Exception {
        TestService target = new TestService();
        ProxyFactory pf = new ProxyFactory(target);

        // 验证代理配置
        assertTrue(pf.getTargetSource() != null);
        assertEquals(target, pf.getTargetSource().getTarget());

        // 测试无顾问时的代理
        ITestService proxyWithoutAdvice = (ITestService) pf.getProxy();
        String result = proxyWithoutAdvice.sayHello();
        assertEquals("TestService.sayHello()", result);
        assertEquals(1, target.getCount());
    }

    /**
     * 测试多个顾问
     */
    @Test
    public void testMultipleAdvisors() {
        ProxyFactory pf = new ProxyFactory(new TestService());

        // 创建第一个切点：匹配sayHello方法
        AspectJExpressionPointcut pointcut1 = new AspectJExpressionPointcut();
        pointcut1.setExpression("execution(* com.mcallzbl.springlite.AopTest$ITestService.sayHello(..))");

        TestBeforeAdvice advice1 = new TestBeforeAdvice();
        DefaultPointcutAdvisor advisor1 = new DefaultPointcutAdvisor(pointcut1, advice1);

        // 创建第二个切点：匹配所有方法
        AspectJExpressionPointcut pointcut2 = new AspectJExpressionPointcut();
        pointcut2.setExpression("execution(* com.mcallzbl.springlite.AopTest$ITestService.*(..))");

        TestBeforeAdvice advice2 = new TestBeforeAdvice();
        DefaultPointcutAdvisor advisor2 = new DefaultPointcutAdvisor(pointcut2, advice2);

        // 添加顾问
        pf.addAdvisor(advisor1);
        pf.addAdvisor(advisor2);

        ITestService proxy = (ITestService) pf.getProxy();

        // 调用sayHello，应该触发两个通知
        proxy.sayHello();
        assertEquals(1, advice1.getCounter()); // advice1被调用1次
        assertEquals(1, advice2.getCounter()); // advice2被调用1次

        // 调用getCount，只触发advice2
        proxy.getCount();
        assertEquals(1, advice1.getCounter()); // advice1计数不变
        assertEquals(2, advice2.getCounter()); // advice2计数增加

        // 再次调用sayHello，两个通知都会被触发
        proxy.sayHello("World");
        assertEquals(2, advice1.getCounter()); // advice1计数增加
        assertEquals(3, advice2.getCounter()); // advice2计数也增加
    }

    /**
     * 测试接口
     */
    interface ITestService {
        String sayHello();

        String sayHello(String name);

        int getCount();
    }

    /**
     * 测试服务实现
     */
    static class TestService implements ITestService {
        private int count = 0;

        @Override
        public String sayHello() {
            count++;
            return "TestService.sayHello()";
        }

        @Override
        public String sayHello(String name) {
            count++;
            return "Hello, " + name + "!";
        }

        @Override
        public int getCount() {
            return count;
        }
    }

    /**
     * 测试前置通知
     */
    static class TestBeforeAdvice implements MethodBeforeAdvice {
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
}