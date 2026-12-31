package org.demo.admin.mapper;

import org.apache.ibatis.annotations.Param;

public interface UserDeptRelMapper {
    /**
     * 创建用户与部门关联数据
     * @param userId 用户 id
     * @param deptId 部门 id
     * @return 创建成功，返回受影响的行数
     */
    int addUser(@Param("userId") Long userId, @Param("deptId") Long deptId);

    /**
     * 通过 userId 移除部门中指定用户
     * @param userId 要移除的用户 id
     */
    void removeUser(@Param("userId") Long userId);

    /**
     * 更新 userId 所指用户的所在部门
     * @param userId 要更新的用户id
     * @param deptId 新部门id
     */
    void updateUser(@Param("userId") Long userId,@Param("deptId") Long deptId);
}
