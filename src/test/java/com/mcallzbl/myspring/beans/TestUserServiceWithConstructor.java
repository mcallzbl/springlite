package com.mcallzbl.myspring.beans;

public record TestUserServiceWithConstructor(TestUserDao userDao) {
    public TestUserServiceWithConstructor() {
        this(null);
    }

}