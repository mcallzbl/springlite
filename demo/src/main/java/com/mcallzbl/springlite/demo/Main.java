package com.mcallzbl.springlite.demo;


import com.mcallzbl.springlite.context.ApplicationContext;
import com.mcallzbl.springlite.context.support.ClassPathXmlApplicationContext;
import com.mcallzbl.springlite.demo.service.UserService;

public class Main {
    static void main() {
        ApplicationContext context = new ClassPathXmlApplicationContext("classpath:beans.xml");
        UserService userService = (UserService) context.getBean("userService");
        userService.doSomething();
    }
}
