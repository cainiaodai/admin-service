package org.demo.admin.service;

import jakarta.servlet.http.HttpSession;
import org.apache.ibatis.exceptions.PersistenceException;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.demo.admin.common.DeptTreeUtil;
import org.demo.admin.dto.request.dept.CreateDeptDTO;
import org.demo.admin.dto.request.dept.DeleteDeptDTO;
import org.demo.admin.dto.request.dept.UpdateDeptDTO;
import org.demo.admin.dto.response.DeptListDTO;
import org.demo.admin.entity.BusinessLogs;
import org.demo.admin.entity.Depts;
import org.demo.admin.enums.*;
import org.demo.admin.exception.BusinessException;
import org.demo.admin.mapper.DeptsMapper;
import org.demo.admin.mapper.list.DeptListMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * 该类的作用是所有部门类的操作都在该类中。</br>
 * 包括:</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;创建部门</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;删除部门</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;修改部门名和信息</br>
 */
public class DeptService {
    private static final Long globalId = 1L;
    private static final String globalName = "Global";
    private static final Logger log = LoggerFactory.getLogger(DeptService.class);

    private final SqlSessionFactory sqlSessionFactory;

    public DeptService( SqlSessionFactory sqlSessionFactory) {
        this.sqlSessionFactory = sqlSessionFactory;
    }

    /**
     * 创建部门</br>
     * API 接口: /api/v1/dept/create</br>
     * @param session HttpSession实例，可以通过 req.getSession(false) 获取，用于获取当前 Session 中的 userId、userName、realName 数据
     * @param requestData 包含请求数据的 CreateDeptDTO 实例
     * @throws BusinessException 抛出 缺少必填参数、请求参数错误、父部门不存在、部门已存在、数据处理失败异常。可以通过getCode()与getMessage()来获取错误玛与错误信息
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public void createDept(HttpSession session,CreateDeptDTO requestData)throws BusinessException,PersistenceException{
        BusinessLogs businessLogs = new BusinessLogs();

        // 记录业务日志
        businessLogs.setUserId((Long)session.getAttribute("userId"));
        businessLogs.setUsername((String)session.getAttribute("userName"));
        businessLogs.setRealName((String)session.getAttribute("realName"));
        businessLogs.setFunctionModuleCode(BusinessLogFunctionModuleEnum.ORG_MANAGER);
        businessLogs.setResourceTypeCode(BusinessLogResourceTypeEnum.DEPT_OPERATION);
        businessLogs.setOperationTypeCode(BusinessLogOperationTypeEnum.CREATE_DEPT);

        // 判断请求参数是否正确
        if (requestData.getName() == null || requestData.getName().isEmpty() ||
                requestData.getParentId() == null || requestData.getParentId() < 1 ||
                requestData.getParentName() == null || requestData.getParentName().isEmpty() ||
                requestData.getLevel() == null || requestData.getLevel() < 1 ||
                requestData.getSortOrder() == null || requestData.getSortOrder() < 1
        ) {
            log.warn("操作人: {}, 操作内容: 创建部门, 待创建部门信息{ deptName:{}, description: {}, parentId: {}, level: {}," +
                    " shortOrder: {} }, 操作结果: 失败, 原因: 缺少必填参数", businessLogs.getUsername(), requestData.getName(),
                    requestData.getDescription(), requestData.getParentId(), requestData.getLevel(), requestData.getSortOrder());
            // 抛出业务异常
            throw new BusinessException(BusinessCodeEnum.PARAM_MISSING);
        }

        try(SqlSession sqlSession = sqlSessionFactory.openSession()) {
            try {
                // 判断待创建的部门是否是Global
                if ( isGlobal(requestData.getName()) ) {
                    // 记录业务日志
                    businessLogs.setOperationResult(BusinessLogOperationResultEnum.FAILED);
                    businessLogs.setErrorMessage("待创建部门为 global!");
                    BusinessLogService.createOperationLog(sqlSessionFactory,businessLogs);
                    log.warn("操作人: {}, 操作内容: 创建部门, 待创建部门信息{ deptName:{}, description: {}, parentId: {}, " +
                            "level: {}, shortOrder: {} }, 操作结果: 失败, 原因: 待创建部门名称为Global", businessLogs.getUsername(),
                            requestData.getName(), requestData.getDescription(), requestData.getParentId(), requestData.getLevel(),
                            requestData.getSortOrder());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
                }

                // 判断父部门是否存在
                DeptsMapper deptMapper = sqlSession.getMapper(DeptsMapper.class);
                Depts parentDept = deptMapper.queryDeptByDeptId(requestData.getParentId());
                if ( parentDept == null ) {
                    log.warn("操作人: {}, 操作内容: 创建部门, 待创建部门信息{ deptName:{}, description: {}, parentId: {}, " +
                            "level: {}, shortOrder: {} }, 操作结果: 失败, 原因: 父部门不存在", businessLogs.getUsername(),
                            requestData.getName(), requestData.getDescription(), requestData.getParentId(), requestData.getLevel(),
                            requestData.getSortOrder());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.PARENT_DEPT_NOT_FOUND);
                }

                // 判断父部门的子部门列表中，是否已经存在该部门
                if ( deptMapper.queryDeptidByParentIdAndDeptName(requestData.getParentId(),requestData.getName()) != null) {
                    log.warn("操作人: {}, 操作内容: 创建部门, 待创建部门信息{ deptName:{}, description: {}, parentId: {}, " +
                            "level: {}, shortOrder: {} }, 操作结果: 失败, 原因: 已存在相同部门", businessLogs.getUsername(),
                            requestData.getName(), requestData.getDescription(), requestData.getParentId(), requestData.getLevel(),
                            requestData.getSortOrder());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.DEPT_EXIST);
                }

                // 计算同层级排序
                Long sortOrder = deptMapper.queryNextSortOrder(parentDept.getId());

                // 创建部门
                Depts newDept = new Depts(requestData.getName(),requestData.getDescription(),parentDept.getId(),parentDept.getLevel()+1,sortOrder);
                deptMapper.create(newDept);

                // 计算并更新 新部门的path
                String path = parentDept.getPath() + "/" + newDept.getId();
                deptMapper.updatePathByDeptId(newDept.getId(), path);
                sqlSession.commit();

                // 记录业务日志
                businessLogs.setOperationDetail("部门信息:{ 父部门名称: " + requestData.getParentName() + ", 部门名称: " + requestData.getName() + ", 部门描述: " + requestData.getDescription() + " }");
                businessLogs.setOperationResult(BusinessLogOperationResultEnum.SUCCESS);
                BusinessLogService.createOperationLog(sqlSessionFactory,businessLogs);
                log.info("操作人: {}, 操作内容: 创建部门, 待创建部门信息{ deptName:{}, description: {}, parentId: {}, level: {}, " +
                        "shortOrder: {} }, 操作结果: 成功", businessLogs.getUsername(), requestData.getName(),
                        requestData.getDescription(), requestData.getParentId(), requestData.getLevel(), requestData.getSortOrder());
            }catch (PersistenceException e){
                // 如果有未知异常则抛出
                sqlSession.rollback();
                log.info("操作人: {}, 操作内容: 创建部门, 待创建部门信息{ deptName:{}, description: {}, parentId: {}, level: {}," +
                        " shortOrder:  }, 操作结果: 失败, 原因: {}", businessLogs.getUsername(), requestData.getName(),
                        requestData.getDescription(), requestData.getParentId(), requestData.getLevel(), requestData.getSortOrder(), e);
            }
        }catch (PersistenceException e){
            log.error("数据库错误，原因: ",e);
            throw e;
        }

    }

    /**
     * 通过部门 id 来删除部门</br>
     * API 接口: /api/v1/dept/delete</br>
     * @param requestData 包含请求数据的 DeleteDeptDTO 实例
     * @throws BusinessException 抛出 参数值超出允许范围、部门不存在、子部门存在、当前部门还有成员存在 异常，可以通过 getCode()、getMessage()获取异常信息
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public void deleteDept(HttpSession session, DeleteDeptDTO requestData)throws BusinessException,PersistenceException{
        BusinessLogs businessLogs = new BusinessLogs();

        // 记录业务日志
        businessLogs.setUserId((Long) session.getAttribute("userId"));
        businessLogs.setUsername((String) session.getAttribute("userName"));
        businessLogs.setRealName((String)session.getAttribute("realName"));
        businessLogs.setFunctionModuleCode(BusinessLogFunctionModuleEnum.ORG_MANAGER);
        businessLogs.setResourceTypeCode(BusinessLogResourceTypeEnum.DEPT_OPERATION);
        businessLogs.setOperationTypeCode(BusinessLogOperationTypeEnum.DELETE_DEPT);

        // 判断是否缺少必填参数
        if ( requestData.getId() == null ){
            log.warn("操作人: {}, 操作内容: 删除部门, 待创建部门: {}, 操作结果: 失败, 原因: 缺少必填参数", businessLogs.getUsername(), requestData.getId());
            // 抛出业务异常
            throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
        }

        try(SqlSession sqlSession = sqlSessionFactory.openSession()) {
            try {
                // 查询待删除的部门是否存在
                DeptsMapper deptsMapper = sqlSession.getMapper(DeptsMapper.class);
                if ( !deptsMapper.existByDeptId(requestData.getId()) ) {
                    log.warn("操作人: {}, 操作内容: 删除部门, 待创建部门: {}, 操作结果: 失败, 原因: 待删除的部门不存在", businessLogs.getUsername(), requestData.getId());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.DEPT_NOT_FOUND);
                }

                // 查询待删除的部门是否还有子部门
                if ( deptsMapper.hasChildren(requestData.getId()) ) {
                    log.warn("操作人: {}, 操作内容: 删除部门, 待创建部门: {}, 操作结果: 失败, 原因: 待删除的部门还存在子部门",
                            businessLogs.getUsername(), requestData.getId());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.CHILD_DEPT_EXIST);
                }

                // 查询待删除的部门是否还有成员
                if ( deptsMapper.hasMembers(requestData.getId()) ) {
                    log.warn("操作人: {}, 操作内容: 删除部门, 待创建部门: {}, 操作结果: 失败, 原因: 待删除的部门还存在成员",
                            businessLogs.getUsername(), requestData.getId());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.DEPT_MEMBER_EXIST);
                }

                String deptName = deptsMapper.queryDeptNameByDeptId(requestData.getId());
                // 执行删除操作
                deptsMapper.delete(requestData.getId());
                sqlSession.commit();

                // 记录业务日志
                businessLogs.setOperationDetail("部门信息{ 部门名称: " + deptName + " }");
                businessLogs.setOperationResult(BusinessLogOperationResultEnum.SUCCESS);
                BusinessLogService.createOperationLog(sqlSessionFactory,businessLogs);
                log.info("操作人: {}, 操作内容: 删除部门, 待创建部门: {}, 操作结果: 成功", businessLogs.getUsername(), requestData.getId());
            }catch (PersistenceException e){
                // 如果出现未知错误，则回滚操作
                sqlSession.rollback();
                log.error("操作人: {}, 操作内容: 删除部门, 待创建部门: {}, 操作结果: 失败, 原因: ", businessLogs.getUsername(), requestData.getId(), e);
            }
        }catch (PersistenceException e){
            log.error("数据库错误，原因: ",e);
            throw e;
        }
    }

    /**
     * 通过部门 id 更新部门名和描述</br>
     * API 接口: /api/v1/dept/update</br>
     * @param session HttpSession实例，可以通过 req.getSession(false) 获取，用于获取当前 Session 中的 userId、userName、realName 数据
     * @param requestData 包含请求数据的 UpdateDeptDTO 实例
     * @throws BusinessException 抛出 参数值超出允许范围、部门不存在、部门已存在、当前部门还有成员存在 业务异常，可以通过 getCode()、getMessage()获取异常信息
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public void updateDept(HttpSession session, UpdateDeptDTO requestData) throws BusinessException,PersistenceException{
        BusinessLogs businessLogs = new BusinessLogs();

        // 判断是否缺少必填参数
        if ( requestData.getId() == null || requestData.getName() == null || requestData.getName().isEmpty() || requestData.getDescription() == null) {
            log.warn("操作人: {}, 操作内容: 更新部门, 待操作部门: {}, 待更新数据:{ deptName: {}, deptDesc: {} }, 操作结果: 失败, 原因: 缺少必填参数",
                    businessLogs.getUsername(), requestData.getId(), requestData.getName(), requestData.getDescription());
            // 抛出业务异常
            throw new BusinessException(BusinessCodeEnum.PARAM_ERROR);
        }

        // 记录业务日志
        businessLogs.setUserId((Long) session.getAttribute("userId"));
        businessLogs.setUsername((String) session.getAttribute("userName"));
        businessLogs.setRealName((String)session.getAttribute("realName"));
        businessLogs.setFunctionModuleCode(BusinessLogFunctionModuleEnum.ORG_MANAGER);
        businessLogs.setResourceTypeCode(BusinessLogResourceTypeEnum.DEPT_OPERATION);
        businessLogs.setOperationTypeCode(BusinessLogOperationTypeEnum.UPDATE_DEPT);


        try(SqlSession sqlSession=sqlSessionFactory.openSession()){
            try {
                DeptsMapper deptsMapper = sqlSession.getMapper(DeptsMapper.class);

                // 判断待操作部门是否存在
                if ( !deptsMapper.existByDeptId(requestData.getId()) ) {
                    // 记录业务日志
                    businessLogs.setOperationResult(BusinessLogOperationResultEnum.FAILED);
                    businessLogs.setErrorMessage("待操作部门不存在!");
                    BusinessLogService.createOperationLog(sqlSessionFactory,businessLogs);
                    log.warn("操作人: {}, 操作内容: 更新部门, 待操作部门: {}, 待更新数据:{ deptName: {}, deptDesc: {} }, 操作结果: 失败, 原因: 待操作部门不存在",
                            businessLogs.getUsername(), requestData.getId(), requestData.getName(), requestData.getDescription());
                    // 抛出业务异常
                    throw new BusinessException(BusinessCodeEnum.DEPT_NOT_FOUND);
                }

                // 判断待操作部门的同层级是否有和新部门相同的名称的部门
                if ( deptsMapper.hasSiblingDeptWithName(requestData.getId(),requestData.getName()) ) {
                    businessLogs.setOperationResult(BusinessLogOperationResultEnum.FAILED);
                    businessLogs.setErrorMessage("已存在相同名称的部门!");
                    BusinessLogService.createOperationLog(sqlSessionFactory,businessLogs);
                    log.warn("操作人: {}, 操作内容: 更新部门, 待操作部门: {}, 待更新数据:{ deptName: {}, deptDesc: {} }, 操作结果: 失败, 原因: 存在相同子部门",
                            businessLogs.getUsername(), requestData.getId(), requestData.getName(), requestData.getDescription());
                    throw new BusinessException(BusinessCodeEnum.DEPT_EXIST);
                }

                Depts oldDept = deptsMapper.queryDeptByDeptId(requestData.getId());
                // 更新部门信息
                deptsMapper.updateNameAndDescriptionByDeptId(requestData.getId(), requestData.getName(), requestData.getDescription());
                sqlSession.commit();
                // 记录业务日志
                businessLogs.setOperationDetail("修改前信息{ 部门名称: " + oldDept.getName() + ", 部门描述: " + oldDept.getDescription()+ " }, 修改后信息{ 部门名称: " +
                        requestData.getName()+ ", 部门描述: " + requestData.getDescription() + " }");
                businessLogs.setOperationResult(BusinessLogOperationResultEnum.SUCCESS);
                BusinessLogService.createOperationLog(sqlSessionFactory,businessLogs);
                log.info("操作人: {}, 操作内容: 更新部门, 待操作部门: {}, 待更新数据:{ deptName: {}, deptDesc: {} }, 操作结果: 成功",
                        businessLogs.getUsername(), requestData.getId(), requestData.getName(), requestData.getDescription());
            }catch (PersistenceException e){
                // 如果出现未知异常，则操作回滚
                sqlSession.rollback();
                log.error("操作人: {}, 操作内容: 更新部门, 待操作部门: {}, 待更新数据:{ deptName: {}, deptDesc: {} }, 操作结果: 失败, 原因: ",
                        businessLogs.getUsername(), requestData.getId(), requestData.getName(), requestData.getDescription(), e);
            }
        }catch (PersistenceException e){
            log.error("数据库错误，原因: ",e);
            throw e;
        }
    }

    /**
     * 获取部门列表</br>
     * API 接口: /api/v1/dept/tree</br>
     * @return 返回一个包含所有部门的 List&lt;DeptListDTO&gt; 实例
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public List<DeptListDTO> getDeptList() throws PersistenceException{
        try(SqlSession sqlSession = sqlSessionFactory.openSession()){
            DeptListMapper deptListMapper = sqlSession.getMapper(DeptListMapper.class);
            List<DeptListDTO> deptList = deptListMapper.queryDeptList();
            sqlSession.commit();
            // 转换部门树
            return DeptTreeUtil.buildTree(deptList);
        }catch (PersistenceException e){
            log.error("数据库错误, 原因: ",e);
            throw  e;
        }
    }

    /**
     * 通过 部门id 判断待操作的部门是否是 Global
     * @param deptId 要判断的部门 Id
     * @return true 表示是，false 表示否
     */
    private boolean isGlobal(Long deptId){
        return DeptService.globalId.equals(deptId);
    }

    /**
     * 通过 部门名称 判断待操作的部门是否是 Global
     * @param deptName 要判断的部门名称
     * @return true 表示是，false 表示否
     */
    private boolean isGlobal(String deptName){
        return DeptService.globalName.equals(deptName);
    }
}
