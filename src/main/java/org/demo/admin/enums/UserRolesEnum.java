package org.demo.admin.enums;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 这个枚举类用于表示用户角色。<br/>
 * 其中:<br/>
 *     ADMINISTRATOR("管理员",0,true),<br/>
 *     NORMALUSER("普通用户",1,true);<br/>
 */
public enum UserRolesEnum {
    // 常量列表
    ADMINISTRATOR("管理员",1,true),
    NORMALUSER("普通用户",0,true),
    UNKNOWN("未知",-1,true);
    // 私有属性
    private final String description;  // 属性1：描述
    private final int code;            // 属性2：编码
    private final boolean visible;     // 属性3：是否可见
    // 构造方法
    UserRolesEnum(String description, int code, boolean visible) {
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
    public static UserRolesEnum fromCode(Integer code) {  // 反序列化按 code
        if (code == null) return UNKNOWN;
        for (UserRolesEnum s : values()) {
            if (s.code == code) return s;
        }
        return UNKNOWN;
    }
}
