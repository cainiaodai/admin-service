package org.demo.admin.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum Language {
    UNKNOW("未知",0,true),
    EN_ZH("英语",1,true),
    CN_ZH("简体中文",2,true);
    // 私有属性
    private final String description;  // 属性1：描述
    private final int code;            // 属性2：编码
    private final boolean visible;     // 属性3：是否可见
    // 构造方法
    Language(String description, int code, boolean visible) {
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
    public static Language fromDescription(String description) {
        for (Language language : values()) {
            if (language.description.equals(description)) {
                return language;
            }
        }
        return UNKNOW;   // 找不到时的兜底，也可以抛异常
    }
    // 根据 Code 找枚举
    public static Language fromCode(int code) {
        for (Language language : values()) {
            if (language.code == code) {
                return language;
            }
        }
        return UNKNOW;
    }
}
