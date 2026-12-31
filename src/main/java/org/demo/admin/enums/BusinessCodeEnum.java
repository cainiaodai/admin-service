package org.demo.admin.enums;

public enum BusinessCodeEnum {
    // ========== 成功 ==========
    SUCCESS(200, "操作成功"),

    // ========== 400xx 客户端参数类 ==========
    PARAM_ERROR(40000, "请求参数错误"),
    PARAM_MISSING(40001, "缺少必填参数"),
    PARAM_FORMAT_ERROR(40002, "参数格式不正确"),
    PARAM_OUT_OF_RANGE(40003, "参数值超出允许范围"),
    BODY_PARSE_ERROR(40010, "请求数据格式错误"),
    METHOD_NOT_ALLOWED(40500, "请求方式不允许"),

    // ========== 401xx 认证类 ==========
    UNAUTHORIZED(40100, "未登录或登录已过期"),
    SESSION_EXPIRED(40101, "登录凭证已过期，请重新登录"),
    SESSION_INVALID(40102, "登录凭证无效"),
    BAD_CREDENTIALS(40103, "用户名或密码错误"),
    ACCOUNT_LOCKED(40104, "账户被锁定，请稍后再试"),
    ACCOUNT_DISABLED(40105, "账户被禁用"),
    CAPTCHA_ERROR(40106, "验证码错误或已过期"),
    SESSION_KICKED(40107, "账户已在其他设备登录"),

    // ========== 403xx 权限类 ==========
    FORBIDDEN(40300, "没有操作权限"),
    RESOURCE_FORBIDDEN(40301, "无权操作该资源"),
    IP_RESTRICTED(40302, "访问来源受限"),
    PERMISSION_CHANGED(40303, "权限已变更，请重新登录"),

    // ========== 404xx 资源类 ==========

    // ========== 405xx 认证类 ==========

    // ========== 406xx 用户类 ==========
    USER_NOT_FOUND(40601,"用户不存在"),
    USER_EXIST(40602,"用户已存在"),
    USER_IN_OTHER_GROUP(40603,"用户已加入其它用户组"),
    USER_ENABLE(40604,"用户处于启用状态"),
    // ========== 407xx 部门类 ==========
    DEPT_EXIST(40701,"部门已存在"),
    DEPT_NOT_FOUND(40702,"部门不存在"),
    PARENT_DEPT_NOT_FOUND(40703,"父部门不存在"),
    CHILD_DEPT_EXIST(40704,"子部门存在"),
    DEPT_MEMBER_EXIST(40705,"当前部门还有成员存在"),


    // ========== 408xx 用户组类 ==========
    GROUP_EXISTS(40801,"用户组已存在"),
    GROUP_NOT_FOUND(40802,"用户组不存在"),
    GROUP_MEMBER_EXISTS(40803,"当前组存在组成员"),

    // ========== 409xx 业务冲突类 ==========


    // ========== 429xx 限流类 ==========
    RATE_LIMITED(42900, "请求过于频繁，请稍后再试"),
    SMS_RATE_LIMITED(42901, "验证码发送过于频繁，请稍后再试"),

    // ========== 500xx 服务端错误 ==========
    SYSTEM_ERROR(50000, "系统繁忙，请稍后再试"),
    DB_ERROR(50001, "数据处理失败"),

    // ========== 503xx 依赖服务类 ==========
    SERVICE_UNAVAILABLE(50300, "服务维护中，请稍后再试"),
    THIRD_PARTY_ERROR(50301, "外部服务异常"),
    DOWNSTREAM_TIMEOUT(50400, "服务响应超时");

    // 私有属性
    private final String description;  // 属性1：描述
    private final int code;            // 属性2：编码

    // 构造方法
    BusinessCodeEnum(int code, String description) {
        this.description = description;
        this.code = code;
    }

    // Getter 方法
    public String getDescription() {
        return description;
    }
    public int getCode() {
        return code;
    }
}
