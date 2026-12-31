package org.demo.admin.service;

import jakarta.servlet.ServletContext;
import org.apache.ibatis.exceptions.PersistenceException;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.demo.admin.dto.GlobalSettingDTO;
import org.demo.admin.entity.GlobalSetting;
import org.demo.admin.enums.BusinessCodeEnum;
import org.demo.admin.exception.BusinessException;
import org.demo.admin.mapper.GlobalSettingMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class SystemService {
    private final SqlSessionFactory sqlSessionFactory;
    /** 记录系统日志的 logback 实例 */
    private static final Logger log = LoggerFactory.getLogger(SystemService.class);

    public SystemService(SqlSessionFactory sqlSessionFactory) {
        this.sqlSessionFactory = sqlSessionFactory;
    }

    /**
     * 该方法用于查询全局策略</br>
     * API 接口: /api/v1/system/globalSetting/query</br>
     * @return 返回一个包含全局策略的 GlobalSetting 实例
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public GlobalSetting queryGlobalSetting()throws PersistenceException{
        try(SqlSession sqlSession=sqlSessionFactory.openSession()){
            GlobalSettingMapper globalSettingMapper = sqlSession.getMapper(GlobalSettingMapper.class);
            return globalSettingMapper.queryGlobalSetting();
        }catch (PersistenceException e){
            log.error("数据库错误, 原因: ", e);
            throw e;
        }
    }

    /**
     * 该方法用于设置全局策略</br>
     * API接口: /api/v1/system/globalSetting/update</br>
     * @param requestData 包含请求数据的 GlobalSettingDTO 实例
     * @param sc ServletContext 的实例
     * @throws BusinessException 抛出 参数值超出允许范围 业务异常，可以通过 getCode()、getMessage() 获取异常信息
     * @throws PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public void setGlobalSetting(GlobalSettingDTO requestData, ServletContext sc) throws BusinessException, PersistenceException{
        @SuppressWarnings("unchecked")
        Map<String,Integer> globalSetting = (Map<String, Integer>) sc.getAttribute("globalSetting");

        // 判断密码有效期取值范围是否超出范围
        if (requestData.getExpirationDays() < 0 || requestData.getExpirationDays() > 360)
            throw new BusinessException(BusinessCodeEnum.PARAM_OUT_OF_RANGE);
        // 判断历史密码取之范围是否超出范围
        if (requestData.getHistoryReuseCount() < 0 || requestData.getHistoryReuseCount() > 10)
            throw new BusinessException(BusinessCodeEnum.PARAM_OUT_OF_RANGE);
        // 判断连续登陆失败锁定次数是否超出取值范围
        if (requestData.getMaxLoginAttempts() < 0 || requestData.getMaxLoginAttempts() > 10)
            throw new BusinessException(BusinessCodeEnum.PARAM_OUT_OF_RANGE);
        // 判断账户锁定时长是否超出取值范围
        if (requestData.getLockoutDurationMin() < 0 || requestData.getLockoutDurationMin() > 60)
            throw new BusinessException(BusinessCodeEnum.PARAM_OUT_OF_RANGE);
        // 判断会话超时时常是否超出取值范围
        if (requestData.getSessionTimeoutMin() < 0 || requestData.getSessionTimeoutMin() > 7200)
            throw new BusinessException(BusinessCodeEnum.PARAM_OUT_OF_RANGE);

        try(SqlSession sqlSession = sqlSessionFactory.openSession()){
            try{
                GlobalSettingMapper globalSettingMapper = sqlSession.getMapper(GlobalSettingMapper.class);
                // 更新至数据库
                globalSettingMapper.updateGlobalSetting(requestData);
                sqlSession.commit();
                // 同步更新至内存
                globalSetting.put("sessionTimeoutMin", requestData.getSessionTimeoutMin());
            }catch (PersistenceException e){
                log.error("错误, 原因: ", e);
                throw e;
            }
        }catch (PersistenceException e){
            log.error("数据库错误, 原因: ", e);
            throw e;
        }

    }

    /**
     * 该方法用于获取密码策略
     * @return 返回一个包含密码策略的 String 实例
     * @throws  PersistenceException 抛出 数据连错误 异常，可以通过 getCode()、getMessage() 获取异常信息
     */
    public String queryPasswordPolicy()throws PersistenceException{
        try(SqlSession sqlSession=sqlSessionFactory.openSession()){
            GlobalSettingMapper globalSettingMapper = sqlSession.getMapper(GlobalSettingMapper.class);
            return globalSettingMapper.queryPasswordPolicy();
        }catch (PersistenceException e){
            log.error("数据库错误, 原因: ", e);
            throw e;
        }
    }
}
