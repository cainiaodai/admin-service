package org.demo.admin.dto.request.dept;

/**
 * 创建部门的DTO(Data Transfer Object，数据传输对象)，用于将请求数据反序列化处理</br>
 * Params:</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;name : 部门名称</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;description : 部门描述</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;parentId : 父部门Id</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;level : 层级</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;sortOrder : 同层级排序</br>
 * 请求示例:</br>
 * {</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"name": "Sales",</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"description": "销售部",</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"parentId": "1",</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"level": "2",</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"sortOrder": "4"</br>
 * }</br>
 */
public class CreateDeptDTO {
    private String name;
    private String description;
    private Long parentId;
    private String parentName;
    private Long level;
    private Long sortOrder;

    public String getParentName() {
        return parentName;
    }

    public void setParentName(String parentName) {
        this.parentName = parentName;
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
}
