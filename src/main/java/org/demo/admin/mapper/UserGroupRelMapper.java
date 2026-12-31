package org.demo.admin.mapper;

import org.apache.ibatis.annotations.Param;

public interface UserGroupRelMapper {
    /**
     * 通过 userId 判断用户是否已添加用户组中
     * @param userId 待查询的用户
     * @return true 已添加，false 未添加
     */
    boolean existByUserId(Long userId);

    /**
     * 通过 groupId 判断用户组是否有组成员
     * @param groupId 待判断的用户组
     * @return true 表示有，false 表示没有
     */
    boolean existByGroupId(Long groupId);

    /**
     * 添加 userId 所指的用户添加到 groupId 所指的用户组中
     * @param userId 用户id
     * @param groupId 用户组id
     */
    void addGroupMembers(@Param("userId") Long userId, @Param("groupId") Long groupId);

    /**
     * 移除指定用户组中的指定成员
     * @param userId 用户id
     * @param groupId 用户组id
     */
    void removeGroupMember(@Param("userId")Long userId, @Param("groupId") Long groupId);

    /**
     * 通过 userId 移除用户组中指定用户
     * @param userId 要移除的 用户id
     */
    void removeGroupMemberByUserId(Long userId);

}
