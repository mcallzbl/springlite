//package com.mcallzbl.myspring.beans;
//
//import com.mcallzbl.myspring.beans.factory.BeanFactory;
//import com.mcallzbl.myspring.beans.factory.config.BeanDefinition;
//import com.mcallzbl.myspring.beans.factory.support.DefaultListableBeanFactory;
//import org.junit.jupiter.api.Assertions;
//import org.junit.jupiter.api.Test;
//
//class DefaultListableBeanExceptionFactoryTest {
//
//    @Test
//    void getBean() {
//        BeanFactory beanFactory = new DefaultListableBeanFactory();
//        Address bean = beanFactory.getBean(Address.class);
//        Assertions.assertNotNull(bean);
//    }
//
//    @Test
//    void beanEquals() throws Exception {
//        BeanFactory beanFactory = new DefaultListableBeanFactory();
//        Address bean1 = beanFactory.getBean(Address.class);
//        Address bean2 = beanFactory.getBean(Address.class);
//        Assertions.assertSame(bean1, bean2);
//    }
//
//    @Test
//    void beanNotSingleton() {
//        DefaultListableBeanFactory beanFactory = new DefaultListableBeanFactory();
//        BeanDefinition beanDefinition = new BeanDefinition(Address.class);
//        beanDefinition.setSingleton(false);
//        beanFactory.registerBeanDefinition("address", beanDefinition);
//        Address bean1 = beanFactory.getBean(Address.class);
//        Address bean2 = beanFactory.getBean(Address.class);
//        Assertions.assertNotSame(bean1, bean2);
//    }
//
//    @Test
//    void getBean2() {
//        DefaultListableBeanFactory beanFactory = new DefaultListableBeanFactory();
//        beanFactory.registerBeanDefinition("address", new BeanDefinition(Address.class));
//        Address bean = (Address) beanFactory.getBean("address");
//        System.out.println(bean);
//        Assertions.assertNotNull(bean);
//    }
//
//    @Test
//    void NoConstructor() throws Exception {
//        BeanFactory beanFactory = new DefaultListableBeanFactory();
//        Exception exception = Assertions.assertThrows(
//                BeansException.class,
//                () -> {
//                    Person bean = beanFactory.getBean(Person.class);
//                }
//        );
//        System.out.println(exception.getMessage());
//    }
//}