package org.demo.admin.dto.request.group;

/**
 * 创建用户组的DTO(Data Transfer Object，数据传输对象)，用于将请求数据反序列化处理</br>
 * params:</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;name: 用户组名称</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;description : 用户组描述</br>
 * 请求示例:</br>
 * {</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"name": "test1",</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"description": "123"</br>
 * }</br>
 */
public class CreateGroupDTO {
    private String name;
    private String description;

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
