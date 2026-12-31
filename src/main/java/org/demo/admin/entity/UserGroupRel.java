package org.demo.admin.entity;

public class UserGroupRel {
    private Long id;//关联记录的唯一标识
    private Long userId;//关联用户，一个用户仅属一个用户组
    private Long groupId;//关联用户组
    private Long createdTime;//关联建立时间（即入组时间）
    private Long updatedTime;//关联最后更新时间（软删除时间即为移出组时间）

    public UserGroupRel() {
    }

    public UserGroupRel(Long userId, Long groupId) {
        this.userId = userId;
        this.groupId = groupId;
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

    public Long getGroupId() {
        return groupId;
    }

    public void setGroupId(Long groupId) {
        this.groupId = groupId;
    }

    public Long getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(Long createdTime) {
        this.createdTime = createdTime;
    }

    public Long getUpdatedTime() {
        return updatedTime;
    }

    public void setUpdatedTime(Long updatedTime) {
        this.updatedTime = updatedTime;
    }
}
