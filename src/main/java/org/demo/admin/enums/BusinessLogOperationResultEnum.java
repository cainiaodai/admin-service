package org.demo.admin.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum BusinessLogOperationResultEnum {
    FAILED(0,"失败"),
    SUCCESS(1,"成功");

    private Integer code;
    private String description;

    BusinessLogOperationResultEnum(Integer code, String description) {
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
}
