package org.demo.admin.exception;

import org.demo.admin.enums.BusinessCodeEnum;

public class BusinessException extends RuntimeException{
    private static final long serialVersionUID = 1L;

    private final int code;
    private final String message;

    // 构造方法1：手动传入错误码和消息
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    // 构造方法2：通过枚举传入（推荐）
    public BusinessException(BusinessCodeEnum businessCodeEnum) {
        super(businessCodeEnum.getDescription());
        this.code = businessCodeEnum.getCode();
        this.message = businessCodeEnum.getDescription();
    }

    // 构造方法3：枚举 + 自定义消息（覆盖默认消息）
    public BusinessException(BusinessCodeEnum businessCodeEnum, String customMessage) {
        super(customMessage);
        this.code = businessCodeEnum.getCode();
        this.message = businessCodeEnum.getDescription();
    }

    // 构造方法4：枚举 + 原始异常（异常链）
    public BusinessException(BusinessCodeEnum businessCodeEnum, Throwable cause) {
        super(businessCodeEnum.getDescription(), cause);
        this.code = businessCodeEnum.getCode();
        this.message = businessCodeEnum.getDescription();
    }

    public int getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
}