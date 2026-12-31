package org.demo.admin.mapper.list;

import org.demo.admin.dto.response.UserListDTO;

import java.util.List;

public interface UserListMapper {
    /**
     * 获取所有用户的列表信息
     * @return 返回List结果集
     */
    public List<UserListDTO> queryUserList();

    /**
     * 获取所有未加组的用户列表信息
     * @return 返回List结果集
     */
    public List<UserListDTO> queryUsersNotInGroup();

    /**
     * 查询组内成员
     * @return 返回List结果集
     */
    public List<UserListDTO> queryInsideGroupMember();

    /**
     * 查询所有用户简述，不包括 root 用户
     * @return
     */
    public List<UserListDTO> queryBriefUserList();

    /**
     * 查询所有用户简述，包括 root 用户
     * @return
     */
    public List<UserListDTO> queryBriefUserListWithSuperAdmin();
}
