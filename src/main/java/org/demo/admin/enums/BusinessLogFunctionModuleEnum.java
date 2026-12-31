package org.demo.admin.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum BusinessLogFunctionModuleEnum {
    UNKNOW(0,"未知"),
    LOGIN(101,"登陆"),
    LOGOUT(102,"登出"),
    ORG_MANAGER(103,"组织结构->组织管理"),
    ORG_GROUP(104,"组织结构->用户组设置"),
    ORG_ONLINE_USERS(105,"组织结构->在线用户"),
    ORG_IMPORT(106,"组织结构->批量导入"),
    ORG_SYNC(107,"组织结构->组织同步"),
    SYS_USER_PERMISSION(108,"系统设置->用户权限设置"),
    SYS_GROUP_PERMISSION(109,"系统设置->用户组权限设置"),
    SYS_NOTICE(110,"系统设置->通知通告");

    private Integer code;
    private String description;

    BusinessLogFunctionModuleEnum(Integer code, String description) {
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
    public static BusinessLogFunctionModuleEnum fromDescription(String description) {
        for (BusinessLogFunctionModuleEnum gender : values()) {
            if (gender.description.equals(description)) {
                return gender;
            }
        }
        return UNKNOW;   // 找不到时的兜底，也可以抛异常
    }
    // 根据 Code 找枚举
    public static BusinessLogFunctionModuleEnum fromCode(int code) {
        for (BusinessLogFunctionModuleEnum gender : values()) {
            if (gender.code == code) {
                return gender;
            }
        }
        return UNKNOW;
    }
}
