package com.dormitory.entity;

import java.time.LocalDateTime;

/**
 * 报修请求实体类
 */
public class RepairRequest {

    private Long id;
    private Long studentId;
    private Long roomId;
    private String title;
    private String description;
    private String status;
    private Long maintenanceUserId;
    private String priority;
    private LocalDateTime createdAt;
    private LocalDateTime assignedAt;
    private LocalDateTime completedAt;
    private String feedback;
    private Integer rating;

    // 额外显示字段（用于 JOIN 查询展示，非数据库字段）
    private String studentName;
    private String roomNumber;
    private String maintenanceName;

    public RepairRequest() {
    }

    public RepairRequest(Long id, Long studentId, Long roomId, String title, String description,
                         String status, Long maintenanceUserId, String priority,
                         LocalDateTime createdAt, LocalDateTime assignedAt, LocalDateTime completedAt,
                         String feedback, Integer rating) {
        this.id = id;
        this.studentId = studentId;
        this.roomId = roomId;
        this.title = title;
        this.description = description;
        this.status = status;
        this.maintenanceUserId = maintenanceUserId;
        this.priority = priority;
        this.createdAt = createdAt;
        this.assignedAt = assignedAt;
        this.completedAt = completedAt;
        this.feedback = feedback;
        this.rating = rating;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getMaintenanceUserId() {
        return maintenanceUserId;
    }

    public void setMaintenanceUserId(Long maintenanceUserId) {
        this.maintenanceUserId = maintenanceUserId;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }

    public void setAssignedAt(LocalDateTime assignedAt) {
        this.assignedAt = assignedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getMaintenanceName() {
        return maintenanceName;
    }

    public void setMaintenanceName(String maintenanceName) {
        this.maintenanceName = maintenanceName;
    }

    @Override
    public String toString() {
        return "RepairRequest{" +
                "id=" + id +
                ", studentId=" + studentId +
                ", roomId=" + roomId +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", status='" + status + '\'' +
                ", maintenanceUserId=" + maintenanceUserId +
                ", priority='" + priority + '\'' +
                ", studentName='" + studentName + '\'' +
                ", roomNumber='" + roomNumber + '\'' +
                ", maintenanceName='" + maintenanceName + '\'' +
                ", createdAt=" + createdAt +
                ", assignedAt=" + assignedAt +
                ", completedAt=" + completedAt +
                ", feedback='" + feedback + '\'' +
                ", rating=" + rating +
                '}';
    }
}
