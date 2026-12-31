package org.demo.admin.entity;

import java.time.LocalDateTime;

public class UserDeptRel {
    private Long id;//关联记录的唯一标识
    private Long userId;//关联用户，唯一约束确保一个用户仅属一个部门
    private Long deptId;//关联部门
    private LocalDateTime createdTime;//关联建立时间
    private LocalDateTime updatedTime;//关联最后更新时间

    public UserDeptRel() {
    }

    /**
     * 该方法用于将用户 id 与部门 id 进行关联
     * @param userId 用户 id
     * @param deptId 部门 id
     */
    public UserDeptRel(Long userId, Long deptId) {
        this.userId = userId;
        this.deptId = deptId;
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

    public Long getDeptId() {
        return deptId;
    }

    public void setDeptId(Long deptId) {
        this.deptId = deptId;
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
