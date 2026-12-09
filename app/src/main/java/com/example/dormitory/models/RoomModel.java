package com.example.dormitory.models;

/** Firestore model for the `Rooms` collection. A public empty constructor is REQUIRED by Firestore .toObject(). */
public class RoomModel {
    private String roomId = "";
    private String roomNumber = "";
    private String type = "";
    private int capacity;
    private int currentOccupants;
    private String status = "Available";
    private String genderLock = "None";

    // Required empty constructor for Firestore
    public RoomModel() {}

    public RoomModel(String roomId, String roomNumber, String type, int capacity, int currentOccupants, String status, String genderLock) {
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.type = type;
        this.capacity = capacity;
        this.currentOccupants = currentOccupants;
        this.status = status;
        this.genderLock = genderLock;
    }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public int getCurrentOccupants() { return currentOccupants; }
    public void setCurrentOccupants(int currentOccupants) { this.currentOccupants = currentOccupants; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getGenderLock() { return genderLock; }
    public void setGenderLock(String genderLock) { this.genderLock = genderLock; }
}
