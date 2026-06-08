package com.dormitory.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 查寝记录实体类
 */
public class NightCheck {

    private Long id;
    private Long buildingId;
    private LocalDate checkDate;
    private Long checkerId;
    private String remark;
    private LocalDateTime createdAt;

    // 额外显示字段（用于 JOIN 查询展示，非数据库字段）
    private String buildingName;
    private String checkerName;

    public NightCheck() {
    }

    public NightCheck(Long id, Long buildingId, LocalDate checkDate, Long checkerId,
                      String remark, LocalDateTime createdAt) {
        this.id = id;
        this.buildingId = buildingId;
        this.checkDate = checkDate;
        this.checkerId = checkerId;
        this.remark = remark;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBuildingId() {
        return buildingId;
    }

    public void setBuildingId(Long buildingId) {
        this.buildingId = buildingId;
    }

    public LocalDate getCheckDate() {
        return checkDate;
    }

    public void setCheckDate(LocalDate checkDate) {
        this.checkDate = checkDate;
    }

    public Long getCheckerId() {
        return checkerId;
    }

    public void setCheckerId(Long checkerId) {
        this.checkerId = checkerId;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getBuildingName() {
        return buildingName;
    }

    public void setBuildingName(String buildingName) {
        this.buildingName = buildingName;
    }

    public String getCheckerName() {
        return checkerName;
    }

    public void setCheckerName(String checkerName) {
        this.checkerName = checkerName;
    }

    @Override
    public String toString() {
        return "NightCheck{" +
                "id=" + id +
                ", buildingId=" + buildingId +
                ", checkDate=" + checkDate +
                ", checkerId=" + checkerId +
                ", remark='" + remark + '\'' +
                ", buildingName='" + buildingName + '\'' +
                ", checkerName='" + checkerName + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
