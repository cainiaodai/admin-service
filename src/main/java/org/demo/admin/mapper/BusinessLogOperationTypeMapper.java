package org.demo.admin.mapper;

import org.demo.admin.entity.BusinessLogOperationType;

import java.util.List;

public interface BusinessLogOperationTypeMapper {

    /**
     * 查询 审计的操作类型 的所有数据
     */
    List<BusinessLogOperationType> queryAll();
}
