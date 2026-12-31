package org.demo.admin.entity;

import java.time.LocalDateTime;

public class Groups {
    private Long id;//用户组唯一数字标识
    private String name;//用户组展示名称,全局唯一
    private String code;//用户组编码
    private String description;//用户组用途说明
    private LocalDateTime createdTime;//用户组创建时间
    private LocalDateTime updatedTime;//用户组最后修改时间

    public Groups() {
    }

    public Groups(String name, String code, String description) {
        this.name = name;
        this.code = code;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }

    public LocalDateTime getUpdatedTime() {
        return updatedTime;
    }

    public void setUpdatedTime(LocalDateTime updatedTime) {
        this.updatedTime = updatedTime;
    }
}
