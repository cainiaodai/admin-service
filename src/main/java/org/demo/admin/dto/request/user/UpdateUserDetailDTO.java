package org.demo.admin.dto.request.user;

import java.time.LocalDate;

/**
 * 更新用户详情的DTO(Data Transfer Object，数据传输对象)，用于将请求数据反序列化处理</br>
 * Params:</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;id : 要解锁的 用户id</br>
 * 请求示例:</br>
 * {</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"id": 待操作的用户id,</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"email": email地址,</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"phone": 联系方式,</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"realName": 用户姓名,</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"gender": 性别,</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"birthday": 出生日期,</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"employeeId": 工号,</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"position": 职位,</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"deptId": 部门Id,</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"deptName": 部门名称</br>
 }</br>
 */
public class UpdateUserDetailDTO {
    private Long id;
    private String email;
    private String phone;
    private String realName;
    private String gender;
    private LocalDate birthday;
    private String employeeId;
    private String position;
    private Long deptId;
    private String deptName;

    public String getDeptName() {
        return deptName;
    }

    public void setDeptName(String deptName) {
        this.deptName = deptName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Long getDeptId() {
        return deptId;
    }

    public void setDeptId(Long deptId) {
        this.deptId = deptId;
    }
}