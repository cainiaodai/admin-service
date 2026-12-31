package org.demo.admin.dto.request.user;

import java.time.LocalDate;

/**
 * 创建用户的DTO(Data Transfer Object，数据传输对象)，用于将将请求数据反序列化处理</br>
 * Params:</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;username : (必填)用户名</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;password : (必填)密码</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;deptId : (必填)部门 id</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;email : 邮件地址</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;phone : 联系方式</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;realName : 姓名</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;gender : 性别 0-未知，1-男，2-女</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;birthday : 出生日期</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;employeeId : 工号</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;position : 职位</br>
 * 请求示例:</br>
 * {</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"username": "test12",</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"password": "123456",</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"deptId": 3,</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"email": "1016678@qq.com",</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"phone": "18043731011",</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"realName": "tom",</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"gender": "男",</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"birthday": "2021-01-01",</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"employeeId": "test123",</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"position": "test123"</br>
 * }</br>
 */
public class CreateUserDTO {
    /** 用户名 */
    String username;   // (必填)用户名，示例：test12
    String password;   // (必填)密码，示例：123456
    Long deptId;       // (必填)部门Id，示例：3
    String email;      // email，示例：1016678@qq.com
    String phone;      // 联系方式，示例：18043731011
    String realName;   // 姓名，示例：tom
    String gender;     // 性别，示例：0
    LocalDate birthday;// 出生日期，示例：2021-01-01
    String employeeId; // 工号，示例：test123
    String position;   // 职位，示例：test123

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Long getDeptId() {
        return deptId;
    }

    public void setDeptId(Long deptId) {
        this.deptId = deptId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public LocalDate getBirthday() {
        return birthday;
    }

    public void setBirthday(LocalDate birthday) {
        this.birthday = birthday;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }
}

