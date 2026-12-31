package org.demo.admin.entity;

import java.time.LocalDateTime;

public class Depts {
    private Long id;//部门的唯一数字标识
    private String name;//部门展示名称
    private String description;//部门描述
    private Long parentId;//父部门 id，自关联实现无限级树形，根节点为 NULL
    private String path;//物化路径，由 id 组成，如 /1/3/7/，用于高效查询子孙/祖先
    private Long level;//当前节点深度，根节点为 1
    private Long sortOrder;//同层级排序序号
    private LocalDateTime createdTime;//部门创建时间
    private LocalDateTime updatedTime;//部门最后修改时间

    public Depts() {
    }

    /**
     * 该方法用于创建部门
     * @param name 部门名称
     * @param description 部门描述
     * @param parentId 父部门 id
     * @param level 部门层级
     * @param sortOrder 部门同层级排序
     */
    public Depts(String name, String description, Long parentId, Long level, Long sortOrder) {
        this.name = name;
        this.description = description;
        this.parentId = parentId;
        this.level = level;
        this.sortOrder = sortOrder;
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

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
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
