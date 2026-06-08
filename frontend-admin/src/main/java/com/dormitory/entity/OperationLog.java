package com.dormitory.entity;

import java.time.LocalDateTime;

/**
 * 操作日志实体类
 */
public class OperationLog {

    private Long id;
    private Long userId;
    private String username;
    private String operation;
    private String module;
    private String detail;
    private LocalDateTime createdAt;

    public OperationLog() {
    }

    public OperationLog(Long id, Long userId, String username, String operation,
                        String module, String detail, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.username = username;
        this.operation = operation;
        this.module = module;
        this.detail = detail;
        this.createdAt = createdAt;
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

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public String getModule() {
        return module;
    }

    public void setModule(String module) {
        this.module = module;
    }

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "OperationLog{" +
                "id=" + id +
                ", userId=" + userId +
                ", username='" + username + '\'' +
                ", operation='" + operation + '\'' +
                ", module='" + module + '\'' +
                ", detail='" + detail + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
