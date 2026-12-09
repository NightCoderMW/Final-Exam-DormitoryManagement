package com.example.dormitory.models;

/** Firestore model for the `Students` collection. A public empty constructor is REQUIRED by Firestore .toObject(). */
public class StudentModel {
    private String uid = "";
    private String studentId = "";
    private String name = "";
    private String email = "";
    private String phone = "";
    private String major = "";
    private String batch = "";
    private String gender = "";
    private String role = "Student";
    private int stayDuration = 6;
    private String assignedRoomId = "";
    private String roommateStatus = "None";
    private String partnerId = "";
    private String roommatePrefs = "";

    // Required empty constructor for Firestore
    public StudentModel() {}

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }
    public String getBatch() { return batch; }
    public void setBatch(String batch) { this.batch = batch; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public int getStayDuration() { return stayDuration; }
    public void setStayDuration(int stayDuration) { this.stayDuration = stayDuration; }
    public String getAssignedRoomId() { return assignedRoomId; }
    public void setAssignedRoomId(String assignedRoomId) { this.assignedRoomId = assignedRoomId; }
    public String getRoommateStatus() { return roommateStatus; }
    public void setRoommateStatus(String roommateStatus) { this.roommateStatus = roommateStatus; }
    public String getPartnerId() { return partnerId; }
    public void setPartnerId(String partnerId) { this.partnerId = partnerId; }
    public String getRoommatePrefs() { return roommatePrefs; }
    public void setRoommatePrefs(String roommatePrefs) { this.roommatePrefs = roommatePrefs; }
}
