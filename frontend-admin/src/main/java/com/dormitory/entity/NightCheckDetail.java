package com.dormitory.entity;

/**
 * 查寝明细实体类
 */
public class NightCheckDetail {

    private Long id;
    private Long nightCheckId;
    private Long roomId;
    private Long studentId;
    private String status;
    private String remark;

    // 额外显示字段（用于 JOIN 查询展示，非数据库字段）
    private String roomNumber;
    private String studentName;

    public NightCheckDetail() {
    }

    public NightCheckDetail(Long id, Long nightCheckId, Long roomId, Long studentId,
                            String status, String remark) {
        this.id = id;
        this.nightCheckId = nightCheckId;
        this.roomId = roomId;
        this.studentId = studentId;
        this.status = status;
        this.remark = remark;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getNightCheckId() {
        return nightCheckId;
    }

    public void setNightCheckId(Long nightCheckId) {
        this.nightCheckId = nightCheckId;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    @Override
    public String toString() {
        return "NightCheckDetail{" +
                "id=" + id +
                ", nightCheckId=" + nightCheckId +
                ", roomId=" + roomId +
                ", studentId=" + studentId +
                ", status='" + status + '\'' +
                ", remark='" + remark + '\'' +
                ", roomNumber='" + roomNumber + '\'' +
                ", studentName='" + studentName + '\'' +
                '}';
    }
}
