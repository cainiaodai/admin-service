package org.demo.admin.dto.request.log;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public class QueryLogDTO {
    private Long userId;
    private Integer resourceTypeCode;
    private Integer operationTypeCode;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    public QueryLogDTO() {
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getResourceTypeCode() {
        return resourceTypeCode;
    }

    public void setResourceTypeCode(Integer resourceTypeCode) {
        this.resourceTypeCode = resourceTypeCode;
    }

    public Integer getOperationTypeCode() {
        return operationTypeCode;
    }

    public void setOperationTypeCode(Integer operationTypeCode) {
        this.operationTypeCode = operationTypeCode;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
}
