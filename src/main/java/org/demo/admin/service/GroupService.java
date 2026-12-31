package org.demo.admin.service;

import jakarta.servlet.http.HttpSession;
import org.apache.ibatis.exceptions.PersistenceException;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.demo.admin.dto.request.group.*;
import org.demo.admin.dto.request.permission.QueryGroupPermissionDTO;
import org.demo.admin.dto.response.GroupListDTO;
import org.demo.admin.dto.response.UserListDTO;
import org.demo.admin.entity.BusinessLogs;
import org.demo.admin.entity.Groups;
import org.demo.admin.enums.*;
import org.demo.admin.exception.BusinessException;
import org.demo.admin.mapper.GroupsMapper;
import org.demo.admin.mapper.PermissionMapper;
import org.demo.admin.mapper.UserGroupRelMapper;
import org.demo.admin.mapper.UsersMapper;
import org.demo.admin.mapper.list.GroupListMapper;
import org.demo.admin.mapper.list.UserListMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class GroupService {
    private static final Long rootId = 1L;
    private static final String rootName = "root";
    private final SqlSessionFactory sqlSessionFactory;
    private static final Logger log = LoggerFactory.getLogger(GroupService.class);

    public GroupService( SqlSessionFactory sqlSessionFactory) {
        this.sqlSessionFactory = sqlSessionFactory;
    }

    /**
     * 创建用户组</br>
     * API 接口: /api/v1/group/create</br>
     * @param session HttpSession实例，可以通过 req.getSession(false) 获取，用于获取当前 Session 中的 userId、userName、realName 数据
     * @param requestData 包含请求数据的 CreateGroupDTO 实例
     * @throws BusinessException 该异常会抛出 请求参数错误、用户组已存在 异常，可以通过 getCode()、getMessage() 获取异常信息
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public void createGroup(HttpSession session, CreateGroupDTO requestData) throws BusinessException,PersistenceException{
        BusinessLogs businessLogs = new BusinessLogs();

        // 记录业务日志
        businessLogs.setUserId((Long)session.getAttribute("userId"));
        businessLogs.setUsername((String)session.getAttribute("userName"));
        businessLogs.setRealName((String)session.getAttribute("realName"));
        businessLogs.setFunctionModuleCode(BusinessLogFunctionModuleEnum.ORG_GROUP);
        businessLogs.setResourceTypeCode(BusinessLogResourceTypeEnum.GROUP_OPERATION);
        businessLogs.setOperationTypeCode(BusinessLogOperationTypeEnum.CREATE_GROUP);

        // 判断是否缺少必须请求参数
        if ( requestData.getName() == null || requestData.getName().isEmpty() || requestData.getDescription() == null){
            log.warn("操作人: {}, 操作内容: 创建用户组, 待创建用户组{ name: {}, desc: {}操作结果: 失败, 原因: 缺少必填参数",
                    businessLogs.getUsername(), requestData.getName(), requestData.getDescription());
            // 抛出业务异常
            throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
        }
        try(SqlSession sqlSession = sqlSessionFactory.openSession()) {
            try {
                // 判断待创建的用户组是否存在
                GroupsMapper groupsMapper = sqlSession.getMapper(GroupsMapper.class);
                if ( groupsMapper.existByGroupName(requestData.getName())) {
                    log.warn("操作人: {}, 操作内容: 创建用户组, 待创建用户组{ name: {}, desc: {}操作结果: 失败, 原因: 已存在同名用户组",
                            businessLogs.getUsername(), requestData.getName(), requestData.getDescription());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.GROUP_EXISTS);
                }

                groupsMapper.createGroup(requestData.getName(), requestData.getDescription());
                sqlSession.commit();

                // 记录业务日志
                businessLogs.setOperationDetail("用户组信息{ 用户组名称: " + requestData.getName() + ", 用户组描述: " + requestData.getDescription()+" }");
                businessLogs.setOperationResult(BusinessLogOperationResultEnum.SUCCESS);
                BusinessLogService.createOperationLog(sqlSessionFactory,businessLogs);
                log.info("操作人: {}, 操作内容: 创建用户组, 待创建用户组{ name: {}, desc: {}操作结果: 成功", businessLogs.getUsername(),
                        requestData.getName(), requestData.getDescription());
            }catch (PersistenceException e){
                // 如果出现未知错误，则操作回滚
                sqlSession.rollback();
                log.warn("操作人: {}, 操作内容: 创建用户组, 待创建用户组{ name: {}, desc: {}操作结果: 失败, 原因: ", businessLogs.getUsername(),
                        requestData.getName(), requestData.getDescription(), e);
            }
        }catch (PersistenceException e){
            log.error("数据库错误, 原因: ",e );
            throw e;
        }
    }

    /**
     * 删除用户组</br>
     * API 接口: /api/v1/group/delete</br>
     * @param session HttpSession实例，可以通过 req.getSession(false) 获取，用于获取当前 Session 中的 userId、userName、realName 数据
     * @param requestData 包含请求数据的 DeleteGroupDTO 实例
     * @throws BusinessException 抛出 请求参数错误、用户组不存在、当前组存在组成员 业务异常，可以通过 getCode()、getMessage() 获取异常信息
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public void deleteGroup(HttpSession session, DeleteGroupDTO requestData) throws BusinessException,PersistenceException{
        BusinessLogs businessLogs = new BusinessLogs();

        // 记录业务日志
        businessLogs.setUserId((Long)session.getAttribute("userId"));
        businessLogs.setUsername((String)session.getAttribute("userName"));
        businessLogs.setRealName((String)session.getAttribute("realName"));
        businessLogs.setFunctionModuleCode(BusinessLogFunctionModuleEnum.ORG_GROUP);
        businessLogs.setResourceTypeCode(BusinessLogResourceTypeEnum.GROUP_OPERATION);
        businessLogs.setOperationTypeCode(BusinessLogOperationTypeEnum.DELETE_GROUP);

        // 请求参数是否正确
        if (requestData.getId() == null || requestData.getId() <= 0) {
            log.warn("操作人: {}, 操作内容: 删除用户组, 待删除用户组: {}, 操作结果: 失败, 原因: 缺少必填参数", businessLogs.getUsername(), requestData.getId());
            // 抛出业务异常
            throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
        }

        try(SqlSession sqlSession=sqlSessionFactory.openSession()) {
            try {
                GroupsMapper groupsMapper = sqlSession.getMapper(GroupsMapper.class);
                UserGroupRelMapper userGroupRelMapper = sqlSession.getMapper(UserGroupRelMapper.class);

                // 待删除的用户组是否存在
                if ( !groupsMapper.existByGroupId(requestData.getId()) ) {
                    log.warn("操作人: {}, 操作内容: 删除用户组, 待删除用户组: {}, 操作结果: 失败, 原因: 用户组不存在", businessLogs.getUsername(), requestData.getId());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.GROUP_NOT_FOUND);
                }

                // 待删除用户组是否存在组成员
                if ( userGroupRelMapper.existByGroupId(requestData.getId()) ) {
                    log.warn("操作人: {}, 操作内容: 删除用户组, 待删除用户组: {}, 操作结果: 失败, 原因: 待删除用户组还存在组成员", businessLogs.getUsername(), requestData.getId());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.GROUP_MEMBER_EXISTS);
                }
                String groupName=groupsMapper.queryNameById(requestData.getId());
                // 删除用户组
                groupsMapper.deleteGroupByGroupId(requestData.getId());
                sqlSession.commit();

                // 记录业务日志
                businessLogs.setOperationDetail("用户组信息{ 用户组: " + groupName + " }");
                businessLogs.setOperationResult(BusinessLogOperationResultEnum.SUCCESS);
                BusinessLogService.createOperationLog(sqlSessionFactory,businessLogs);
                log.info("操作人: {}, 操作内容: 删除用户组, 待删除用户组: {}, 操作结果: 成功", businessLogs.getUsername(), requestData.getId());
            }catch (PersistenceException e){
                // 如果出现未知错误，则操作回滚
                sqlSession.rollback();
                log.error("操作人: {}, 操作内容: 删除用户组, 待删除用户组: {}, 操作结果: 失败, 原因: ", businessLogs.getUsername(), requestData.getId(), e);
            }
        }catch (PersistenceException e){
            log.error("数据库错误, 原因: ",e );
            throw e;
        }
    }

    /**
     * 更新用户组</br>
     * API 接口: /api/v1/group/update</br>
     * @param session HttpSession实例，可以通过 req.getSession(false) 获取，用于获取当前 Session 中的 userId、userName、realName 数据
     * @param requestData 包含请求数据的 UpdateGroupDTO 实例
     * @throws BusinessException 抛出 请求参数错误、用户组不存在 业务异常，可以通过 getCode()、getMessage() 获取异常信息
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public void updateGroup(HttpSession session, UpdateGroupDTO requestData) throws BusinessException,PersistenceException{
        BusinessLogs businessLogs = new BusinessLogs();

        // 记录业务日志
        businessLogs.setUserId((Long)session.getAttribute("userId"));
        businessLogs.setUsername((String)session.getAttribute("userName"));
        businessLogs.setRealName((String)session.getAttribute("realName"));
        businessLogs.setFunctionModuleCode(BusinessLogFunctionModuleEnum.ORG_GROUP);
        businessLogs.setResourceTypeCode(BusinessLogResourceTypeEnum.GROUP_OPERATION);
        businessLogs.setOperationTypeCode(BusinessLogOperationTypeEnum.UPDATE_GROUP);

        // 请求参数是否正确
        if (requestData.getId() == null || requestData.getName() == null || requestData.getName().isEmpty() || requestData.getDescription() == null){
            log.warn("操作人: {}, 操作内容: 更新用户组, 待更新用户组: {},待更新数据{ name: {}, desc: {} } 操作结果: 失败, 原因: 缺少必填参数",
                    businessLogs.getUsername(), requestData.getId(), requestData.getName(), requestData.getDescription());
            // 抛出业务异常
            throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
        }

        try(SqlSession sqlSession = sqlSessionFactory.openSession()) {
            try {
                // 待修改的用户组是否存在
                GroupsMapper groupsMapper = sqlSession.getMapper(GroupsMapper.class);
                if (!groupsMapper.existByGroupId(requestData.getId())) {
                    log.warn("操作人: {}, 操作内容: 更新用户组, 待更新用户组: {},待更新数据{ name: {}, desc: {} } 操作结果: 失败, 原因: 用户组不存在",
                            businessLogs.getUsername(), requestData.getId(), requestData.getName(), requestData.getDescription());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.GROUP_NOT_FOUND);
                }
                Groups oldGroup = groupsMapper.queryGroupById(requestData.getId());

                // 修改用户组
                groupsMapper.updateGroup(requestData.getId(), requestData.getName(), requestData.getDescription());
                sqlSession.commit();

                // 记录业务日志
                businessLogs.setOperationDetail("修改前信息{ 用户组: " + oldGroup.getName()+ ", 描述: " + oldGroup.getDescription()+
                        " }, 修改后信息{ 用户组: " + requestData.getName() + ", 描述: " + requestData.getDescription() + " }");
                businessLogs.setOperationResult(BusinessLogOperationResultEnum.SUCCESS);
                BusinessLogService.createOperationLog(sqlSessionFactory,businessLogs);

                log.info("操作人: {}, 操作内容: 更新用户组, 待更新用户组: {},待更新数据{ name: {}, desc: {} } 操作结果: 成功",
                        businessLogs.getUsername(), requestData.getId(), requestData.getName(), requestData.getDescription());
            }catch (PersistenceException e){
                // 如果出现未知错误，则回滚操作
                sqlSession.rollback();
                log.error("操作人: {}, 操作内容: 更新用户组, 待更新用户组: {},待更新数据{ name: {}, desc: {} } 操作结果: 失败, 原因: ",
                        businessLogs.getUsername(), requestData.getId(), requestData.getName(), requestData.getDescription(), e);
                throw e;
            }
        }catch (PersistenceException e){
            log.error("数据库错误, 原因: ",e );
            throw e;
        }
    }

    /**
     * 添加组成员
     * API 接口: /api/v1/group/member/add
     * @param session HttpSession实例，可以通过 req.getSession(false) 获取，用于获取当前 Session 中的 userId、userName、realName 数据
     * @param requestData 包含请求数据的 AddGroupMembersDTO 实例
     * @throws BusinessException 抛出 请求参数错误、用户组不存在 业务异常，可以通过 getCode()、getMessage() 获取异常信息
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public void addGroupMembers(HttpSession session, AddGroupMembersDTO requestData) throws BusinessException, PersistenceException{
        BusinessLogs businessLogs = new BusinessLogs();
        StringBuilder sb = new StringBuilder();

        // 记录业务日志
        businessLogs.setUserId((Long)session.getAttribute("userId"));
        businessLogs.setUsername((String)session.getAttribute("userName"));
        businessLogs.setRealName((String)session.getAttribute("realName"));
        businessLogs.setFunctionModuleCode(BusinessLogFunctionModuleEnum.ORG_GROUP);
        businessLogs.setResourceTypeCode(BusinessLogResourceTypeEnum.GROUP_OPERATION);
        businessLogs.setOperationTypeCode(BusinessLogOperationTypeEnum.ADD_GROUP_MEMBERS);

        // 请求参数是否正确
        if (requestData.getGroupId() == null || requestData.getUserIds() == null || requestData.getUserIds().isEmpty()) {
            log.warn("操作人: {}, 操作内容: 添加组成员, 待操作用户组: {}, 待添加成员: {}操作结果: 失败, 原因: 缺少必填参数",
                    businessLogs.getUsername(), requestData.getGroupId(), requestData.getUserIds());
            // 抛出业务异常
            throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
        }

        try(SqlSession sqlSession=sqlSessionFactory.openSession()) {
            try {
                UsersMapper usersMapper = sqlSession.getMapper(UsersMapper.class);
                GroupsMapper groupsMapper =sqlSession.getMapper(GroupsMapper.class);
                UserGroupRelMapper userGroupRelMapper = sqlSession.getMapper(UserGroupRelMapper.class);
                String groupName = groupsMapper.queryNameById(requestData.getGroupId());

                // 判断用户组是否存在
                if ( groupName == null) {
                    log.warn("操作人: {}, 操作内容: 添加组成员, 待操作用户组: {}, 待添加成员: {}操作结果: 失败, 原因: 用户组不存在",
                            businessLogs.getUsername(), requestData.getGroupId(), requestData.getUserIds());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.GROUP_NOT_FOUND);
                }

                for (Long userId : requestData.getUserIds()) {
                    // 判断待添加的用户里是否有 root
                    if ( isRoot(userId) ) {
                        log.warn("操作人: {}, 操作内容: 添加组成员, 待操作用户组: {}, 待添加成员: {}操作结果: 失败, 原因: 待添加成员里有root",
                                businessLogs.getUsername(), requestData.getGroupId(), requestData.getUserIds());
                        // 抛出业务异常（请求参数错误） ,隐藏真实情况
                        throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
                    }
                    // 判断待添加的成员是否存在
                    String userName = usersMapper.queryUsernameByUserId(userId);
                    if ( userName == null ){
                        log.warn("操作人: {}, 操作内容: 添加组成员, 待操作用户组: {}, 待添加成员: {}操作结果: 失败, 原因: 待添加成员不存在",
                                businessLogs.getUsername(), requestData.getGroupId(), requestData.getUserIds());
                        // 抛出业务异常（请求参数错误） ,隐藏真实情况
                        throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
                    }
                    // 判断待添加的成员是否已存在于用户组
                    if ( userGroupRelMapper.existByUserId(userId) ) {
                        log.warn("操作人: {}, 操作内容: 添加组成员, 待操作用户组: {}, 待添加成员: {}操作结果: 失败, 原因: 待添加成员已加入其它用户组",
                                businessLogs.getUsername(), requestData.getGroupId(), requestData.getUserIds());
                        // 抛出业务异常
                        throw new BusinessException(BusinessCodeEnum.USER_IN_OTHER_GROUP);
                    }
                    sb.append(userName).append(", ");
                }
                // 添加组成员
                for (Long userId : requestData.getUserIds() ){
                    userGroupRelMapper.addGroupMembers(userId, requestData.getGroupId());
                }
                sqlSession.commit();
                // 记录业务日志
                businessLogs.setOperationDetail("用户组: " + groupName + ", 待添加成员{ " + sb + " }");
                businessLogs.setOperationResult(BusinessLogOperationResultEnum.SUCCESS);
                BusinessLogService.createOperationLog(sqlSessionFactory,businessLogs);
                log.info("操作人: {}, 操作内容: 添加组成员, 待操作用户组: {}, 待添加成员: {}操作结果: 成功",
                        businessLogs.getUsername(), requestData.getGroupId(), sb);
            }catch (PersistenceException e){
                // 如果出现未知错误，操作回滚
                sqlSession.rollback();
                log.error("操作人: {}, 操作内容: 添加组成员, 待操作用户组: {}, 待添加成员: {}操作结果: 失败, 原因: ",
                        businessLogs.getUsername(), requestData.getGroupId(), requestData.getUserIds(), e);
                throw e;
            }
        }catch (PersistenceException e){
            log.error("数据库错误, 原因: ",e );
            throw e;
        }
    }

    /**
     * 移除组成员
     * API 接口: /api/v1/group/member/remove
     * @param session HttpSession实例，可以通过 req.getSession(false) 获取，用于获取当前 Session 中的 userId、userName、realName 数据
     * @param requestData 包含请求数据的 RemoveGroupMembersDTO 实例
     * @throws BusinessException 抛出 请求参数错误、用户组不存在、用户已其他其它组 业务异常，可以通过 getCode()、getMessage() 获取异常信息
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public void removeGroupMembers(HttpSession session,RemoveGroupMembersDTO requestData) throws BusinessException,PersistenceException{
        BusinessLogs businessLogs = new BusinessLogs();
        StringBuilder sb = new StringBuilder();
        // 记录业务日志
        businessLogs.setUserId((Long)session.getAttribute("userId"));
        businessLogs.setUsername((String)session.getAttribute("userName"));
        businessLogs.setRealName((String)session.getAttribute("realName"));
        businessLogs.setFunctionModuleCode(BusinessLogFunctionModuleEnum.ORG_GROUP);
        businessLogs.setResourceTypeCode(BusinessLogResourceTypeEnum.GROUP_OPERATION);
        businessLogs.setOperationTypeCode(BusinessLogOperationTypeEnum.REMOVE_GROUP_MEMBERS);

        // 请求参数是否正确
        if (requestData.getGroupId() == null || requestData.getUserIds() == null || requestData.getUserIds().isEmpty()) {
            log.warn("操作人: {}, 操作内容: 移除组成员, 待操作用户组: {}, 待添加成员: {}操作结果: 失败, 原因: 缺少必填参数",
                    businessLogs.getUsername(), requestData.getGroupId(), requestData.getUserIds());
            // 抛出业务异常
            throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
        }

        try(SqlSession sqlSession=sqlSessionFactory.openSession()) {
            try {
                UsersMapper usersMapper = sqlSession.getMapper(UsersMapper.class);
                GroupsMapper groupsMapper = sqlSession.getMapper(GroupsMapper.class);
                UserGroupRelMapper userGroupRelMapper = sqlSession.getMapper(UserGroupRelMapper.class);
                String groupName = groupsMapper.queryNameById(requestData.getGroupId());

                // 判断用户组是否存在
                if ( groupName == null ) {
                    log.warn("操作人: {}, 操作内容: 移除组成员, 待操作用户组: {}, 待添加成员: {}操作结果: 失败, 原因: 用户组不存在",
                            businessLogs.getUsername(), requestData.getGroupId(), requestData.getUserIds());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.GROUP_NOT_FOUND);
                }
                // 判断待移除的用户是否存在
                for ( Long userId : requestData.getUserIds() ){
                    String userName = usersMapper.queryUsernameByUserId(userId);
                    // 判断待移除的用户是否存在
                    if ( userName == null ){
                        log.warn("操作人: {}, 操作内容: 移除组成员, 待操作用户组: {}, 待添加成员: {}操作结果: 失败, 原因: 待移除成员不存在",
                                businessLogs.getUsername(), requestData.getGroupId(), requestData.getUserIds());
                        throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
                    }
                    // 判断待移除的用户是否已存在于用户组
                    if ( !userGroupRelMapper.existByUserId(userId) ) {
                        log.warn("操作人: {}, 操作内容: 移除组成员, 待操作用户组: {}, 待添加成员: {}操作结果: 失败, 原因: 待移除成员未加入用户组",
                                businessLogs.getUsername(), requestData.getGroupId(), requestData.getUserIds());
                        // 抛出业务异常
                        throw new BusinessException(BusinessCodeEnum.USER_IN_OTHER_GROUP);
                    }
                    sb.append(userName).append(", ");
                }
                // 记录业务日志
                businessLogs.setOperationDetail("用户组: " + groupName + ", 待移除成员{ " + sb + " }");

                // 移除组成员
                for (Long user : requestData.getUserIds()){
                    userGroupRelMapper.removeGroupMember(user, requestData.getGroupId());
                }
                sqlSession.commit();
                // 记录业务日志
                businessLogs.setOperationResult(BusinessLogOperationResultEnum.SUCCESS);
                BusinessLogService.createOperationLog(sqlSessionFactory,businessLogs);
                log.info("操作人: {}, 操作内容: 移除组成员, 待操作用户组: {}, 待添加成员: {}操作结果: 成功",
                        businessLogs.getUsername(), requestData.getGroupId(), sb);
            }catch (PersistenceException e){
                // 如果出现未知错误，操作回滚
                sqlSession.rollback();
                log.error("操作人: {}, 操作内容: 移除组成员, 待操作用户组: {}, 待添加成员: {}操作结果: 失败, 原因: ",
                        businessLogs.getUsername(), requestData.getGroupId(), sb, e);
                throw e;
            }
        }catch (PersistenceException e){
            log.error("数据库错误, 原因: ",e );
            throw e;
        }
    }

    /**
     * 获取用户组列表</br>
     * API 接口: /api/v1/group/list</br>
     * @return 返回包含用户组列表数据的 List&lt;GroupListDTO&gt; 实例
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public List<GroupListDTO> getGroupList()throws PersistenceException{
        try(SqlSession sqlSession = sqlSessionFactory.openSession()){
            GroupListMapper groupListMapper = sqlSession.getMapper(GroupListMapper.class);
            List<GroupListDTO> groupList = groupListMapper.querGroupList();
            sqlSession.commit();
            return groupList;
        }catch (PersistenceException e){
            log.error("数据库错误, 原因: ",e );
            throw e;
        }
    }

    /**
     * 获取组内成员列表</br>
     * API 接口: /api/v1/group/member/list</br>
     * @return 返回一个包含 组成成员列表数据的 List&lt;UserListDTO&gt; 实例
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public List<UserListDTO> queryInsideGroupMember()throws PersistenceException{
        try (SqlSession sqlSession = sqlSessionFactory.openSession()){
            UserListMapper userListMapper = sqlSession.getMapper(UserListMapper.class);
            return userListMapper.queryInsideGroupMember();
        }catch (PersistenceException e){
            log.error("数据库错误, 原因: ",e);
            throw e;
        }
    }

    /**
     * 获取所有未加入用户组的用户列表</br>
     * API 接口: /api/v1/group/member/outsideList</br>
     * @return 返回一个包含 组成成员列表数据的 List&lt;UserListDTO&gt; 实例
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public List<UserListDTO> queryOutsideGroupMember()throws PersistenceException{
        try(SqlSession sqlSession=sqlSessionFactory.openSession()){
            UserListMapper userListMapper = sqlSession.getMapper(UserListMapper.class);
            List<UserListDTO> userList = userListMapper.queryUsersNotInGroup();
            sqlSession.commit();
            return userList;
        }catch (PersistenceException e){
            log.error("数据库错误, 原因:",e);
            throw e;
        }
    }

    /**
     * 通过 组id 查询该组的权限列表
     * API 接口: /api/v1/group/permission/query
     * @param requestData 包含请求数据的 QueryGroupPermissionDTO 实例
     * @return 返回一个包含指定用户组权限的 List&lt;String&gt; 实例
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public List<String> queryGroupPermissionByGroupId(QueryGroupPermissionDTO requestData){
        try(SqlSession sqlSession = sqlSessionFactory.openSession()) {
            PermissionMapper permissionMapper = sqlSession.getMapper(PermissionMapper.class);
            GroupsMapper groupsMapper = sqlSession.getMapper(GroupsMapper.class);
            if ( !groupsMapper.existByGroupId(requestData.getId()) )
                throw new BusinessException(BusinessCodeEnum.GROUP_NOT_FOUND);
            return permissionMapper.queryCodeByGroupId(requestData.getId());
        }catch (PersistenceException e){
            log.error("数据库错误, 原因: ",e);
            throw e;
        }
    }

    /**
     * 通过 组id 更新 用户组权限
     * API 接口: /api/v1/group/permission/update
     * @param session HttpSession实例，可以通过 req.getSession(false) 获取，用于获取当前 Session 中的 userId、userName、realName 数据
     * @param requestData 包含请求数据的 UpdateGroupPermissionDTO 实例
     * @throws BusinessException 抛出 请求参数错误、用户组不存在 业务异常，可以通过 getCode()、getMessage() 获取异常信息
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public void updateGroupPermissionByGroupId(HttpSession session,UpdateGroupPermissionDTO requestData)throws BusinessException,PersistenceException{
        BusinessLogs businessLogs = new BusinessLogs();
        StringBuilder sb = new StringBuilder();
        // 记录业务日志
        businessLogs.setUserId((Long)session.getAttribute("userId"));
        businessLogs.setUsername((String)session.getAttribute("userName"));
        businessLogs.setRealName((String)session.getAttribute("realName"));
        businessLogs.setFunctionModuleCode(BusinessLogFunctionModuleEnum.ORG_GROUP);
        businessLogs.setResourceTypeCode(BusinessLogResourceTypeEnum.PERMISSION_OPERATION);
        businessLogs.setOperationTypeCode(BusinessLogOperationTypeEnum.UPDATE_GROUP_PERMISSION);

        try(SqlSession sqlSession=sqlSessionFactory.openSession()){
            try{
                GroupsMapper groupsMapper = sqlSession.getMapper(GroupsMapper.class);
                PermissionMapper permissionMapper = sqlSession.getMapper(PermissionMapper.class);
                String groupName = groupsMapper.queryNameById(requestData.getId());

                // 如果用户组不存在，则抛出异常
                if ( groupName == null ){
                    log.warn("操作人: {}, 操作内容: 更新用户组权限, 操作结果: 失败, 原因: 缺少必填参数", businessLogs.getUsername());
                    // 抛出业务异常（请求参数错误），隐藏真实情况
                    throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
                }
                // 判断待操作的权限是否存在
                for (Integer permissionId : requestData.getPermissionIds()){
                    String permissionName = permissionMapper.queryNameById(permissionId);
                    if ( permissionName == null){
                        log.warn("操作人: {}, 操作内容: 更新用户组权限, 操作结果: 失败, 原因: 待更新的权限不存在", businessLogs.getUsername());
                        // 抛出业务异常（请求参数错误） ,隐藏真实情况
                        throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
                    }
                    sb.append(permissionName).append(", ");
                }
                // 记录业务日志
                businessLogs.setOperationDetail("用户组: " + groupName + ", 权限:{ "+ sb +" }");
                // 删除原有权限
                groupsMapper.removePermissionByGroupid(requestData.getId());
                // 增加权限
                for (Integer permissionId : requestData.getPermissionIds()){
                    groupsMapper.addPermissionByGroupid(requestData.getId(),permissionId);
                }
                sqlSession.commit();
                // 记录业务日志
                businessLogs.setOperationResult(BusinessLogOperationResultEnum.SUCCESS);
                BusinessLogService.createOperationLog(sqlSessionFactory,businessLogs);
                log.info("操作人: {}, 操作内容: 更新用户组权限, 数据:{ {} }操作结果: 成功", businessLogs.getUsername(), sb);
            }catch (PersistenceException e){
                sqlSession.rollback();
                log.error("操作人: {}, 操作内容: 更新用户组权限, 数据:{ {} }操作结果: 失败, 原因: ", businessLogs.getUsername(), sb, e);
            }
        }catch (PersistenceException e){
            log.error("数据库错误, 原因: ", e);
            throw e;
        }

    }

    /**
     * 判断当前操作的 userId 是否为 root
     * @param userId 要判断的 userId
     * @return true 表示是，false 表示否
     */
    private boolean isRoot(Long userId){
        return GroupService.rootId.equals(userId);
    }

    /**
     * 判断当前操作的 userName 是否为 root
     * @param userName 用户名
     * @return true 表示是，false 表示否
     */
    private boolean isRoot(String userName){
        return GroupService.rootName.equals(userName);
    }
}
