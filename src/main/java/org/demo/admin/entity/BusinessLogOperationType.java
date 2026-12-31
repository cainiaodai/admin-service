package org.demo.admin.entity;

public class BusinessLogOperationType {
    private Long code;//编码，全局唯一
    private Long parentId;//所属资源类型，关联 audit_resource_type.code
    private String name;//操作类型

    public BusinessLogOperationType() {
    }

    public Long getCode() {
        return code;
    }

    public void setCode(Long code) {
        this.code = code;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
