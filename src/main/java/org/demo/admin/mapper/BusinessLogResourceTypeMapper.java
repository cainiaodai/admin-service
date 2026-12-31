package org.demo.admin.mapper;

import org.demo.admin.entity.BusinessLogResourceType;

import java.util.List;

public interface BusinessLogResourceTypeMapper {
    /**
     * 查询 审计资源类型 的所有数据
     */
    List<BusinessLogResourceType> queryAll();
}
