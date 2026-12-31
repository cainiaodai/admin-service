package org.demo.admin.dto.request.user;

/**
 * 该DTO用于查询指定用户详情
 * 请求格式:</br>
 * {</br>
 * &nbsp;&nbsp;&nbsp;&nbsp;"id": 要查询详情的用户id</br>
 * }</br>
 */
public class QueryUserDetailDTO {
    private Long id;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
