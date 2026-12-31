package org.demo.admin.dto.request.dept;

/**
 * 更新部门信息的DTO(Data Transfer Object，数据传输对象)，用于将请求数据反序列化处理</br>
 * Params:</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;id : 要修改的部门id</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;name : 新部门名称</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;description : 新部门描述</br>
 * 请求示例:</br>
 * {</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"id" : 3,</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"name" : "FIN",</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"description" : "财务部"</br>
 * }</br>
 */
public class UpdateDeptDTO {
    private Long id;
    private String name;
    private String description;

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
}
