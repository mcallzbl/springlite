package com.mcallzbl.springlite.beans;

public interface UserDao {

    /**
     * 根据用户名查询用户信息
     *
     * @param userName 用户名
     * @return 用户信息
     */
    String queryUserName(String userName);
} 