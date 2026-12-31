package org.demo.admin.dto.request.user;

/**
 * 修改用户状态为禁用的DTO(Data Transfer Object，数据传输对象)，用于将请求数据反序列化处理</br>
 * Params:</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;id : 要禁用的 用户id</br>
 * 请求示例:</br>
 * {</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"id" : 3,</br>
 * }</br>
 */
public class DisableUserDTO {
    private Long id;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
