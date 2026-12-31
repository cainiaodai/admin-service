package org.demo.admin.mapper.list;

import org.demo.admin.dto.response.GroupListDTO;

import java.util.List;

public interface GroupListMapper {

    /**
     * 获取用户组列表
     * @return 返回一个List 结果集
     */
    public List<GroupListDTO> querGroupList();


}
