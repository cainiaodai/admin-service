package org.demo.admin.dto.request.user;

/**
 * 重置用户密码的DTO(Data Transfer Object，数据传输对象)，用于将请求数据反序列化处理</br>
 * Params:</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;id : 要操作的 用户id</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;password : 新密码</br>
 * 请求示例:</br>
 * {</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"id" : 3,</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"password" : "123456"</br>
 * }</br>
 */
public class ResetPasswordDTO {
    private Long id;
    private String password;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
