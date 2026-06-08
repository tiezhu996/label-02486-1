package com.dormitory.entity;

import java.time.LocalDateTime;

/**
 * 宿舍楼实体类
 */
public class Building {

    private Long id;
    private String name;
    private Integer floors;
    private String description;
    private LocalDateTime createdAt;

    public Building() {
    }

    public Building(Long id, String name, Integer floors, String description, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.floors = floors;
        this.description = description;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getFloors() {
        return floors;
    }

    public void setFloors(Integer floors) {
        this.floors = floors;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Building{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", floors=" + floors +
                ", description='" + description + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
