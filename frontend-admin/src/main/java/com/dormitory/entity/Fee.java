package com.dormitory.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 费用实体类
 */
public class Fee {

    private Long id;
    private Long studentId;
    private Long roomId;
    private BigDecimal amount;
    private String feeType;
    private String status;
    private String semester;
    private String description;
    private LocalDate dueDate;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;

    // 额外显示字段（用于 JOIN 查询展示，非数据库字段）
    private String studentName;
    private String studentNo;
    private String roomNumber;

    public Fee() {
    }

    public Fee(Long id, Long studentId, Long roomId, BigDecimal amount, String feeType,
               String status, String semester, String description, LocalDate dueDate,
               LocalDateTime createdAt, LocalDateTime paidAt) {
        this.id = id;
        this.studentId = studentId;
        this.roomId = roomId;
        this.amount = amount;
        this.feeType = feeType;
        this.status = status;
        this.semester = semester;
        this.description = description;
        this.dueDate = dueDate;
        this.createdAt = createdAt;
        this.paidAt = paidAt;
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

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getFeeType() {
        return feeType;
    }

    public void setFeeType(String feeType) {
        this.feeType = feeType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    @Override
    public String toString() {
        return "Fee{" +
                "id=" + id +
                ", studentId=" + studentId +
                ", roomId=" + roomId +
                ", amount=" + amount +
                ", feeType='" + feeType + '\'' +
                ", status='" + status + '\'' +
                ", semester='" + semester + '\'' +
                ", description='" + description + '\'' +
                ", dueDate=" + dueDate +
                ", studentName='" + studentName + '\'' +
                ", studentNo='" + studentNo + '\'' +
                ", roomNumber='" + roomNumber + '\'' +
                ", createdAt=" + createdAt +
                ", paidAt=" + paidAt +
                '}';
    }
}
