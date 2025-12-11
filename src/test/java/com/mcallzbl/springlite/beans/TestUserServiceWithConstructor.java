package com.mcallzbl.springlite.beans;

public record TestUserServiceWithConstructor(TestUserDao userDao) {
    public TestUserServiceWithConstructor() {
        this(null);
    }

}