package org.demo.admin.entity;

import org.demo.admin.enums.PermissionTypeEnum;

import java.time.LocalDateTime;

public class Permissions {
    private Long id;//权限的唯一数字标识
    private String name;//权限展示名称
    private String description;//权限描述
    private String code;//权限编码，全局唯一
    private PermissionTypeEnum type;//1-MENU、2-API
    private Long parentId;//父权限标识，自关联实现无限级权限树
    private Long level;//权限节点深度，根节点为 1
    private Long sortOrder;//同层级展示排序
    private LocalDateTime createdTime;//权限创建时间
    private LocalDateTime updatedTime;//权限最后修改时间

    public Permissions() {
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public PermissionTypeEnum getType() {
        return type;
    }

    public void setType(PermissionTypeEnum type) {
        this.type = type;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public Long getLevel() {
        return level;
    }

    public void setLevel(Long level) {
        this.level = level;
    }

    public Long getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Long sortOrder) {
        this.sortOrder = sortOrder;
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
