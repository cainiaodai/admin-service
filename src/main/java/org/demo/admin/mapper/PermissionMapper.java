package org.demo.admin.mapper;

import org.demo.admin.entity.Permissions;

import java.util.List;

public interface PermissionMapper {

    /**
     * 通过 username 查询该用户的RBAC权限编码
     * @param username 要查询的用户名
     * @return 返回一个String[]数字，包含了该用户的权限列表
     */
    List<String> queryCodeByUsername(String username);
    /**
     * 通过 username 查询该用户的RBAC权限编码
     * @param groupname 要查询的组名
     * @return 返回一个String[]数字，包含了该用户组的权限列表
     */
    List<String> queryCodeByGroupname(String groupname);

    /**
     * 通过 userId 查询该用户的RBAC权限编码
     * @param userId
     * @return
     */
    List<String> queryCodeByUserId(Long userId);


    /**
     * 通过 groupId 查询该用户的RBAC权限编码
     * @param groupId
     * @return
     */
    List<String> queryCodeByGroupId(Long groupId);

    /**
     * 通过 用户组名 查询该用户组是否有权限
     * @param groupname 要查询的用户组名称
     * @return true 存在，false 不存在
     */
    boolean existByGroupname(String groupname);

    /**
     * 通过 用户名 查询该用户是否有权限
     * @param username 要查询的用户名
     * @return true 存在，false 不存在
     */
    boolean existByUsername(String username);

    /**
     * 查询 所有 权限列表
     */
    public List<Permissions> queryPermissionsList();

    /**
     * 通过权限id查询权限名称
     * @param permissionId 权限Id
     */
    String queryNameById(Integer permissionId);
}
