package org.demo.admin.entity;

public class BusinessLogResourceType {
    private Long code;//编码，全局唯一
    private String name;//资源类型（一级分类）

    public BusinessLogResourceType() {
    }

    public Long getCode() {
        return code;
    }

    public void setCode(Long code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
