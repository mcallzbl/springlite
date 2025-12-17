package com.mcallzbl.springlite.demo.service;

import com.mcallzbl.springlite.demo.repository.UserRepository;

/**
 * @author mcallzbl
 * @version 1.0
 * @since 2025/12/15
 */
public class UserService {
    private UserRepository userRepository;

    // 提供 setter 供 XML 注入
    public void setUserRepository(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void doSomething() {
        System.out.println("UserService 开始调用");
        userRepository.printInfo();
    }
}