package org.demo.admin.dto.request.group;

/**
 * 更新用户组信息的DTO(Data Transfer Object，数据传输对象)，用于将请求数据反序列化处理</br>
 * params:</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;id: 用户id</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;name : 用户组名称</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;description : 描述</br>
 * 请求示例:</br>
 * {</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"id": 2,</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"name": "5",</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"description": "12"</br>
 * }</br>
 */
public class UpdateGroupDTO {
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

