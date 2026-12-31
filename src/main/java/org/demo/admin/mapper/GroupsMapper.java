package org.demo.admin.mapper;

import org.apache.ibatis.annotations.Param;
import org.demo.admin.entity.Groups;

public interface GroupsMapper {
    /**
     * 通过组名称判断用户组是否已存在
     * @param groupName 要判断的组名
     * @return true 存在，false 不存在
     */
    boolean existByGroupName(String groupName);

    /**
     * 创建用户组
     * @param groupName 用户组名称
     * @param groupDesc 用户组描述
     */
    void createGroup(@Param("groupName") String groupName, @Param("groupDesc") String groupDesc);

    /**
     * 通过 组id 删除指定用户组
     * @param groupId 要删除的用户组 id
     */
    void deleteGroupByGroupId(Long groupId);

    /**
     * 通过组id判断用户组是否存在
     * @param groupId 要判断的组id
     * @return true 存在，false 不存在
     */
    boolean existByGroupId(Long groupId);

    /**
     * 修改用户组信息
     * @param groupId 组id
     * @param groupName 待修改的组名
     * @param groupDesc 待修改的组描述
     */
    void updateGroup(@Param("groupId") Long groupId,@Param("groupName") String groupName,@Param("groupDesc") String groupDesc);

    /**
     * 通过用户名查询该用户所在的用户组
     * @param username 要查询的用户名
     * @return 该用户所在的组。
     */
    String queryGroupNameByUsername(String username);

    /**
     * 通过 groupId 移除该用户的所有权限
     */
    void removePermissionByGroupid(Long groupId);

    /**
     * 通过 groupId 给指定用户添加权限
     * @param groupId 用户id
     * @param permissionId 要添加的权限ID
     */
    void addPermissionByGroupid(@Param("groupId") Long groupId,@Param("permissionId") Integer permissionId);

    /**
     * 通过 组id 查询 用户组名称
     * @param groupId 组id
     * @return 用户组名称
     */
    String queryNameById(Long groupId);

    /**
     * 通过 组id 查询 组信息
     */
    Groups queryGroupById(Long groupId);
}
