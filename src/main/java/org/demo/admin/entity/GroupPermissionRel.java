package org.demo.admin.entity;

import java.time.LocalDateTime;

public class GroupPermissionRel {
    private Long id;//关联记录的唯一标识
    private Long groupId;//被授权的用户组标识
    private Long permissionId;//授予的权限标识
    private LocalDateTime createdTime;//授权操作时间

    public GroupPermissionRel() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getGroupId() {
        return groupId;
    }

    public void setGroupId(Long groupId) {
        this.groupId = groupId;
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

