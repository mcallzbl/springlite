package com.mcallzbl.myspring.bean;

public class TestUserController {
    private TestUserService userService;
    
    public TestUserService getUserService() {
        return userService;
    }
    
    public void setUserService(TestUserService userService) {
        this.userService = userService;
    }
} 