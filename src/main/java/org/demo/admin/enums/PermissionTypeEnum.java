package org.demo.admin.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum PermissionTypeEnum {
    UNKNOW("未知",0,true),
    MENU("菜单",1,true),
    API("API",2,true);
    // 私有属性
    private final String description;  // 属性1：描述
    private final int code;            // 属性2：编码
    private final boolean visible;     // 属性3：是否可见
    // 构造方法
    PermissionTypeEnum(String description, int code, boolean visible) {
        this.description = description;
        this.code = code;
        this.visible = visible;
    }
    // Getter 方法
    @JsonValue
    public String getDescription() {
        return description;
    }
    public int getCode() {
        return code;
    }
    public boolean isVisible() {
        return visible;
    }
    // 根据描述找枚举
    public static PermissionTypeEnum fromDescription(String description) {
        for (PermissionTypeEnum permissionTypeEnum : values()) {
            if (permissionTypeEnum.description.equals(description)) {
                return permissionTypeEnum;
            }
        }
        return UNKNOW;   // 找不到时的兜底，也可以抛异常
    }
    // 根据 Code 找枚举
    public static PermissionTypeEnum fromCode(int code) {
        for (PermissionTypeEnum permissionTypeEnum : values()) {
            if (permissionTypeEnum.code == code) {
                return permissionTypeEnum;
            }
        }
        return UNKNOW;
    }
}
