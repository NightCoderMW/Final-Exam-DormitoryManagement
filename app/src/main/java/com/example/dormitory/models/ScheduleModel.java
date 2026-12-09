package com.example.dormitory.models;

/** Firestore model for the `Schedules` collection. A public empty constructor is REQUIRED by Firestore .toObject(). */
public class ScheduleModel {
    private String scheduleId = "";
    private String studentId = "";
    private String studentName = "";
    private String roomId = "";
    private String roomNumber = "";
    private String date = "";
    private String timeSlot = "";
    private String status = "";

    // Required empty constructor for Firestore
    public ScheduleModel() {}

    public ScheduleModel(String scheduleId, String studentId, String studentName, String roomId, String roomNumber, String date, String timeSlot, String status) {
        this.scheduleId = scheduleId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.date = date;
        this.timeSlot = timeSlot;
        this.status = status;
    }

    public String getScheduleId() { return scheduleId; }
    public void setScheduleId(String scheduleId) { this.scheduleId = scheduleId; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
