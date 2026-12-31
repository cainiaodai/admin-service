package org.demo.admin.service;

import jakarta.servlet.http.HttpSession;
import org.apache.ibatis.exceptions.PersistenceException;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.demo.admin.common.PasswordUtil;
import org.demo.admin.dto.request.permission.UpdateUserPermissionDTO;
import org.demo.admin.dto.request.user.TickOnlineUserDTO;
import org.demo.admin.dto.OnlineSessionDTO;
import org.demo.admin.dto.request.permission.QueryUserPermissionDTO;
import org.demo.admin.dto.request.user.*;
import org.demo.admin.entity.BusinessLogs;
import org.demo.admin.entity.UserDetail;
import org.demo.admin.dto.response.UserListDTO;
import org.demo.admin.entity.Users;
import org.demo.admin.enums.*;
import org.demo.admin.exception.BusinessException;
import org.demo.admin.mapper.*;
import org.demo.admin.mapper.list.UserListMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 该类的作用是所有用户操作都在该类中。</br>
 * 包括:</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;创建用户</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;修改用户信息</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;删除用户</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;启用用户</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;禁用用户</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;解锁用户</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;重置用户密码</br>
 */
public class UserService {
    /** root 账户 Id */
    private static final Long rootId = 1L;
    /** root 账户名称 */
    private static final String rootName = "root";
    /** mybatis 的 sqlSessionFactory 实例 */
    private final SqlSessionFactory sqlSessionFactory;
    /** 存储在线用户的 Map 集合实例 */
    private Map<String, OnlineSessionDTO> onlineUsers;
    /** 记录系统日志的 logback 实例 */
    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    /**
     * 用于初始化 UserService，如果是 创建用户、删除用户、更新用户详情、启用用户、禁用用户、解锁用户、重置用户密码、获取用户列表、查询用户列表、获取用户详情 请使用该构造方法
     * @param sqlSessionFactory mybatis 的 SqlSessionFactory 实例
     */
    public UserService(SqlSessionFactory sqlSessionFactory) {
        this.sqlSessionFactory = sqlSessionFactory;
    }

    /**
     * 用于初始化 UserService，如果是 获取在线用户列表、强退在线用户，请使用该构造方法
     * @param sqlSessionFactory mybatis 的 SqlSessionFactory 实例
     * @param onlineUsers 在线用户列表，可以通过 ServletContent.getAttribute("onlineUsers") 获取
     */
    public UserService(SqlSessionFactory sqlSessionFactory, Map<String, OnlineSessionDTO> onlineUsers) {
        this.sqlSessionFactory = sqlSessionFactory;
        this.onlineUsers = onlineUsers;
    }

    /**
     * 创建用户</br>
     * API 接口: /api/v1/user/create
     * @param session HttpSession实例，可以通过 req.getSession(false) 获取，用于获取当前 Session 中的 userId、userName、realName 数据
     * @param requestData 包含请求数据的 CreateUserDTO 实例
     * @throws  BusinessException 抛出 请求参数错误、用户已存在、部门不存在 业务异常，可以通过 getCode()、getMessage() 获取异常信息
     * @throws  PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public void createUser(HttpSession session,CreateUserDTO requestData) throws BusinessException,PersistenceException{
        BusinessLogs businessLogs = new BusinessLogs();

        // 记录业务日志
        businessLogs.setUserId((Long)session.getAttribute("userId"));
        businessLogs.setUsername((String)session.getAttribute("userName"));
        businessLogs.setRealName((String)session.getAttribute("realName"));
        businessLogs.setFunctionModuleCode(BusinessLogFunctionModuleEnum.ORG_MANAGER);
        businessLogs.setResourceTypeCode(BusinessLogResourceTypeEnum.USER_OPERATION);
        businessLogs.setOperationTypeCode(BusinessLogOperationTypeEnum.CREATE_USER);

        log.info("操作人: {}, 操作内容: 创建用户，待创建用户信息：{ username: {}, deptId: {}, email: {}, phone: {}, " +
                "realName: {}, gender: {}, birthday: {}, employeeId: {}, position: {}}", businessLogs.getUsername(),
                requestData.getUsername(), requestData.getDeptId(), requestData.getEmail(), requestData.getPhone(),
                requestData.getRealName(), requestData.getGender(), requestData.getBirthday(), requestData.getEmployeeId(),
                requestData.getPosition());

        // 判断是否缺少必填参数
        if (requestData.getUsername() == null || requestData.getUsername().isEmpty() ||
                requestData.getRealName() == null || requestData.getRealName().isEmpty() ||
                requestData.getPassword() == null || requestData.getPassword().isEmpty() ||
                requestData.getDeptId() == null) {
            log.warn("操作人: {}, 操作内容: 创建用户，操作结果: 失败，原因: 缺少必填参数", businessLogs.getUsername());
            throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
        }

        try(SqlSession sqlSession = sqlSessionFactory.openSession()){
            try {
                UsersMapper usersMapper = sqlSession.getMapper(UsersMapper.class);
                DeptsMapper deptsMapper = sqlSession.getMapper(DeptsMapper.class);
                UsersMapper createUser = sqlSession.getMapper(UsersMapper.class);

                // 记录业务日志
                businessLogs.setOperationDetail("用户名: " + requestData.getUsername() +
                        " ,部门: " + deptsMapper.queryDeptNameByDeptId(requestData.getDeptId()) +
                        " ,Email: " + requestData.getEmail() +
                        " ,Phone: " + requestData.getPhone() +
                        " ,姓名: " + requestData.getRealName() +
                        " ,性别: " + UserGenderEnum.fromDescription(requestData.getGender()).getDescription()+
                        " ,出生日期:" + requestData.getBirthday() +
                        " ,工号: " + requestData.getEmployeeId() +
                        " ,职位: " + requestData.getPosition());

                // 判断待创建用户是否存在
                if( usersMapper.existByUserName(requestData.getUsername()) ) {
                    // 记录系统日志
                    log.warn("操作人: {}, 操作内容: 创建用户，操作结果: 失败，原因: 待创建用户已存在", businessLogs.getUsername());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.USER_EXIST);
                }

                // 判断待创建用户所关联的部门是否存在
                if ( !deptsMapper.existByDeptId(requestData.getDeptId()) ) {
                    // 记录系统日志
                    log.warn("操作人: {}, 操作内容: 创建用户，操作结果: 失败，原因: 所关联部门不存在", businessLogs.getUsername());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.DEPT_NOT_FOUND);
                }

                // 创建用户
                Users user = new Users(requestData.getUsername(), PasswordUtil.hash(requestData.getPassword()),
                        requestData.getEmail(),requestData.getPhone(), UserStatusEnum.DISABLED,requestData.getRealName(),
                        UserGenderEnum.fromDescription(requestData.getGender()),requestData.getBirthday(),
                        requestData.getEmployeeId(),requestData.getPosition());
                createUser.createUser(user);

                // 创建dept关联数据
                UserDeptRelMapper createUserDeptRel = sqlSession.getMapper(UserDeptRelMapper.class);
                createUserDeptRel.addUser(user.getId(),requestData.getDeptId());
                sqlSession.commit();

                // 记录业务日志
                businessLogs.setOperationResult(BusinessLogOperationResultEnum.SUCCESS);
                BusinessLogService.createOperationLog(sqlSessionFactory,businessLogs);


                log.info("操作人: {}, 操作内容: 创建用户, 操作结果: 成功", businessLogs.getUsername());
            }catch (PersistenceException e){
                // 如果有未知异常则抛出
                sqlSession.rollback();
                log.error("操作人: {}, 操作内容: 创建用户, 操作结果: 失败, 原因: ", businessLogs.getUsername(), e);
                throw e;
            }
        }catch (PersistenceException e){
            log.error("数据库错误, 原因: ", e);
            throw  e;
        }
    }

    /**
     * 删除用户</br>
     * API 接口: /api/v1/user/delete</br>
     * @param requestData 包含请求数据的 DeleteUserDTO 实例
     * @throws BusinessException 抛出 请求参数错误、用户不存在、用户处于启用状态 业务异常，可以通过 getCode()、getMessage() 获取异常信息
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public void deleteUser(HttpSession session, DeleteUserDTO requestData) throws BusinessException, PersistenceException{
        BusinessLogs businessLogs = new BusinessLogs();

        // 记录业务日志
        businessLogs.setUserId((Long)session.getAttribute("userId"));
        businessLogs.setUsername((String)session.getAttribute("userName"));
        businessLogs.setRealName((String)session.getAttribute("realName"));
        businessLogs.setFunctionModuleCode(BusinessLogFunctionModuleEnum.ORG_MANAGER);
        businessLogs.setResourceTypeCode(BusinessLogResourceTypeEnum.USER_OPERATION);
        businessLogs.setOperationTypeCode(BusinessLogOperationTypeEnum.DELETE_USER);

        // 判断是否缺少必须参数
        if (requestData.getId() == null ) {
            log.warn("操作人: {}, 操作内容: 删除账户, 待删除账户: {}, 操作结果: 失败， 原因: 缺少必填参数", businessLogs.getUsername(), requestData.getId());
            throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
        }

        try(SqlSession sqlSession=sqlSessionFactory.openSession()) {
            try {
                UsersMapper usersMapper = sqlSession.getMapper(UsersMapper.class);
                UserGroupRelMapper userGroupRelMapper = sqlSession.getMapper(UserGroupRelMapper.class);
                UserDeptRelMapper userDeptRelMapper = sqlSession.getMapper(UserDeptRelMapper.class);

                // 判断待删除的用户是否存在
                if ( !usersMapper.existByUserId(requestData.getId()) ){
                    log.warn("操作人: {}, 操作内容: 删除账户, 待删除账户: {}, 操作结果: 失败, 原因: 账户不存在", businessLogs.getUsername(), requestData.getId());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.USER_NOT_FOUND);
                }

                // 判断待操作用户是否为 root
                if (isRoot(requestData.getId())) {
                    log.warn("操作人: {}, 操作内容: 删除账户, 待删除账户: {}, 操作结果: 失败, 原因: 待操作用户为root", businessLogs.getUsername(), requestData.getId());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
                }
                // 判断待操作用户是否为禁用状态
                if ( !usersMapper.isDisabled(requestData.getId()) ){
                    log.warn("操作人: {}, 操作内容: 删除账户, 待删除账户: {}, 操作结果: 失败, 原因: 该账户不处于禁用状态", businessLogs.getUsername(), requestData.getId());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.USER_ENABLE);
                }
                String userName = usersMapper.queryUsernameByUserId(requestData.getId());
                // 删除 用户组 关联数据
                userGroupRelMapper.removeGroupMemberByUserId(requestData.getId());
                // 删除 部门 关联数据
                userDeptRelMapper.removeUser(requestData.getId());
                // 删除 用户
                usersMapper.softDeleteUserByUserId(requestData.getId());
                sqlSession.commit();
                // 记录业务日志
                businessLogs.setOperationDetail("用户名:" + userName);
                businessLogs.setOperationResult(BusinessLogOperationResultEnum.SUCCESS);
                BusinessLogService.createOperationLog(sqlSessionFactory,businessLogs);
                log.info("操作人: {}, 操作内容: 删除账户, 待删除账户: {}, 操作结果: 成功", businessLogs.getUsername(), requestData.getId());
            }catch (PersistenceException e){
                // 如果出现未知错误，则操作回滚
                sqlSession.rollback();
                log.error("操作人: {}, 操作内容: 删除账户, 待删除账户: {}, 操作结果: 失败, 原因:", businessLogs.getUsername(), requestData.getId(), e);
                throw e;
            }
        }catch (PersistenceException e){
            log.error("数据库错误, 原因: ", e);
            throw e;
        }
    }

    /**
     * 更新用户详情</br>
     * API 接口: /api/v1/user/detail/update</br>
     * @param session HttpSession实例，可以通过 req.getSession(false) 获取，用于获取当前 Session 中的 userId、userName、realName 数据
     * @param requestData 包含请求数据的 UpdateUserDetailDTO 实例
     * @throws BusinessException 抛出 请求参数错误、用户不存在、部门不存在 业务异常，可以通过 getCode()、getMessage() 获取异常信息
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public void updateUserDetail(HttpSession session,UpdateUserDetailDTO requestData) throws BusinessException, PersistenceException{
        BusinessLogs businessLogs = new BusinessLogs();

        // 记录业务日志
        businessLogs.setUserId((Long)session.getAttribute("userId"));
        businessLogs.setUsername((String)session.getAttribute("userName"));
        businessLogs.setRealName((String)session.getAttribute("realName"));
        businessLogs.setFunctionModuleCode(BusinessLogFunctionModuleEnum.ORG_MANAGER);
        businessLogs.setResourceTypeCode(BusinessLogResourceTypeEnum.USER_OPERATION);
        businessLogs.setOperationTypeCode(BusinessLogOperationTypeEnum.UPDATE_USER);

        // 判断是否缺少必须参数
        if ( requestData.getId() == null || requestData.getEmail() == null || requestData.getPhone() == null ||
                requestData.getDeptId() == null || requestData.getDeptName() == null || requestData.getDeptName().isEmpty() ) {
            log.warn("操作人: {}, 操作内容: 更新账户信息, 待更新账户信息{: userId: {}, Email: {}, Phone: {}, realName: {}, birthday: {}, " +
                    "employeeId: {}, position: {}, deptName:{}, deptId: {} }, 操作结果: 失败, 原因: 缺少必填参数", businessLogs.getUsername(),
                    requestData.getId(), requestData.getEmail(), requestData.getPhone(), requestData.getRealName(), requestData.getBirthday(),
                    requestData.getEmployeeId(), requestData.getPosition(), requestData.getDeptName(), requestData.getDeptId());
            throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
        }

        try(SqlSession sqlSession = sqlSessionFactory.openSession()) {
            try {
                UsersMapper usersMapper = sqlSession.getMapper(UsersMapper.class);
                DeptsMapper deptsMapper = sqlSession.getMapper(DeptsMapper.class);
                UserDeptRelMapper userDeptRelMapper = sqlSession.getMapper(UserDeptRelMapper.class);

                // 判断待操作用户是否存在
                if ( !usersMapper.existByUserId(requestData.getId()) ) {
                    log.warn("操作人: {}, 操作内容: 更新账户信息, 待更新账户信息{: userId: {}, Email: {}, Phone: {}, realName: {}, " +
                            "birthday: {}, employeeId: {}, position: {}, deptName:{}, deptId: {} }, 操作结果: 失败, 原因: 账户不存在",
                            businessLogs.getUsername(), requestData.getId(), requestData.getEmail(), requestData.getPhone(),
                            requestData.getRealName(), requestData.getBirthday(), requestData.getEmployeeId(), requestData.getPosition(),
                            requestData.getDeptName(), requestData.getDeptId());
                    // 抛出业务异常 待操作用户不存在
                    throw new BusinessException(BusinessCodeEnum.USER_NOT_FOUND);
                }

                // 判断待操作用户是否是 root
                if ( isRoot(requestData.getId()) ){
                    log.warn("操作人: {}, 操作内容: 更新账户信息, 待更新账户信息{: userId: {}, Email: {}, Phone: {}, realName: {}," +
                            " birthday: {}, employeeId: {}, position: {}, deptName:{}, deptId: {} }, 操作结果: 失败, 原因: 待操作账户为超级管理员",
                            businessLogs.getUsername(), requestData.getId(), requestData.getEmail(), requestData.getPhone(),
                            requestData.getRealName(), requestData.getBirthday(), requestData.getEmployeeId(), requestData.getPosition(),
                            requestData.getDeptName(), requestData.getDeptId());
                    throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
                }

                // 判断待操作用户所关联的部门是否存在
                if ( !deptsMapper.existByDeptId(requestData.getDeptId()) ) {
                    log.warn("操作人: {}, 操作内容: 更新账户信息, 待更新账户信息{: userId: {}, Email: {}, Phone: {}, realName: {}, " +
                            "birthday: {}, employeeId: {}, position: {}, deptName:{}, deptId: {} }, 操作结果: 失败, 原因: 所关联部门不存在",
                            businessLogs.getUsername(), requestData.getId(), requestData.getEmail(), requestData.getPhone(),
                            requestData.getRealName(), requestData.getBirthday(), requestData.getEmployeeId(), requestData.getPosition(),
                            requestData.getDeptName(), requestData.getDeptId());
                    // 抛出业务异常 部门不存在
                    throw new BusinessException(BusinessCodeEnum.DEPT_NOT_FOUND);
                }

                String userName = usersMapper.queryUsernameByUserId(requestData.getId());
                // 执行更新用户信息
                Users user = new Users();
                user.setEmail(requestData.getEmail());
                user.setPhone(requestData.getPhone());
                user.setRealName(requestData.getRealName());
                user.setGender(UserGenderEnum.fromDescription(requestData.getGender()));
                user.setBirthday(requestData.getBirthday());
                user.setEmployeeId(requestData.getEmployeeId());
                user.setPosition(requestData.getPosition());
                usersMapper.updateUserDetail(requestData.getId(), user);

                // 更新用户关联的部门id
                userDeptRelMapper.updateUser(requestData.getId(), requestData.getDeptId());
                sqlSession.commit();

                // 记录业务日志
                businessLogs.setOperationDetail("用户名: " + userName+ ", 用户详情{ "+
                        "Email: " + requestData.getEmail() +
                        " ,Phone: " + requestData.getPhone() +
                        " ,姓名: " + requestData.getRealName() +
                        " ,性别: " + requestData.getGender() +
                        " ,出生日期: " + requestData.getBirthday() +
                        " ,工号: " + requestData.getEmployeeId() +
                        " ,职位: " + requestData.getPosition() +
                        " ,部门: " + requestData.getDeptName()+" }");
                businessLogs.setOperationResult(BusinessLogOperationResultEnum.SUCCESS);
                BusinessLogService.createOperationLog(sqlSessionFactory,businessLogs);
                log.info("操作人: {}, 操作内容: 更新账户信息, 待更新账户信息{: userId: {}, Email: {}, Phone: {}, realName: {}, birthday: {}, employeeId: {}, position: {}, deptName:{}, deptId: {} }, 操作结果: 成功", businessLogs.getUsername(), requestData.getId(), requestData.getEmail(), requestData.getPhone(), requestData.getRealName(), requestData.getBirthday(), requestData.getEmployeeId(), requestData.getPosition(), requestData.getDeptName(), requestData.getDeptId());
            }catch (PersistenceException e){
                // 如果出现未知错误，则操作回滚
                sqlSession.rollback();
                log.error("操作人: {}, 操作内容: 更新账户信息, 待更新账户信息{: userId: {}, Email: {}, Phone: {}, realName: {}," +
                        " birthday: {}, employeeId: {}, position: {}, deptName:{}, deptId: {} }, 操作结果: 失败, 原因: ",
                        businessLogs.getUsername(), requestData.getId(), requestData.getEmail(), requestData.getPhone(),
                        requestData.getRealName(), requestData.getBirthday(), requestData.getEmployeeId(), requestData.getPosition(),
                        requestData.getDeptName(), requestData.getDeptId(), e);
                throw e;
            }
        }catch (PersistenceException e){
            log.error("数据库错误, 原因: ", e);
            throw e;
        }
    }

    /**
     * 启用用户</br>
     * API 接口: /api/v1/user/enable</br>
     * @param session HttpSession实例，可以通过 req.getSession(false) 获取，用于获取当前 Session 中的 userId、userName、realName 数据
     * @param requestData 包含请求数据的 EnableUserDTO 实例
     * @throws BusinessException 抛出 请求参数错误、用户不存在、账户锁定 业务异常，可以通过 getCode()、getMessage() 获取异常信息
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public void enableUser(HttpSession session, EnableUserDTO requestData) throws BusinessException,PersistenceException{
        BusinessLogs businessLogs = new BusinessLogs();

        // 记录业务日
        businessLogs.setUserId((Long)session.getAttribute("userId"));
        businessLogs.setUsername((String)session.getAttribute("userName"));
        businessLogs.setRealName((String)session.getAttribute("realName"));
        businessLogs.setFunctionModuleCode(BusinessLogFunctionModuleEnum.ORG_MANAGER);
        businessLogs.setResourceTypeCode(BusinessLogResourceTypeEnum.USER_OPERATION);
        businessLogs.setOperationTypeCode(BusinessLogOperationTypeEnum.ENABLE_USER);

        // 判断是否缺少必须参数
        if ( requestData.getId() == null ) {
            log.warn("操作人: {}, 操作内容: 启用账户, 待操作账户:{} 操作结果: 失败, 原因: 缺少必填参数", businessLogs.getUsername(), requestData.getId());
            // 抛出业务异常
            throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
        }

        try(SqlSession sqlSession=sqlSessionFactory.openSession()) {
            try {
                UsersMapper usersMapper = sqlSession.getMapper(UsersMapper.class);

                // 判断待操作用户是否是 root
                if ( isRoot(requestData.getId()) ) {
                    log.warn("操作人: {}, 操作内容: 启用账户, 待操作账户:{} 操作结果: 失败, 原因: 待操作账户为root", businessLogs.getUsername(), requestData.getId());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
                }

                // 判断待操作用户是否存在
                if (!usersMapper.existByUserId(requestData.getId())) {
                    log.warn("操作人: {}, 操作内容: 启用账户, 待操作账户:{} 操作结果: 失败, 原因: 待操作账户不存在", businessLogs.getUsername(), requestData.getId());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.USER_NOT_FOUND);
                }

                // 判断待操作用户是否已锁定
                if ( usersMapper.isLocked(requestData.getId()) ) {
                    log.warn("操作人: {}, 操作内容: 启用账户, 待操作账户:{} 操作结果: 失败, 原因: 待操作账户已锁定", businessLogs.getUsername(), requestData.getId());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.ACCOUNT_LOCKED);
                }

                String userName = usersMapper.queryUsernameByUserId(requestData.getId());

                // 执行启用操作
                usersMapper.enableUserByUserId(requestData.getId());
                sqlSession.commit();

                // 记录业务日志
                businessLogs.setOperationDetail("用户名: " + userName);
                businessLogs.setOperationResult(BusinessLogOperationResultEnum.SUCCESS);
                BusinessLogService.createOperationLog(sqlSessionFactory,businessLogs);
                log.info("操作人: {}, 操作内容: 启用账户, 待操作账户:{} 操作结果: 成功", businessLogs.getUsername(), requestData.getId());
            }catch (PersistenceException e){
                // 如有未知错误，则回滚操作
                sqlSession.rollback();
                log.error("操作人: {}, 操作内容: 启用账户, 待操作账户:{} 操作结果: 失败, 原因: ", businessLogs.getUsername(), requestData.getId(), e);
                throw e;
            }
        }catch (PersistenceException e){
            log.error("数据库错误, 原因: ", e);
            throw e;
        }
    }

    /**
     * 禁用用户</br>
     * API 接口: /api/v1/user/disable</br>
     * @param session HttpSession实例，可以通过 req.getSession(false) 获取，用于获取当前 Session 中的 userId、userName、realName 数据
     * @param requestData 包含请求数据的 DisableUserDTO 实例
     * @throws BusinessException 抛出 请求参数错误、用户不存在、用户已锁定 异常，可以通过 getCode()、getMessage() 获取异常信息
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public void disableUser(HttpSession session, DisableUserDTO requestData) throws BusinessException,PersistenceException{
        BusinessLogs businessLogs = new BusinessLogs();

        // 记录业务日志
        businessLogs.setUserId((Long)session.getAttribute("userId"));
        businessLogs.setUsername((String)session.getAttribute("userName"));
        businessLogs.setRealName((String)session.getAttribute("realName"));
        businessLogs.setFunctionModuleCode(BusinessLogFunctionModuleEnum.ORG_MANAGER);
        businessLogs.setResourceTypeCode(BusinessLogResourceTypeEnum.USER_OPERATION);
        businessLogs.setOperationTypeCode(BusinessLogOperationTypeEnum.DISABLE_USER);

        // 判断是否缺少必须参数
        if ( requestData.getId() == null ) {
            log.warn("操作人: {}, 操作内容: 禁用账户, 待操作账户:{} 操作结果: 失败, 原因: 缺少必填参数", businessLogs.getUsername(), requestData.getId());
            // 抛出业务异常
            throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
        }

        try(SqlSession sqlSession = sqlSessionFactory.openSession()) {
            try {
                UsersMapper usersMapper = sqlSession.getMapper(UsersMapper.class);

                // 判断待操作用户是否存在
                if ( !usersMapper.existByUserId(requestData.getId()) ) {
                    log.warn("操作人: {}, 操作内容: 禁用账户, 待操作账户:{} 操作结果: 失败, 原因: 待操作账户不存在", businessLogs.getUsername(), requestData.getId());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.USER_NOT_FOUND);
                }

                // 判断待操作的用户是否为 root
                if (isRoot(requestData.getId())) {
                    log.warn("操作人: {}, 操作内容: 禁用账户, 待操作账户:{} 操作结果: 失败, 原因: 待操作账户为root", businessLogs.getUsername(), requestData.getId());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
                }

                // 判断待操作的用户是否锁定
                if ( usersMapper.isLocked(requestData.getId()) ){
                    log.warn("操作人: {}, 操作内容: 禁用账户, 待操作账户:{} 操作结果: 失败, 原因: 待操作账户已锁定", businessLogs.getUsername(), requestData.getId());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.ACCOUNT_LOCKED);
                }

                String userName = usersMapper.queryUsernameByUserId(requestData.getId());

                // 执行禁用操作
                usersMapper.disableUserByUserId(requestData.getId());
                sqlSession.commit();

                // 记录业务日志

                businessLogs.setOperationDetail("用户名: "+ userName);
                businessLogs.setOperationResult(BusinessLogOperationResultEnum.SUCCESS);
                BusinessLogService.createOperationLog(sqlSessionFactory,businessLogs);
                log.info("操作人: {}, 操作内容: 禁用账户, 待操作账户:{} 操作结果: 成功", businessLogs.getUsername(), requestData.getId());
            }catch (PersistenceException e){
                // 如果发生未知错误，则操作回滚
                sqlSession.rollback();
                log.error("操作人: {}, 操作内容: 禁用账户, 待操作账户:{} 操作结果: 失败, 原因: ", businessLogs.getUsername(), requestData.getId(), e);
                throw e;
            }
        }catch (PersistenceException e){
            log.error("数据库错误, 原因: ", e);
            throw e;
        }
    }

    /**
     * 解锁用户</br>
     * API 接口: /api/v1/user/unlock</br>
     * @param session HttpSession实例，可以通过 req.getSession(false) 获取，用于获取当前 Session 中的 userId、userName、realName 数据
     * @param requestData 包含请求数据的 UnlockUserDTO 实例
     * @throws BusinessException 抛出 请求参数错误、用户不存在、用户已禁用 异常，可以通过 getCode()、getMessage() 获取异常信息
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public void unlockUser(HttpSession session, UnlockUserDTO requestData){
        BusinessLogs businessLogs = new BusinessLogs();

        // 记录业务日志
        businessLogs.setUserId((Long)session.getAttribute("userId"));
        businessLogs.setUsername((String)session.getAttribute("userName"));
        businessLogs.setRealName((String)session.getAttribute("realName"));
        businessLogs.setFunctionModuleCode(BusinessLogFunctionModuleEnum.ORG_MANAGER);
        businessLogs.setOperationTypeCode(BusinessLogOperationTypeEnum.UNLOCK_USER);
        businessLogs.setResourceTypeCode(BusinessLogResourceTypeEnum.USER_OPERATION);

        // 判断是否缺少必须参数
        if ( requestData.getId() == null ) {
            log.warn("操作人: {}, 操作内容: 解锁账户, 待操作账户:{} 操作结果: 失败, 原因: 缺少必填参数", businessLogs.getUsername(), requestData.getId());
            // 抛出业务异常
            throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
        }

        try(SqlSession sqlSession = sqlSessionFactory.openSession()) {
            try {
                UsersMapper usersMapper = sqlSession.getMapper(UsersMapper.class);

                // 判断待操作用户是否存在
                if ( !usersMapper.existByUserId(requestData.getId()) ) {
                    log.warn("操作人: {}, 操作内容: 解锁账户, 待操作账户:{} 操作结果: 失败, 原因: 待操作账户不存在", businessLogs.getUsername(), requestData.getId());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.USER_NOT_FOUND);
                }

                // 判断待操作用户是否为 root
                if (isRoot(requestData.getId()) ) {
                    log.warn("操作人: {}, 操作内容: 解锁账户, 待操作账户:{} 操作结果: 失败, 原因: 待操作账户为root", businessLogs.getUsername(), requestData.getId());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
                }

                // 判断待操作用户是否处于禁用状态
                if (usersMapper.isDisabled(requestData.getId())){
                    log.warn("操作人: {}, 操作内容: 解锁账户, 待操作账户:{} 操作结果: 失败, 原因: 待操作账户已禁用", businessLogs.getUsername(), requestData.getId());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.ACCOUNT_DISABLED);
                }

                String userName = usersMapper.queryUsernameByUserId(requestData.getId());
                // 执行解锁操作
                usersMapper.unlockUserByUserId(requestData.getId());
                sqlSession.commit();

                // 记录业务日志
                businessLogs.setOperationDetail("用户名: " + userName);
                businessLogs.setOperationResult(BusinessLogOperationResultEnum.SUCCESS);
                BusinessLogService.createOperationLog(sqlSessionFactory,businessLogs);
                log.info("操作人: {}, 操作内容: 解锁账户, 待操作账户:{} 操作结果: 成功", businessLogs.getUsername(), requestData.getId());
            }catch (PersistenceException e){
                // 如果发生未知错误，则操作回滚
                sqlSession.rollback();
                log.error("操作人: {}, 操作内容: 解锁账户, 待操作账户:{} 操作结果: 失败, 原因: ", businessLogs.getUsername(), requestData.getId(), e);
            }
        }catch (PersistenceException e){
            log.error("数据库错误, 原因: ", e);
            throw e;
        }
    }

    /**
     * 重置用户密码</br>
     * API 接口: /api/v1/user/reset</br>
     * @param session HttpSession实例，可以通过 req.getSession(false) 获取，用于获取当前 Session 中的 userId、userName、realName 数据
     * @param requestData 包含请求数据的 ResetPasswordDTO 实例
     * @throws BusinessException 抛出 请求参数错误、用户不存在 异常，可以通过 getCode()、getMessage() 获取异常信息
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public void resetPasswordUser(HttpSession session,ResetPasswordDTO requestData)throws BusinessException, PersistenceException{
        BusinessLogs businessLogs = new BusinessLogs();

        // 记录业务日志
        businessLogs.setUserId((Long)session.getAttribute("userId"));
        businessLogs.setUsername((String)session.getAttribute("userName"));
        businessLogs.setRealName((String)session.getAttribute("realName"));
        businessLogs.setFunctionModuleCode(BusinessLogFunctionModuleEnum.ORG_MANAGER);
        businessLogs.setResourceTypeCode(BusinessLogResourceTypeEnum.USER_OPERATION);
        businessLogs.setOperationTypeCode(BusinessLogOperationTypeEnum.RESET_USER_PASSWORD);

        // 判断是否缺少必须参数
        if ( requestData.getId() == null || requestData.getPassword() == null || requestData.getPassword().isEmpty() ) {
            log.warn("操作人: {}, 操作内容: 重置用户密码, 待操作账户:{} 操作结果: 失败, 原因: 缺少必填参数", businessLogs.getUsername(), requestData.getId());
            // 抛出业务异常
            throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
        }

        try(SqlSession sqlSession=sqlSessionFactory.openSession()) {
            try {
                UsersMapper usersMapper = sqlSession.getMapper(UsersMapper.class);

                // 判断待操作用户是否存在
                if ( !usersMapper.existByUserId(requestData.getId()) ) {
                    log.warn("操作人: {}, 操作内容: 重置用户密码, 待操作账户:{} 操作结果: 失败, 原因: 待操作账户不存在", businessLogs.getUsername(), requestData.getId());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.USER_NOT_FOUND);
                }

                String userName = usersMapper.queryUsernameByUserId(requestData.getId());
                // 执行重置密码操作
                usersMapper.resetPassword(requestData.getId(), PasswordUtil.hash(requestData.getPassword()));
                sqlSession.commit();
                // 记录业务日志
                businessLogs.setOperationDetail("用户名: " + userName );
                businessLogs.setOperationResult(BusinessLogOperationResultEnum.SUCCESS);
                BusinessLogService.createOperationLog(sqlSessionFactory,businessLogs);
                log.info("操作人: {}, 操作内容: 重置用户密码, 待操作账户:{} 操作结果: 成功", businessLogs.getUsername(), requestData.getId());
            }catch (PersistenceException e){
                // 如果出现未知错误，则抛出异常
                sqlSession.rollback();
                log.error("操作人: {}, 操作内容: 重置用户密码, 待操作账户:{} 操作结果: 失败, 原因: ", businessLogs.getUsername(), requestData.getId(), e);
                throw e;
            }
        }catch (PersistenceException e){
            log.error("数据库错误, 原因: ", e);
            throw e;
        }
    }

    /**
     * 获取用户列表</br>
     * API 接口: /api/v1/user/lsit</br>
     * @return 返回一个包含响应数据的 List&lt;UserListDTO&gt; 实例
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public List<UserListDTO> queryUserList() throws PersistenceException{
        List<UserListDTO> userList;
        try(SqlSession sqlSession = sqlSessionFactory.openSession()){
            UserListMapper userListMapper = sqlSession.getMapper(UserListMapper.class);
            userList = userListMapper.queryUserList();
            sqlSession.commit();
            return userList;
        }catch (PersistenceException e){
            log.error("数据库连接错误，原因: ", e);
            throw e;
        }

    }

    /**
     * 查询用户列表（不包括root用户）</br>
     * API 接口: /api/v1/user/lsitBrief</br>
     * @return 返回一个包含响应数据的 List&lt;UserListDTO&gt; 实例
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public List<UserListDTO> queryBriefUserList()throws PersistenceException{
        try(SqlSession sqlSession = sqlSessionFactory.openSession()){
            UserListMapper userListMapper=sqlSession.getMapper(UserListMapper.class);
            return userListMapper.queryBriefUserList();
        }catch (PersistenceException e){
            log.error("数据库连接错误，原因: ", e);
            throw e;
        }
    }

    /**
     * 查询用户列表（包括 root 用户）</br>
     * API 接口: /api/v1/user/lsitBriefAll</br>
     * @return 返回一个包含响应数据的 List&lt;UserListDTO&gt; 实例
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public List<UserListDTO> queryBriefUserListAll() throws PersistenceException{
        try(SqlSession sqlSession = sqlSessionFactory.openSession()){
            UserListMapper userListMapper=sqlSession.getMapper(UserListMapper.class);
            return userListMapper.queryBriefUserListWithSuperAdmin();
        }catch (PersistenceException e){
            log.error("数据库连接错误，原因: {}", String.valueOf(e));
            throw e;
        }
    }

    /**
     * 获取在线用户列表</br>
     * API 接口: /api/v1/onlineUsers/query</br>
     * @return 回一个包含响应数据的 List&lt;OnlineSessionDTO&gt; 实例
     */
    public List<OnlineSessionDTO> queryOnlineUsers(){
        return new ArrayList<>(onlineUsers.values());
    }

    /**
     * 强退在线用户</br>
     * API 接口: /api/v1/onlineUsers/kick</br>
     * @throws BusinessException 抛出 请求参数错误、用户不存在 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public void kickOnlineUser(HttpSession session,TickOnlineUserDTO requestData)throws BusinessException{
        BusinessLogs businessLogs = new BusinessLogs();

        // 记录业务日志
        businessLogs.setUserId((Long)session.getAttribute("userId"));
        businessLogs.setUsername((String)session.getAttribute("userName"));
        businessLogs.setRealName((String)session.getAttribute("realName"));
        businessLogs.setFunctionModuleCode(BusinessLogFunctionModuleEnum.ORG_ONLINE_USERS);
        businessLogs.setResourceTypeCode(BusinessLogResourceTypeEnum.USER_OPERATION);
        businessLogs.setOperationTypeCode(BusinessLogOperationTypeEnum.TICK_ONLINE_USER);

        // 判断是否缺少必须参数
        if ( requestData.getUsername() == null || requestData.getUsername().isEmpty()){
            log.warn("操作人: {}, 操作内容: 强退在线用户, 待操作账户:{} 操作结果: 失败, 原因: 缺少必填参数", businessLogs.getUsername(), requestData.getUsername());
            throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
        }

        // 强退用户
        List<String> oldIds = new ArrayList<>();
        for (Map.Entry<String, OnlineSessionDTO> entry : onlineUsers.entrySet()) {
            if (entry.getValue().getUsername().equals(requestData.getUsername())) {
                oldIds.add(entry.getKey());
            }
        }
        if ( !oldIds.isEmpty() ) {
            for (String sid : oldIds) {
                OnlineSessionDTO old = onlineUsers.remove(sid);
                if (old != null && old.getSession() != null) {
                    old.getSession().invalidate();
                }
            }
            // 记录业务日志
            businessLogs.setOperationDetail("用户名: " + requestData.getUsername());
            businessLogs.setOperationResult(BusinessLogOperationResultEnum.SUCCESS);
            BusinessLogService.createOperationLog(sqlSessionFactory,businessLogs);
            log.info("操作人: {}, 操作内容: 强退在线用户, 待操作账户:{} 操作结果: 成功", businessLogs.getUsername(), requestData.getUsername());
        }else {
            log.error("操作人: {}, 操作内容: 强退在线用户, 待操作账户:{} 操作结果: 失败, 原因: 在线用户列表里未查询到该在线用户", businessLogs.getUsername(), requestData.getUsername());
            // 抛出业务异常
            throw new BusinessException(BusinessCodeEnum.USER_NOT_FOUND);
        }

    }

    /**
     * 用通过用户ID查询用户详情</br>
     * API 接口: /api/v1/user/detail/query</br>
     * @param requestData 包含请求数据的 QueryUserDetailDTO 实例
     * @throws BusinessException 抛出 请求参数错误、用户不存在 异常，可以通过 getCode()、getMessage() 获取异常信息
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     * @return 返回一个包含用户详情的 UserDetail 实例
     */
    public UserDetail queryUserDetail(QueryUserDetailDTO requestData) throws BusinessException,PersistenceException{
        // 判断是否缺少必填参数
        if ( requestData.getId() == null )
            throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);

        try(SqlSession sqlSession = sqlSessionFactory.openSession()){
            UsersMapper usersMapper = sqlSession.getMapper(UsersMapper.class);
            // 判断待操作用户是否存在
            if ( !usersMapper.existByUserId(requestData.getId()) ) {
                // 抛出业务异常
                throw new BusinessException(BusinessCodeEnum.USER_NOT_FOUND);
            }
            return usersMapper.queryUserDetailByUserId(requestData.getId());
        }catch (PersistenceException e){
            log.error("数据库错误，原因: ", e);
            throw e;
        }
    }

    /**
     * 通过 userId 查询指定用户的 RBAC权限</br>
     * API 接口: /api/v1/user/permission/query</br>
     * @param requestData 包含请求数据的 QueryUserPermissionDTO 实例
     * @return 回一个包含用户详情的 List&lt;String&gt; 实例
     * @throws BusinessException 抛出 用户不存在 异常，可以通过 getCode()、getMessage() 获取异常信息
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public List<String> queryUserPermissionByUserid(QueryUserPermissionDTO requestData) throws BusinessException,PersistenceException{
        // 判断用户是否存在
        try(SqlSession sqlSession = sqlSessionFactory.openSession()){
            UsersMapper usersMapper = sqlSession.getMapper(UsersMapper.class);
            PermissionMapper permissionMapper = sqlSession.getMapper(PermissionMapper.class);
            if ( !usersMapper.existByUserId(requestData.getId()) )
                throw new BusinessException(BusinessCodeEnum.USER_NOT_FOUND);
            return permissionMapper.queryCodeByUserId(requestData.getId());
        }catch (PersistenceException e){
            log.error("数据库错误, 原因: ", e);
            throw e;
        }
    }

    /**
     * 通过用户ID更新指定用户 RBAC 权限</br>
     * API 接口: /api/v1/user/permission/update</br>
     * @param session HttpSession实例，可以通过 req.getSession(false) 获取，用于获取当前 Session 中的 userId、userName、realName 数据
     * @param requestData 包含请求数据的 UpdateUserPermissionDTO 实例
     * @throws BusinessException 抛出 请求参数错误、用户不存在 异常，可以通过 getCode()、getMessage() 获取异常信息
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public void updateUserPermissionByUserId(HttpSession session, UpdateUserPermissionDTO requestData) throws BusinessException,PersistenceException{
        BusinessLogs businessLogs = new BusinessLogs();
        StringBuilder sb = new StringBuilder();

        // 记录业务日志
        businessLogs.setUserId((Long)session.getAttribute("userId"));
        businessLogs.setUsername((String)session.getAttribute("userName"));
        businessLogs.setRealName((String)session.getAttribute("realName"));
        businessLogs.setFunctionModuleCode(BusinessLogFunctionModuleEnum.SYS_USER_PERMISSION);
        businessLogs.setOperationTypeCode(BusinessLogOperationTypeEnum.UPDATE_USER_PERMISSION);
        businessLogs.setResourceTypeCode(BusinessLogResourceTypeEnum.PERMISSION_OPERATION);

        // 判断是否缺少必填参数
        if (requestData.getId() == null || requestData.getPermissionIds() == null || requestData.getPermissionIds().length == 0) {
            log.warn("操作人: {}, 操作内容: 更新用户权限, 待操作账户:{}, 操作结果: 失败, 原因: 缺少必填参数", businessLogs.getUsername(), requestData.getId());
            throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
        }


        try(SqlSession sqlSession = sqlSessionFactory.openSession()){
            try {
                // 判断待操作账户是否存在，如果不存在，则抛异常
                UsersMapper usersMapper = sqlSession.getMapper(UsersMapper.class);
                PermissionMapper permissionMapper = sqlSession.getMapper(PermissionMapper.class);
                String userName = usersMapper.queryUsernameByUserId(requestData.getId());

                // 判断用户是否存在
                if ( userName == null ) {
                    log.warn("操作人: {}, 操作内容: 更新用户权限, 待操作账户:{} 操作结果: 失败, 原因: 用户不存在", businessLogs.getUsername(), requestData.getId());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.USER_NOT_FOUND);
                }
                // 判断用户是否为 root
                if ( isRoot(requestData.getId()) ){
                    log.warn("操作人: {}, 操作内容: 更新用户权限, 待操作账户:{}, 操作结果: 失败, 原因: 待操作账户为root", businessLogs.getUsername(), requestData.getId());
                    // 抛出业务异常（请求参数错误） ,隐藏真实情况
                    throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
                }
                for (Integer permissionId : requestData.getPermissionIds()){
                    // 判断待操作的权限是否存在
                    String permissionName = permissionMapper.queryNameById(permissionId);
                    if ( permissionName == null){
                        log.warn("操作人: {}, 操作内容: 更新用户权限, 待操作账户:{}, 操作结果: 失败, 原因: 待修改权限不存在", businessLogs.getUsername(), requestData.getId());
                        // 抛出业务异常（请求参数错误） ,隐藏真实情况
                        throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
                    }
                    sb.append(permissionName).append(", ");
                }
                // 移除该用户的所有权限
                usersMapper.removePermissionByUserid(requestData.getId());

                // 给该用户添加权限
                for (Integer permissionId : requestData.getPermissionIds()) {
                    usersMapper.addPermissionByUserid(requestData.getId(), permissionId);
                }
                sqlSession.commit();
                // 记录业务日志
                businessLogs.setOperationDetail("用户: " + userName + ", 权限: { " + sb + " }");
                businessLogs.setOperationResult(BusinessLogOperationResultEnum.SUCCESS);
                BusinessLogService.createOperationLog(sqlSessionFactory,businessLogs);
                log.info("操作人: {}, 操作内容: 更新用户权限, 待操作账户:{}, 操作结果: 成功", businessLogs.getUsername(), requestData.getId());
            }catch (PersistenceException e){
                sqlSession.rollback();
                log.error("操作人: {}, 操作内容: 更新用户权限, 待操作账户:{}, 操作结果: 失败, 原因: ", businessLogs.getUsername(), requestData.getId(), e);
            }
        }catch (PersistenceException e){
            log.error("数据库错误, 原因: ", e);
            throw e;
        }

    }

    /**
     * 判断当前操作的 username 是否为 root
     * @param userName 要判断的 userName
     * @return true 表示是，false 表示否
     */
    private boolean isRoot(String userName){
        return UserService.rootName.equals(userName);
    }

    /**
     * 判断当前操作的 userId 是否为 root
     * @param userId 要判断的 userId
     * @return true 表示是，false 表示否
     */
    private boolean isRoot(Long userId){
        return UserService.rootId.equals(userId);
    }

}
