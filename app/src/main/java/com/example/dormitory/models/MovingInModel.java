package com.example.dormitory.models;

/** Firestore model for the `MovingIns` collection. A public empty constructor is REQUIRED by Firestore .toObject(). */
public class MovingInModel {
    private String movingInId = "";
    private String scheduleId = "";
    private String studentId = "";
    private String roomId = "";
    private String date = "";
    private String keyStatus = "";
    private int conditionScore;
    private String roomCondition = "";
    private String facilityChecklist = "";
    private String damageNote = "";

    // Required empty constructor for Firestore
    public MovingInModel() {}

    public MovingInModel(String movingInId, String scheduleId, String studentId, String roomId, String date, String keyStatus, int conditionScore, String roomCondition, String facilityChecklist, String damageNote) {
        this.movingInId = movingInId;
        this.scheduleId = scheduleId;
        this.studentId = studentId;
        this.roomId = roomId;
        this.date = date;
        this.keyStatus = keyStatus;
        this.conditionScore = conditionScore;
        this.roomCondition = roomCondition;
        this.facilityChecklist = facilityChecklist;
        this.damageNote = damageNote;
    }

    public String getMovingInId() { return movingInId; }
    public void setMovingInId(String movingInId) { this.movingInId = movingInId; }
    public String getScheduleId() { return scheduleId; }
    public void setScheduleId(String scheduleId) { this.scheduleId = scheduleId; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getKeyStatus() { return keyStatus; }
    public void setKeyStatus(String keyStatus) { this.keyStatus = keyStatus; }
    public int getConditionScore() { return conditionScore; }
    public void setConditionScore(int conditionScore) { this.conditionScore = conditionScore; }
    public String getRoomCondition() { return roomCondition; }
    public void setRoomCondition(String roomCondition) { this.roomCondition = roomCondition; }
    public String getFacilityChecklist() { return facilityChecklist; }
    public void setFacilityChecklist(String facilityChecklist) { this.facilityChecklist = facilityChecklist; }
    public String getDamageNote() { return damageNote; }
    public void setDamageNote(String damageNote) { this.damageNote = damageNote; }
}
