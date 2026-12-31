package org.demo.admin.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 这个枚举类表示用于状态.<br/>
 * 其中:<br/>
 *     DISABLED("禁用",0,true) <br/>
 *     ENABLED("启用",1,true) <br/>
 *     LOCKED("锁定",2,true) <br/>
 */
public enum UserStatusEnum {
    // 常量列表
    DISABLED("禁用",0,true),
    ENABLED("启用",1,true),
    LOCKED("锁定",2,true),
    UNKNOWN("未知",-1,true);
    // 私有属性
    private final String description;  // 属性1：描述
    private final int code;            // 属性2：编码
    private final boolean visible;     // 属性3：是否可见
    // 构造方法
    UserStatusEnum(String description, int code, boolean visible) {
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
    @JsonCreator
    public static UserStatusEnum fromCode(Integer code) {  // 反序列化按 code
        if (code == null) return UNKNOWN;
        for (UserStatusEnum s : values()) {
            if (s.code == code) return s;
        }
        return UNKNOWN;
    }
}