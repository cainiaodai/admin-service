package org.demo.admin.mapper;

import org.apache.ibatis.annotations.Param;
import org.demo.admin.entity.UserDetail;
import org.demo.admin.entity.Users;

import java.time.LocalDateTime;

public interface UsersMapper {
    /**
     * 通过 id 查询用户信息
     * @param userId  要查询用户信息的 userid
     * @return  返回一个Users对象
     */
    Users queryUserById(Long userId);

    /**
     * 通过 username 查询用户信息
     * @param userName 要查询的用户名
     * @return 返回一个 Users 实例
     */
    Users queryUserByUserName(String userName);

    /**
     * 更新指定用户的最近登陆时间
     * @param username 待更新的用户
     * @param lastLoginTime 待修改的时间
     */
    void updateLastLoginTime(@Param("username") String username,@Param("lastLoginTime") LocalDateTime lastLoginTime);

    /**
     * 通过 username 查询 userid
     * @param userName 要查询的 username
     * @return 返回 userid
     */
    Long queryUseridByUsername(String userName);

    /**
     * 通过 userId 查询 username
     * @param userId 要查询的 userId
     * @return 返回 username
     */
    String queryUsernameByUserId(Long userId);

    /**
     * 创建新用户
     *
     * @param newUser 要创建的用户信息，它是一个实体类，对应于 users 表
     */
    void createUser(Users newUser);

    /**
     * 通过 userId 判断用户是否存在
     * @param userId 用户 id
     * @return true 存在, false 不存在
     */
    boolean existByUserId(Long userId);

    /**
     * 通过 userName 判断用户是否存在
     * @param userName 用户名
     * @return true 存在, false 不存在
     */
    boolean existByUserName(String userName);

    /**
     * 通过 userId 删除指定用户组
     * @param userId 要删除的用户 id
     */
    void softDeleteUserByUserId(Long userId);

    /**
     * 通过 userId 将指定用户的状态变更为启用
     * @param userId 待操作的用户 id
     */
    void enableUserByUserId(Long userId);

    /**
     * 通过 userId 将指定用户的状态变更为禁用
     * @param userId 待操作的用户 id
     */
    void disableUserByUserId(Long userId);

    /**
     * 通过 userId 解锁指定的用户
     * @param userId 待操作的用户 id
     */
    void unlockUserByUserId(Long userId);

    /**
     * 通过 userId 将指定用户的密码进行重置
     * @param userId 用户id
     * @param passwordHash  新密码
     */
    void resetPassword(@Param("userId") Long userId, @Param("passwordHash") String passwordHash);

    /**
     * 通过 userId 更新用户详情
     * @param userId 要更新的用户 id
     * @param user  要更新的用户信息
     */
    void updateUserDetail(@Param("userId") Long userId,@Param("user") Users user);

    /**
     * 通过用户ID查询用户详情
     * @param userId 要查询的用户名
     * @return 用户详情信息
     */
    UserDetail queryUserDetailByUserId(Long userId);

    /**
     * 通过用户名查询当前用户连续登陆失败次数
     */
    Integer queryFailedLoginCount(String username);

    /**
     * 通过用户名，给指定用户的锁定次数+1
     */
    void addFailedLoginCountByUsername(String username);

    /**
     * 通过用户名，锁定指定用户
     */
    void  lockUserByUsername(@Param("username") String username,@Param("lockoutDurationMin") Integer lockoutDurationMin);

    /**
     * 判断用户锁定是否已到期
     * @param username 用户名
     * @return true=已到期（或从未锁定），false=仍在锁定期
     */
    boolean isLockExpiredByUsername(@Param("username") String username);

    /**
     * 通过 userID 判断账户是否已锁定
     * @return true 锁定，false 未锁定
     */
    boolean isLocked(Long userId);

    /**
     * 通过 userID 判断账户是否已禁用
     * @return true 禁用，false 未禁用
     */
    boolean isDisabled(Long userId);

    /**
     * 通过 userId 移除该用户的所有权限
     */
    void removePermissionByUserid(Long userId);

    /**
     * 通过 userId 给指定用户添加权限
     * @param userId 用户id
     * @param permissionId 要添加的权限ID
     */
    void addPermissionByUserid(@Param("userId") Long userId,@Param("permissionId") Integer permissionId);
}
