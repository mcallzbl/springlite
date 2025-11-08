package com.mcallzbl.myspring.beans;

public class TestUserServiceWithConstructor {
    private final TestUserDao userDao;

    public TestUserServiceWithConstructor() {
        this.userDao = null;
    }

    public TestUserServiceWithConstructor(TestUserDao userDao) {
        this.userDao = userDao;
    }

    public TestUserDao getUserDao() {
        return userDao;
    }
} 