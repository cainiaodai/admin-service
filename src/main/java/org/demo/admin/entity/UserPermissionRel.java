package org.demo.admin.entity;

import java.time.LocalDateTime;

public class UserPermissionRel {
    private Long id;//关联记录的唯一标识
    private Long userId;//被授权的用户标识
    private Long permissionId;//直接授予的权限标识
    private LocalDateTime createdTime;//授权操作时间

    public UserPermissionRel() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getPermissionId() {
        return permissionId;
    }

    public void setPermissionId(Long permissionId) {
        this.permissionId = permissionId;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }
}