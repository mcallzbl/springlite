package com.mcallzbl.myspring.bean;

public class PrototypeBean {
    
    private String name;
    private final long createTime;
    
    public PrototypeBean() {
        this.createTime = System.currentTimeMillis();
        System.out.println("PrototypeBean构造函数，创建时间：" + createTime);
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public long getCreateTime() {
        return createTime;
    }
    
    @Override
    public String toString() {
        return "PrototypeBean{" +
                "name='" + name + '\'' +
                ", createTime=" + createTime +
                '}';
    }
} 