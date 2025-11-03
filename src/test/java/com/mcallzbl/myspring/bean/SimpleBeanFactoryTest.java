package com.mcallzbl.myspring.bean;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class SimpleBeanFactoryTest {

    @Test
    void getBean() {
        BeanFactory beanFactory = new SimpleBeanFactory();
        Address bean = beanFactory.getBean(Address.class);
        Assertions.assertNotNull(bean);
    }

    @Test
    void beanEquals() throws Exception {
        BeanFactory beanFactory = new SimpleBeanFactory();
        Address bean1 = beanFactory.getBean(Address.class);
        Address bean2 = beanFactory.getBean(Address.class);
        Assertions.assertSame(bean1, bean2);
    }
}