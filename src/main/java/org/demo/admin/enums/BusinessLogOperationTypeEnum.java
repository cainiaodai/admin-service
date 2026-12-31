package org.demo.admin.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum BusinessLogOperationTypeEnum {
    UNKNOW(0,"未知"),
    LOGIN(1001, "登陆"),
    LOGOUT(1002, "登出"),
    CREATE_USER(2001, "创建用户"),
    DELETE_USER(2002, "删除用户"),
    UPDATE_USER(2003, "更新用户"),
    DISABLE_USER(2004, "禁用用户"),
    ENABLE_USER(2005, "启用用户"),
    UNLOCK_USER(2006, "解锁用户"),
    RESET_USER_PASSWORD(2007, "重置用户密码"),
    QUERY_ONLINE_USERS(2008, "查询在线用户"),
    TICK_ONLINE_USER(2009, "强退在线用户"),
    CREATE_DEPT(3001, "创建部门"),
    DELETE_DEPT(3002, "删除部门"),
    UPDATE_DEPT(3003, "更新部门"),
    ADD_DEPT_MEMBERS(3004, "添加部门成员"),
    REMOVE_DEPT_MEMBERS(3005, "移除部门成员"),
    CREATE_GROUP(4001, "创建用户组"),
    DELETE_GROUP(4002, "删除用户组"),
    UPDATE_GROUP(4003, "更新用户组"),
    ADD_GROUP_MEMBERS(4004, "添加组成员"),
    REMOVE_GROUP_MEMBERS(4005, "移除组成员"),
    UPDATE_USER_PERMISSION(5001, "修改用户权限"),
    UPDATE_GROUP_PERMISSION(5002, "修改用户组权限");

    private Integer code;
    private String description;

    BusinessLogOperationTypeEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }
    @JsonValue
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
    // 根据描述找枚举
    public static BusinessLogOperationTypeEnum fromDescription(String description) {
        for (BusinessLogOperationTypeEnum gender : values()) {
            if (gender.description.equals(description)) {
                return gender;
            }
        }
        return UNKNOW;   // 找不到时的兜底，也可以抛异常
    }
    // 根据 Code 找枚举
    public static BusinessLogOperationTypeEnum fromCode(int code) {
        for (BusinessLogOperationTypeEnum gender : values()) {
            if (gender.code == code) {
                return gender;
            }
        }
        return UNKNOW;
    }
}
