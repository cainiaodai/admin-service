package org.demo.admin.entity;

import org.demo.admin.dto.GlobalSettingDTO;

import java.time.LocalDateTime;

public class GlobalSetting {
    private Long id;//主键（固定值 1，全局仅一条数据）
    private Integer expirationDays;//密码有效期（天），到期后强制修改密码
    private Integer historyReuseCount;//历史密码禁止重复次数（0 表示不限制）
    private Integer maxLoginAttempts;//连续登录失败锁定次数
    private Integer lockoutDurationMin;//账户锁定时长（分钟，0 表示永久锁定）
    private Integer sessionTimeoutMin;//会话超时时间（分钟）
    private String passwordRegex;//密码复杂度正则表达式
    private LocalDateTime createTime;//创建时间
    private LocalDateTime updateTime;//更新时间

    public GlobalSetting() {
    }

    public GlobalSetting(GlobalSettingDTO globalSetting) {
        this.expirationDays = globalSetting.getExpirationDays();
        this.historyReuseCount = globalSetting.getHistoryReuseCount();
        this.maxLoginAttempts = globalSetting.getMaxLoginAttempts();
        this.lockoutDurationMin = globalSetting.getLockoutDurationMin();
        this.sessionTimeoutMin = globalSetting.getSessionTimeoutMin();
        this.passwordRegex = globalSetting.getPasswordRegex();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getExpirationDays() {
        return expirationDays;
    }

    public void setExpirationDays(Integer expirationDays) {
        this.expirationDays = expirationDays;
    }

    public Integer getHistoryReuseCount() {
        return historyReuseCount;
    }

    public void setHistoryReuseCount(Integer historyReuseCount) {
        this.historyReuseCount = historyReuseCount;
    }

    public Integer getMaxLoginAttempts() {
        return maxLoginAttempts;
    }

    public void setMaxLoginAttempts(Integer maxLoginAttempts) {
        this.maxLoginAttempts = maxLoginAttempts;
    }

    public Integer getLockoutDurationMin() {
        return lockoutDurationMin;
    }

    public void setLockoutDurationMin(Integer lockoutDurationMin) {
        this.lockoutDurationMin = lockoutDurationMin;
    }

    public Integer getSessionTimeoutMin() {
        return sessionTimeoutMin;
    }

    public void setSessionTimeoutMin(Integer sessionTimeoutMin) {
        this.sessionTimeoutMin = sessionTimeoutMin;
    }

    public String getPasswordRegex() {
        return passwordRegex;
    }

    public void setPasswordRegex(String passwordRegex) {
        this.passwordRegex = passwordRegex;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
}
