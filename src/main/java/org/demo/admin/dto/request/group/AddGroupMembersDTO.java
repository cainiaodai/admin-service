package org.demo.admin.dto.request.group;

import java.util.List;

/**
 * 添加用户组成员的DTO(Data Transfer Object，数据传输对象)，用于将请求数据反序列化处理</br>
 * params:</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;id: 用户组id</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;userIds : 待添加的用户成员</br>
 * 请求示例:</br>
 * {</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"id": 2,</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"userIds": [19,12]</br>
 * }</br>
 */
public class AddGroupMembersDTO {
    private Long groupId;
    private List<Long> userIds;

    public List<Long> getUserIds() {
        return userIds;
    }

    public void setUserIds(List<Long> userIds) {
        this.userIds = userIds;
    }

    public Long getGroupId() {
        return groupId;
    }

    public void setGroupId(Long groupId) {
        this.groupId = groupId;
    }
}
