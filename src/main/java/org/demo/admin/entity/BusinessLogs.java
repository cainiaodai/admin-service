package org.demo.admin.entity;

import org.demo.admin.enums.BusinessLogFunctionModuleEnum;
import org.demo.admin.enums.BusinessLogOperationResultEnum;
import org.demo.admin.enums.BusinessLogOperationTypeEnum;
import org.demo.admin.enums.BusinessLogResourceTypeEnum;

import java.time.LocalDateTime;

public class BusinessLogs {
    private Long id;//审计记录的唯一标识
    private Long userId;
    private String username;//操作人
    private String realName;//姓名
    private BusinessLogFunctionModuleEnum functionModuleCode;//功能模块
    private BusinessLogResourceTypeEnum resourceTypeCode;//资源类型，关联字典表 audit_resource_type
    private BusinessLogOperationTypeEnum operationTypeCode;//操作类型：关联字典表 audit_operation_type
    private String operationDetail;//操作内容
    private BusinessLogOperationResultEnum operationResult;//0-失败 1-成功
    private String errorMessage;//失败时的错误信息
    private LocalDateTime operationTime;//操作时间

    public BusinessLogs(Long userId, String username, String realName, BusinessLogFunctionModuleEnum functionModuleCode, BusinessLogResourceTypeEnum resourceTypeCode, BusinessLogOperationTypeEnum operationTypeCode, String operationDetail, BusinessLogOperationResultEnum operationResult, String errorMessage) {
        this.userId = userId;
        this.username = username;
        this.realName = realName;
        this.functionModuleCode = functionModuleCode;
        this.resourceTypeCode = resourceTypeCode;
        this.operationTypeCode = operationTypeCode;
        this.operationDetail = operationDetail;
        this.operationResult = operationResult;
        this.errorMessage = errorMessage;
    }

    public BusinessLogs() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public BusinessLogFunctionModuleEnum getFunctionModuleCode() {
        return functionModuleCode;
    }

    public void setFunctionModuleCode(BusinessLogFunctionModuleEnum functionModuleCode) {
        this.functionModuleCode = functionModuleCode;
    }

    public BusinessLogResourceTypeEnum getResourceTypeCode() {
        return resourceTypeCode;
    }

    public void setResourceTypeCode(BusinessLogResourceTypeEnum resourceTypeCode) {
        this.resourceTypeCode = resourceTypeCode;
    }

    public BusinessLogOperationTypeEnum getOperationTypeCode() {
        return operationTypeCode;
    }

    public void setOperationTypeCode(BusinessLogOperationTypeEnum operationTypeCode) {
        this.operationTypeCode = operationTypeCode;
    }

    public String getOperationDetail() {
        return operationDetail;
    }

    public void setOperationDetail(String operationDetail) {
        this.operationDetail = operationDetail;
    }

    public BusinessLogOperationResultEnum getOperationResult() {
        return operationResult;
    }

    public void setOperationResult(BusinessLogOperationResultEnum operationResult) {
        this.operationResult = operationResult;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public LocalDateTime getOperationTime() {
        return operationTime;
    }

    public void setOperationTime(LocalDateTime operationTime) {
        this.operationTime = operationTime;
    }

}
