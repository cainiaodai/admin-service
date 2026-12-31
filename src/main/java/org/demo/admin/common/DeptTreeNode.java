package org.demo.admin.common;


import com.fasterxml.jackson.annotation.JsonInclude;
import org.demo.admin.dto.response.DeptListDTO;
import org.demo.admin.entity.Depts;

import java.util.ArrayList;
import java.util.List;

/**
 * 部门树接口返回对象。
 */
public class DeptTreeNode {

    private Long id;
    private String name;
    private String description;
    private Long parentId;
    private String path;
    private Long level;
    private Long sortOrder;

    // 叶子节点的空 children 不参与 JSON 序列化
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<DeptTreeNode> children = new ArrayList<>();

    public DeptTreeNode() {
    }

    /**
     * 将数据库实体转换为树节点。
     */
    public DeptTreeNode(DeptListDTO dept) {
        this.id = dept.getId();
        this.name = dept.getName();
        this.description = dept.getDescription();
        this.parentId = dept.getParentId();
        this.path = dept.getPath();
        this.level = dept.getLevel();
        this.sortOrder = dept.getSortOrder();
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

    public List<DeptTreeNode> getChildren() {
        return children;
    }

    public void setChildren(List<DeptTreeNode> children) {
        this.children = children;
    }
}