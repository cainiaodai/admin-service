package org.demo.admin.dto.request.group;

/**
 * 删除用户组的DTO(Data Transfer Object，数据传输对象)，用于将请求数据反序列化处理</br>
 * params:</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;id: 用户组id</br>
 * 请求示例:</br>
 * {</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"id": 4</br>
 * }</br>
 */
public class DeleteGroupDTO {
    private Long id;
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
