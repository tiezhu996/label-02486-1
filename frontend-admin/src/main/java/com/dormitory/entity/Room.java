package com.dormitory.entity;

import java.time.LocalDateTime;

/**
 * 房间实体类
 */
public class Room {

    private Long id;
    private Long buildingId;
    private Integer floor;
    private String roomNumber;
    private Integer capacity;
    private Integer currentCount;
    private String status;
    private LocalDateTime createdAt;

    // 额外显示字段（用于 JOIN 查询展示，非数据库字段）
    private String buildingName;

    public Room() {
    }

    public Room(Long id, Long buildingId, Integer floor, String roomNumber, Integer capacity,
                Integer currentCount, String status, LocalDateTime createdAt) {
        this.id = id;
        this.buildingId = buildingId;
        this.floor = floor;
        this.roomNumber = roomNumber;
        this.capacity = capacity;
        this.currentCount = currentCount;
        this.status = status;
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

    public Integer getFloor() {
        return floor;
    }

    public void setFloor(Integer floor) {
        this.floor = floor;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public Integer getCurrentCount() {
        return currentCount;
    }

    public void setCurrentCount(Integer currentCount) {
        this.currentCount = currentCount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    @Override
    public String toString() {
        return "Room{" +
                "id=" + id +
                ", buildingId=" + buildingId +
                ", floor=" + floor +
                ", roomNumber='" + roomNumber + '\'' +
                ", capacity=" + capacity +
                ", currentCount=" + currentCount +
                ", status='" + status + '\'' +
                ", buildingName='" + buildingName + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
