package org.demo.admin.entity;

import org.demo.admin.enums.UserGenderEnum;
import org.demo.admin.enums.UserRolesEnum;
import org.demo.admin.enums.UserStatusEnum;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Users {
    private Long id;//系统内用户的唯一数字标识
    private String username;//用户登录账号，全局唯一
    private String passwordHash;//用户密码的单向哈希值，算法：bcrypt(cost=12)
    private String avatar;//头像存储地址
    private String email;//用户联系邮箱
    private String phone;//用户手机号
    private UserStatusEnum status;//0-禁用 1-启用 2-锁定
    private UserRolesEnum role;//0-普通用户 1-内置管理员
    private LocalDateTime lastloginTime;//最后登陆时间
    private String language;//偏好语言
    private String realName;//用户真实姓名
    private UserGenderEnum gender;//0-未知 1-男 2-女
    private LocalDate birthday;//出生日期
    private String employeeId;//企业工号
    private String position;//职务
    private Integer failedLoginCount;//连续登陆失败次数
    private LocalDateTime lockDeadline; //锁定截至时间
    private LocalDateTime lastFailTime; // 最近一次登陆失败时间
    private LocalDateTime createdTime;//记录账户创建时间
    private LocalDateTime updatedTime;//记录账户最后修改时间

    public Users() {}

    /**
     * 该构造方法用于创建用户
     * @param username 用户名
     * @param passwordHash 密码，Hash 值
     * @param email 用户 email 地址
     * @param phone 用户联系方式
     * @param status 用户状态
     * @param realName 用户姓名
     * @param gender 用户性别
     * @param birthday 用户出生日期
     * @param employeeId 用户工号
     * @param position 用户职位
     */
    public Users(String username, String passwordHash, String email, String phone, UserStatusEnum status, String realName, UserGenderEnum gender, LocalDate birthday, String employeeId, String position) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.phone = phone;
        this.status = status;
        this.role = UserRolesEnum.NORMALUSER;
        this.lastloginTime = null;
        this.language = null;
        this.realName = realName;
        this.gender = gender;
        this.birthday = birthday;
        this.employeeId = employeeId;
        this.position = position;
    }

    public Integer getFailedLoginCount() {
        return failedLoginCount;
    }

    public void setFailedLoginCount(Integer failedLoginCount) {
        this.failedLoginCount = failedLoginCount;
    }

    public LocalDateTime getLockDeadline() {
        return lockDeadline;
    }

    public void setLockDeadline(LocalDateTime lockDeadline) {
        this.lockDeadline = lockDeadline;
    }

    public LocalDateTime getLastFailTime() {
        return lastFailTime;
    }

    public void setLastFailTime(LocalDateTime lastFailTime) {
        this.lastFailTime = lastFailTime;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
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

    public UserStatusEnum getStatus() {
        return status;
    }

    public void setStatus(UserStatusEnum status) {
        this.status = status;
    }

    public UserRolesEnum getRole() {
        return role;
    }

    public void setRole(UserRolesEnum role) {
        this.role = role;
    }

    public LocalDateTime getLastloginTime() {
        return lastloginTime;
    }

    public void setLastloginTime(LocalDateTime lastloginTime) {
        this.lastloginTime = lastloginTime;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public UserGenderEnum getGender() {
        return gender;
    }

    public void setGender(UserGenderEnum gender) {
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

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }

    public LocalDateTime getUpdatedTime() {
        return updatedTime;
    }

    public void setUpdatedTime(LocalDateTime updatedTime) {
        this.updatedTime = updatedTime;
    }
}
