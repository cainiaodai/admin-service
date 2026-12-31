package org.demo.admin.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 用于描述用户性别的枚举类.<br/>
 * 其中:<br/>
 *     UNKNOW("未知",0,true)<br/>
 *     MAN("男",1,true)<br/>
 *     WOMAN("女",2,true)<br/>
 */
public enum UserGenderEnum {
    UNKNOW("未知",0,true),
    MAN("男",1,true),
    WOMAN("女",2,true);
    // 私有属性
    private final String description;  // 属性1：描述
    private final int code;            // 属性2：编码
    private final boolean visible;     // 属性3：是否可见
    // 构造方法
    UserGenderEnum(String description, int code, boolean visible) {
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
    public static UserGenderEnum fromDescription(String description) {
        for (UserGenderEnum gender : values()) {
            if (gender.description.equals(description)) {
                return gender;
            }
        }
        return UNKNOW;   // 找不到时的兜底，也可以抛异常
    }
    // 根据 Code 找枚举
    public static UserGenderEnum fromCode(int code) {
        for (UserGenderEnum gender : values()) {
            if (gender.code == code) {
                return gender;
            }
        }
        return UNKNOW;
    }
}