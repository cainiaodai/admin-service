package org.demo.admin.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum BusinessLogResourceTypeEnum {
    UNKNOW(0,"未知"),
    AUTH(1000, "身份认证"),//包括登陆、登出
    USER_OPERATION(2000, "用户操作"),//包括创建用户、删除用户、修改用户、启用用户、禁用用户、解锁用户、重置用户密码、查询在线用户列表，强退在线用户操作
    DEPT_OPERATION(3000, "部门操作"),//包括创建部门、删除部门、修改部门、添加部门成员、移除部门成员操作
    GROUP_OPERATION(4000, "用户组操作"),//包括创建用户组、删除用户组、修改用户组、添加组成员、移除组成员
    PERMISSION_OPERATION(5000, "权限操作"),//包括修改用户权限、修改用户组权限
    SYNC_OPERATION(6000, "同步操作");

    private Integer code;
    private String description;

    BusinessLogResourceTypeEnum(Integer code, String description) {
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
    public static BusinessLogResourceTypeEnum fromDescription(String description) {
        for (BusinessLogResourceTypeEnum gender : values()) {
            if (gender.description.equals(description)) {
                return gender;
            }
        }
        return UNKNOW;   // 找不到时的兜底，也可以抛异常
    }
    // 根据 Code 找枚举
    public static BusinessLogResourceTypeEnum fromCode(int code) {
        for (BusinessLogResourceTypeEnum gender : values()) {
            if (gender.code == code) {
                return gender;
            }
        }
        return UNKNOW;
    }
}
