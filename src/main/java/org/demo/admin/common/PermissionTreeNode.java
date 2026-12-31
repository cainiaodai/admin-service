package org.demo.admin.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.demo.admin.enums.PermissionTypeEnum;

import java.util.ArrayList;
import java.util.List;

public class PermissionTreeNode {
    private Long id;
    private String name;
    private String description;
    private String code;
    private PermissionTypeEnum type;
    private Long parentId;
    private Long level;
    private Long sortOrder;
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<PermissionTreeNode> children = new ArrayList<>();

    public PermissionTreeNode() {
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

    public List<PermissionTreeNode> getChildren() {
        return children;
    }

    public void setChildren(List<PermissionTreeNode> children) {
        this.children = children;
    }

    public void addChild(PermissionTreeNode child) {
        this.children.add(child);
    }
}