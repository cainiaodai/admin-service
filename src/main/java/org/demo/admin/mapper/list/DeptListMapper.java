package org.demo.admin.mapper.list;

import org.demo.admin.dto.response.DeptListDTO;

import java.util.List;

public interface DeptListMapper {
    /**
     * 查询部门列表
     * @return
     */
    public List<DeptListDTO> queryDeptList();
}
