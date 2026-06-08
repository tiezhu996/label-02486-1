package com.dormitory.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 卫生检查实体类
 */
public class HygieneInspection {

    private Long id;
    private Long roomId;
    private Long inspectorId;
    private LocalDate checkDate;
    private Integer score;
    private Integer cleanliness;
    private Integer tidiness;
    private Integer ventilation;
    private Integer safety;
    private String remark;
    private LocalDateTime createdAt;

    // 额外显示字段（用于 JOIN 查询展示，非数据库字段）
    private String roomNumber;
    private String buildingName;
    private String inspectorName;

    public HygieneInspection() {
    }

    public HygieneInspection(Long id, Long roomId, Long inspectorId, LocalDate checkDate,
                             Integer score, Integer cleanliness, Integer tidiness, Integer ventilation,
                             Integer safety, String remark, LocalDateTime createdAt) {
        this.id = id;
        this.roomId = roomId;
        this.inspectorId = inspectorId;
        this.checkDate = checkDate;
        this.score = score;
        this.cleanliness = cleanliness;
        this.tidiness = tidiness;
        this.ventilation = ventilation;
        this.safety = safety;
        this.remark = remark;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public Long getInspectorId() {
        return inspectorId;
    }

    public void setInspectorId(Long inspectorId) {
        this.inspectorId = inspectorId;
    }

    public LocalDate getCheckDate() {
        return checkDate;
    }

    public void setCheckDate(LocalDate checkDate) {
        this.checkDate = checkDate;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public Integer getCleanliness() {
        return cleanliness;
    }

    public void setCleanliness(Integer cleanliness) {
        this.cleanliness = cleanliness;
    }

    public Integer getTidiness() {
        return tidiness;
    }

    public void setTidiness(Integer tidiness) {
        this.tidiness = tidiness;
    }

    public Integer getVentilation() {
        return ventilation;
    }

    public void setVentilation(Integer ventilation) {
        this.ventilation = ventilation;
    }

    public Integer getSafety() {
        return safety;
    }

    public void setSafety(Integer safety) {
        this.safety = safety;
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

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getBuildingName() {
        return buildingName;
    }

    public void setBuildingName(String buildingName) {
        this.buildingName = buildingName;
    }

    public String getInspectorName() {
        return inspectorName;
    }

    public void setInspectorName(String inspectorName) {
        this.inspectorName = inspectorName;
    }

    @Override
    public String toString() {
        return "HygieneInspection{" +
                "id=" + id +
                ", roomId=" + roomId +
                ", inspectorId=" + inspectorId +
                ", checkDate=" + checkDate +
                ", score=" + score +
                ", cleanliness=" + cleanliness +
                ", tidiness=" + tidiness +
                ", ventilation=" + ventilation +
                ", safety=" + safety +
                ", remark='" + remark + '\'' +
                ", roomNumber='" + roomNumber + '\'' +
                ", buildingName='" + buildingName + '\'' +
                ", inspectorName='" + inspectorName + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
