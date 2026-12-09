package com.example.dormitory.models;

/** Firestore model for the `MovingOuts` collection. A public empty constructor is REQUIRED by Firestore .toObject(). */
public class MovingOutModel {
    private String movingOutId = "";
    private String movingInId = "";
    private String studentId = "";
    private String roomId = "";
    private String date = "";
    private String keyStatus = "";
    private int conditionScore;
    private String roomCondition = "";
    private String damageNote = "";

    // Required empty constructor for Firestore
    public MovingOutModel() {}

    public MovingOutModel(String movingOutId, String movingInId, String studentId, String roomId, String date, String keyStatus, int conditionScore, String roomCondition, String damageNote) {
        this.movingOutId = movingOutId;
        this.movingInId = movingInId;
        this.studentId = studentId;
        this.roomId = roomId;
        this.date = date;
        this.keyStatus = keyStatus;
        this.conditionScore = conditionScore;
        this.roomCondition = roomCondition;
        this.damageNote = damageNote;
    }

    public String getMovingOutId() { return movingOutId; }
    public void setMovingOutId(String movingOutId) { this.movingOutId = movingOutId; }
    public String getMovingInId() { return movingInId; }
    public void setMovingInId(String movingInId) { this.movingInId = movingInId; }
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
    public String getDamageNote() { return damageNote; }
    public void setDamageNote(String damageNote) { this.damageNote = damageNote; }
}
