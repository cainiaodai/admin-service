package org.demo.admin.service;

import org.apache.ibatis.exceptions.PersistenceException;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.demo.admin.dto.request.log.QueryLogDTO;
import org.demo.admin.entity.BusinessLogOperationType;
import org.demo.admin.entity.BusinessLogResourceType;
import org.demo.admin.entity.BusinessLogs;
import org.demo.admin.mapper.BusinessLogOperationTypeMapper;
import org.demo.admin.mapper.BusinessLogResourceTypeMapper;
import org.demo.admin.mapper.BusinessLogsMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class BusinessLogService {
    private final SqlSessionFactory sqlSessionFactory;
    private static final Logger log = LoggerFactory.getLogger(BusinessLogService.class);
    public BusinessLogService(SqlSessionFactory sqlSessionFactory) {
        this.sqlSessionFactory = sqlSessionFactory;
    }

    /**
     * 查询 审计字典表 中所有的 资源类型</br>
     * API 接口: /api/v1/audit/resourceType/query</br>
     * @return 返回一个包含所有数据的 List&lt;BusinessLogResourceType&gt; 实例
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public List<BusinessLogResourceType> queryAuditResourceType()throws PersistenceException{
        try(SqlSession sqlSession = sqlSessionFactory.openSession()){
            BusinessLogResourceTypeMapper businessLogResourceTypeMapper = sqlSession.getMapper(BusinessLogResourceTypeMapper.class);
            return businessLogResourceTypeMapper.queryAll();
        }catch (PersistenceException e){
            log.error("数据库错误，原因：", e);
            throw e;
        }
    }

    /**
     * 查询 审计字典表 中所有的 操作类型</br>
     * API 接口: /api/v1/audit/operationType/query</br>
     * @return 返回一个包含所有数据的 List&lt;BusinessLogOperationType&gt; 实例
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public List<BusinessLogOperationType> queryAuditOperationType(){
        try(SqlSession sqlSession = sqlSessionFactory.openSession()){
            BusinessLogOperationTypeMapper businessLogOperationTypeMapper = sqlSession.getMapper(BusinessLogOperationTypeMapper.class);
            return businessLogOperationTypeMapper.queryAll();
        }catch (PersistenceException e){
            log.error("数据库错误，原因：",e);
            throw e;
        }
    }

    /**
     * 查询日志</br>
     * API 接口: /api/v1/logs/query</br>
     * @param requestData 包含请求数据的 QueryLogDTO 实例
     * @return 返回一个包含所有数据的 List&lt;BusinessLogs&gt; 实例
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public List<BusinessLogs> queryLogs(QueryLogDTO requestData)throws PersistenceException{
        try(SqlSession sqlSession=sqlSessionFactory.openSession()){
            BusinessLogsMapper businessLogsMapper = sqlSession.getMapper(BusinessLogsMapper.class);
            return businessLogsMapper.queryLogs(requestData);
        }catch (PersistenceException e){
            log.error("数据库错误，原因：", e);
            throw e;
        }
    }

    /**
     * 创建操作日志，这是一个静态方法</br>
     * @param sqlSessionFactory mybatis 的 sqlSessionFactory 实例
     * @param businessLogs 包含操作日志数据的 BusinessLogs 实例
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public static void  createOperationLog(SqlSessionFactory sqlSessionFactory, BusinessLogs businessLogs) throws PersistenceException{
        try(SqlSession sqlSession=sqlSessionFactory.openSession()){
            try{
                BusinessLogsMapper businessLogsMapper = sqlSession.getMapper(BusinessLogsMapper.class);
                businessLogsMapper.createLog(businessLogs);
                sqlSession.commit();
            }catch (PersistenceException e){
                log.error("创建日志错误, 原因：",e);
                throw e;
            }
        }catch (PersistenceException e){
            log.error("数据库错误，原因：",e);
            throw e;
        }
    }
}
