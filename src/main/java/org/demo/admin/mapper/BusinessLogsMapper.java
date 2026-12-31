package org.demo.admin.mapper;

import org.apache.ibatis.annotations.Param;
import org.demo.admin.dto.request.log.QueryLogDTO;
import org.demo.admin.entity.BusinessLogs;

import java.util.List;

public interface BusinessLogsMapper {

    /**
     * 查询日志数据
     */
    List<BusinessLogs> queryLogs(@Param("requestData") QueryLogDTO requestData);

    /**
     * 创建日志记录，对应于 logs 表
     */
    void createLog(@Param("businessLogs") BusinessLogs businessLogs);

}