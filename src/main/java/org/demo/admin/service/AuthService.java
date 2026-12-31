package org.demo.admin.service;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.apache.ibatis.exceptions.PersistenceException;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.demo.admin.common.ClientInfoUtils;
import org.demo.admin.common.PasswordUtil;
import org.demo.admin.dto.OnlineSessionDTO;
import org.demo.admin.dto.request.auth.LoginDTO;
import org.demo.admin.dto.response.UserListDTO;
import org.demo.admin.entity.BusinessLogs;
import org.demo.admin.entity.Users;
import org.demo.admin.enums.*;
import org.demo.admin.exception.BusinessException;
import org.demo.admin.mapper.DeptsMapper;
import org.demo.admin.mapper.GroupsMapper;
import org.demo.admin.mapper.PermissionMapper;
import org.demo.admin.mapper.UsersMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AuthService {
    private final SqlSessionFactory sqlSessionFactory;
    private Map<String,Integer> globalSetting;
    private Map<String, OnlineSessionDTO> onlineUsers;
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    @SuppressWarnings("unchecked")
    public AuthService(SqlSessionFactory sqlSessionFactory, ServletContext sc) {
        this.sqlSessionFactory = sqlSessionFactory;
        this.globalSetting = (Map<String, Integer>) sc.getAttribute("globalSetting");
        this.onlineUsers = (Map<String, OnlineSessionDTO>) sc.getAttribute("onlineUsers");
    }

    /**
     * 用户登陆</br>
     * API 接口: /api/v1/group/member/outsideList</br>
     * @param req HttpServletRequest 的实例，用于创建 session、设置 session 属性等操作
     * @param requestData 包含请求数据的 LoginDTO 实例
     * @return 返回一个包含响应数据的 UserListDTO 实例
     * @throws BusinessException 抛出 请求参数错误、账号或密码错误、账户处于禁用状态、账户处于锁定状态 业务异常，可以通过getCode()、getMessage() 获取错误信息
     * @throws PersistenceException  抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public UserListDTO login(HttpServletRequest req, LoginDTO requestData ) throws BusinessException, PersistenceException {
        UserListDTO userListDTO;
        Integer maxLoginAttempts = this.globalSetting.get("maxLoginAttempts");     //连续登录失败锁定次数
        Integer lockoutDurationMin = this.globalSetting.get("lockoutDurationMin"); //账户锁定时长（分钟，0 表示永久锁定）
        HttpSession httpSession;
        BusinessLogs businessLogs = new BusinessLogs();

        // 记录业务日志
        businessLogs.setFunctionModuleCode(BusinessLogFunctionModuleEnum.LOGIN);
        businessLogs.setResourceTypeCode(BusinessLogResourceTypeEnum.AUTH);
        businessLogs.setOperationTypeCode(BusinessLogOperationTypeEnum.LOGIN);
        businessLogs.setOperationDetail("用户登陆");

        // 判断是否缺少必填参数
        if ( requestData.getUsername() == null || requestData.getUsername().isEmpty() || requestData.getPassword() == null || requestData.getPassword().isEmpty() ) {
            // 记录系统日志
            log.warn("用户: {}, 操作: login, 结果: 登陆失败，原因: 缺少必填参数", requestData.getUsername());
            // 抛出业务异常
            throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
        }

        try(SqlSession sqlSession = sqlSessionFactory.openSession()) {
            try {
                UsersMapper usersMapper = sqlSession.getMapper(UsersMapper.class);
                DeptsMapper deptsMapper = sqlSession.getMapper(DeptsMapper.class);

                // 判断用户是否存在
                Users user = usersMapper.queryUserByUserName(requestData.getUsername());
                if ( user == null ) {
                    // 记录系统日志
                    log.warn("用户: {}, 操作: login, 结果: 登陆失败，原因: 账户不存在", requestData.getUsername());
                    // 如果用户不存在，则直接抛出异常，不记录业务日志里
                    throw new BusinessException(BusinessCodeEnum.BAD_CREDENTIALS);
                } else {
                    businessLogs.setUserId(user.getId());
                    businessLogs.setUsername(user.getUsername());
                    businessLogs.setRealName(user.getRealName());
                }

                // 判断账户是否禁用
                if ( user.getStatus() == UserStatusEnum.DISABLED ) {
                    // 记录业务日志
                    businessLogs.setOperationResult(BusinessLogOperationResultEnum.FAILED);
                    businessLogs.setErrorMessage("账户处于禁用状态");
                    BusinessLogService.createOperationLog(sqlSessionFactory,businessLogs);
                    log.warn("用户: {}, 操作: login, 结果: 登陆失败，原因: 账户处于禁用状态", requestData.getUsername());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.ACCOUNT_DISABLED);
                }

                // 判断用户是否锁定
                if ( user.getStatus() == UserStatusEnum.LOCKED ) {
                    // 判断锁定时长是否达到解锁时间，是的话则解锁，否则抛异常
                    if ( usersMapper.isLockExpiredByUsername(user.getUsername()) ) {
                        usersMapper.unlockUserByUserId(user.getId());
                        sqlSession.commit();
                    }else {
                        // 记录业务日志
                        businessLogs.setOperationResult(BusinessLogOperationResultEnum.FAILED);
                        businessLogs.setErrorMessage("账户处于锁定状态");
                        BusinessLogService.createOperationLog(sqlSessionFactory, businessLogs);
                        log.warn("用户: {}, 操作: login, 结果: 登陆失败，原因: 账户已锁定", requestData.getUsername());
                        // 抛出业务异常
                        throw new BusinessException(BusinessCodeEnum.ACCOUNT_LOCKED);
                    }
                }

                // 验证密码是否正确
                if ( PasswordUtil.verify(requestData.getPassword(),user.getPasswordHash()) ) {

                    // 保持全局只有一个用户在线
                    List<String> oldIds = new ArrayList<>();
                    for (Map.Entry<String, OnlineSessionDTO> entry : onlineUsers.entrySet()) {
                        if (entry.getValue().getUsername().equals(user.getUsername())) {
                            oldIds.add(entry.getKey());
                        }
                    }
                    for (String sid : oldIds) {
                        OnlineSessionDTO old = onlineUsers.remove(sid);
                        if (old != null && old.getSession() != null) {
                            old.getSession().invalidate();
                        }
                    }

                    // 密码正确，清除锁定次数与时间
                    usersMapper.unlockUserByUserId(user.getId());

                    // 创建 session 并设置属性
                    httpSession = req.getSession(true);
                    httpSession.setMaxInactiveInterval(globalSetting.get("sessionTimeoutMin")*60);
                    httpSession.setAttribute("userName",user.getUsername());
                    httpSession.setAttribute("realName",user.getRealName());
                    httpSession.setAttribute("userId",user.getId());

                    // 设置 最近登陆 时间
                    usersMapper.updateLastLoginTime(requestData.getUsername(), LocalDateTime.now());
                    sqlSession.commit();

                    // 添加到在线用户列表
                    String deptName = deptsMapper.queryDeptNameByUserId(user.getId());
                    String loginType = ClientInfoUtils.parseClient(ClientInfoUtils.getUserAgent(req));
                    OnlineSessionDTO online = new OnlineSessionDTO(user.getUsername(),user.getRealName(),deptName,user.getEmail(),user.getPhone(),loginType,LocalDateTime.now(),httpSession);
                    this.onlineUsers.put(httpSession.getId(),online);

                    // 设置响应数据
                    userListDTO = new UserListDTO();
                    userListDTO.setUsername(user.getUsername());
                    userListDTO.setRealName(user.getRealName());
                    userListDTO.setEmail(user.getEmail());

                    // 记录业务日志
                    businessLogs.setOperationResult(BusinessLogOperationResultEnum.SUCCESS);
                    BusinessLogService.createOperationLog(sqlSessionFactory,businessLogs);

                    // 记录系统日志
                    log.info("用户:{}, 操作: login, 结果: 成功",requestData.getUsername());
                    return userListDTO;
                }else{
                    // 密码错误，判断当前锁定次数，如果达到标准，则设置账户状态为锁定并设置锁定次数+1
                    if (usersMapper.queryFailedLoginCount(requestData.getUsername()) >= (maxLoginAttempts - 1)) {
                        // 设置指定账户为锁定状态与锁定截止时间
                        usersMapper.lockUserByUsername(requestData.getUsername(), lockoutDurationMin);
                        sqlSession.commit();
                        // 记录业务日志
                        businessLogs.setOperationResult(BusinessLogOperationResultEnum.FAILED);
                        businessLogs.setErrorMessage("密码错误，失败次数: " + (user.getFailedLoginCount()+1) + ",账户已锁定!" );
                        BusinessLogService.createOperationLog(sqlSessionFactory,businessLogs);
                        log.warn("用户: {}, 操作: login, 结果: 登陆失败，原因: 密码错误，账户已锁定，失败次数: {}", requestData.getUsername(), user.getFailedLoginCount() + 1);
                    } else {
                        // 设置账户锁定次数+1
                        usersMapper.addFailedLoginCountByUsername(requestData.getUsername());
                        sqlSession.commit();
                        // 记录业务日志
                        businessLogs.setOperationResult(BusinessLogOperationResultEnum.FAILED);
                        businessLogs.setErrorMessage("密码错误，失败次数：" + ( user.getFailedLoginCount() +1) );
                        BusinessLogService.createOperationLog(sqlSessionFactory,businessLogs);
                        log.warn("用户: {}, 操作: login, 结果: 登陆失败，原因: 密码错误，失败次数: {}", requestData.getUsername(), user.getFailedLoginCount() + 1);
                    }
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.BAD_CREDENTIALS);
                }
            }catch (PersistenceException e){
                // 如果出现未知错误，则抛出异常,并操作回滚
                sqlSession.rollback();
                log.error("用户: {}, 操作: login, 结果: 登陆失败，原因: ", requestData.getUsername(), e);
                throw e;
            }
        }catch (PersistenceException e){
            log.error("数据库错误，原因：", e);
            throw e;
        }


    }

    /**
     * 用户登出</br>
     * @param req HttpServletRequest 的实例，用于获取用户的属性、session
     */
    public void logout(HttpServletRequest req){
        HttpSession session = req.getSession(false);
        // 记录业务日志
        BusinessLogs businessLogs = new BusinessLogs();
        businessLogs.setUserId((Long)session.getAttribute("userId"));
        businessLogs.setUsername((String)session.getAttribute("userName"));
        businessLogs.setRealName((String)session.getAttribute("realName"));
        businessLogs.setFunctionModuleCode(BusinessLogFunctionModuleEnum.LOGOUT);
        businessLogs.setResourceTypeCode(BusinessLogResourceTypeEnum.AUTH);
        businessLogs.setOperationTypeCode(BusinessLogOperationTypeEnum.LOGOUT);

        // 移除session属性与使其session 失效
        onlineUsers.remove(session.getId());
        session.invalidate();

        log.info("用户: {}, 操作: login, 结果: 成功", businessLogs.getUsername());

        // 记录业务日志
        businessLogs.setOperationDetail("用户登出");
        businessLogs.setOperationResult(BusinessLogOperationResultEnum.SUCCESS);
        businessLogs.setErrorMessage(null);
        BusinessLogService.createOperationLog(sqlSessionFactory,businessLogs);
    }

    /**
     * 查询用户、用户组的RBAC权限</br>
     * API 接口: /api/v1/auth/rbac</br>
     * @param session HttpSession 实例，用于获取 session 的 attribute 属性
     * @return 返回该用户所有权限信息的 String[] 实例
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public String [] queryRBACPermission(HttpSession session)throws PersistenceException{
        String username = (String)session.getAttribute("userName");
        // 权限策略：优先用户组，其次用户
        try(SqlSession sqlSession=sqlSessionFactory.openSession()){
            // 查询用户组
            PermissionMapper permissionMapper = sqlSession.getMapper(PermissionMapper.class);
            GroupsMapper groupsMapper = sqlSession.getMapper(GroupsMapper.class);
            String groupName = groupsMapper.queryGroupNameByUsername(username);

            // 查询用户组是否有权限
            if (permissionMapper.existByGroupname( groupName ) ){
                String[] rbac = this.queryGroupPermission(sqlSession,groupName);
                log.info("用户:{},获取RBAC权限，权限列表:{}", username, rbac);
                return rbac;
            }
            // 查询用户是否有权限
            if (permissionMapper.existByUsername( username ) ){
                String[] rbac = this.queryUserPermission( sqlSession,username );
                log.info("用户:{},获取RBAC权限，权限列表:{}", username, rbac);
                return rbac;
            }

        }catch (PersistenceException e){
            log.error("数据库异常，原因：",e);
            throw  e;
        }
        return null;
    }

    /**
     * 用于返回当前用户的rbac权限
     * @param sqlSession mybatis 的 SqlSession 实例
     * @param userName 用户名
     * @return 返回该用户的权限 String[]
     */
    public String[] queryUserPermission(SqlSession sqlSession,String userName){
        PermissionMapper permissionMapper = sqlSession.getMapper(PermissionMapper.class);
        List<String> userPermission =  permissionMapper.queryCodeByUsername(userName);
        return userPermission.toArray(new String[0]);
    }

    /**
     * 用于获取指定用户组的RBAC权限
     * @param sqlSession mybatis 的 SqlSession 实例
     * @param groupName 用户名
     * @return 返回该用户组的权限 String[]
     */
    public String[] queryGroupPermission(SqlSession sqlSession, String groupName){
        PermissionMapper permissionMapper = sqlSession.getMapper(PermissionMapper.class);
        List<String> groupPermission = permissionMapper.queryCodeByGroupname(groupName);
        return groupPermission.toArray(new String[0]);
    }
}
