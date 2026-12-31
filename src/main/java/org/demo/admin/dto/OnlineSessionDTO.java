package org.demo.admin.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.servlet.http.HttpSession;

import java.time.LocalDateTime;

public class OnlineSessionDTO {
    private String username;
    private String realName;
    private String deptName;
    private String email;
    private String phone;
    private String loginType;
    private LocalDateTime loginTime;

    /**  transient：该字段仅内存态使用，接口返回时被 Jackson 忽略  */
    @JsonIgnore
    private transient HttpSession session;

    public OnlineSessionDTO() {
    }

    public OnlineSessionDTO(String username, String realName, String deptName, String email, String phone, String loginType, LocalDateTime loginTime, HttpSession session) {
        this.username = username;
        this.realName = realName;
        this.deptName = deptName;
        this.email = email;
        this.phone = phone;
        this.loginType = loginType;
        this.loginTime = loginTime;
        this.session = session;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getDeptName() {
        return deptName;
    }

    public void setDeptName(String deptName) {
        this.deptName = deptName;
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

    public String getLoginType() {
        return loginType;
    }

    public void setLoginType(String loginType) {
        this.loginType = loginType;
    }

    public LocalDateTime getLoginTime() {
        return loginTime;
    }

    public void setLoginTime(LocalDateTime loginTime) {
        this.loginTime = loginTime;
    }

    public HttpSession getSession() {
        return session;
    }

    public void setSession(HttpSession session) {
        this.session = session;
    }
}