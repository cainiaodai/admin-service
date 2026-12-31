package org.demo.admin.entity;

import java.time.LocalDateTime;

public class PasswordPolicy {
    private Long id;//策略的唯一数字标识
    private Long minLength;//密码最小长度
    private Long maxLength;//密码最大长度
    private Long requireUppercase;//是否强制要求大写字母
    private Long requireLowercase;//是否强制要求小写字母
    private Long requireDigit;//是否强制要求数字
    private Long requireSpecial;//是否强制要求特殊字符
    private Long expirationDays;//密码有效期（天）
    private Long historyReuseCount;//禁止与最近 N 次历史密码重复
    private Long maxLoginAttempts;//连续登录失败N次后锁定账户
    private Long lockoutDurationMin;//账户锁定时长（分钟），0表示永久锁定需管理员解锁
    private LocalDateTime createdTime;//策略创建时间
    private LocalDateTime updatedTime;//策略最后修改时间

    public PasswordPolicy() {
    }

    public PasswordPolicy(Long minLength, Long maxLength, Long requireUppercase, Long requireLowercase, Long requireDigit, Long requireSpecial, Long expirationDays, Long historyReuseCount, Long maxLoginAttempts, Long lockoutDurationMin) {
        this.minLength = minLength;
        this.maxLength = maxLength;
        this.requireUppercase = requireUppercase;
        this.requireLowercase = requireLowercase;
        this.requireDigit = requireDigit;
        this.requireSpecial = requireSpecial;
        this.expirationDays = expirationDays;
        this.historyReuseCount = historyReuseCount;
        this.maxLoginAttempts = maxLoginAttempts;
        this.lockoutDurationMin = lockoutDurationMin;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getMinLength() {
        return minLength;
    }

    public void setMinLength(Long minLength) {
        this.minLength = minLength;
    }

    public Long getMaxLength() {
        return maxLength;
    }

    public void setMaxLength(Long maxLength) {
        this.maxLength = maxLength;
    }

    public Long getRequireUppercase() {
        return requireUppercase;
    }

    public void setRequireUppercase(Long requireUppercase) {
        this.requireUppercase = requireUppercase;
    }

    public Long getRequireLowercase() {
        return requireLowercase;
    }

    public void setRequireLowercase(Long requireLowercase) {
        this.requireLowercase = requireLowercase;
    }

    public Long getRequireDigit() {
        return requireDigit;
    }

    public void setRequireDigit(Long requireDigit) {
        this.requireDigit = requireDigit;
    }

    public Long getRequireSpecial() {
        return requireSpecial;
    }

    public void setRequireSpecial(Long requireSpecial) {
        this.requireSpecial = requireSpecial;
    }

    public Long getExpirationDays() {
        return expirationDays;
    }

    public void setExpirationDays(Long expirationDays) {
        this.expirationDays = expirationDays;
    }

    public Long getHistoryReuseCount() {
        return historyReuseCount;
    }

    public void setHistoryReuseCount(Long historyReuseCount) {
        this.historyReuseCount = historyReuseCount;
    }

    public Long getMaxLoginAttempts() {
        return maxLoginAttempts;
    }

    public void setMaxLoginAttempts(Long maxLoginAttempts) {
        this.maxLoginAttempts = maxLoginAttempts;
    }

    public Long getLockoutDurationMin() {
        return lockoutDurationMin;
    }

    public void setLockoutDurationMin(Long lockoutDurationMin) {
        this.lockoutDurationMin = lockoutDurationMin;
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
