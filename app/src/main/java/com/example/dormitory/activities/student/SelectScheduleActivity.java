package com.example.dormitory.activities.student;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dormitory.Constants;
import com.example.dormitory.R;
import com.example.dormitory.Utils;
import com.example.dormitory.models.RoomModel;
import com.example.dormitory.models.ScheduleModel;
import com.example.dormitory.models.StudentModel;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class SelectScheduleActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private String uid;
    private StudentModel me;
    private RoomModel room;

    private TextView tvRoomInfo;
    private EditText etDate;
    private Spinner spTimeSlot;
    private Button btnConfirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_schedule);

        db = FirebaseFirestore.getInstance();
        uid = Utils.resolveUid(getIntent());

        tvRoomInfo = findViewById(R.id.tvRoomInfo);
        etDate = findViewById(R.id.etDate);
        spTimeSlot = findViewById(R.id.spTimeSlot);
        btnConfirm = findViewById(R.id.btnConfirm);

        Utils.setupSpinner(this, spTimeSlot, Constants.TIME_SLOTS);
        etDate.setOnClickListener(v -> Utils.showDatePicker(this, etDate));
        btnConfirm.setOnClickListener(v -> confirmSchedule());
        btnConfirm.setEnabled(false);

        loadData();
    }

    private void loadData() {
        db.collection(Constants.COL_STUDENTS).document(uid).get().addOnSuccessListener(doc -> {
            me = doc.toObject(StudentModel.class);
            if (me == null) return;

            if (me.getAssignedRoomId().isEmpty()) {
                tvRoomInfo.setText("You have not reserved a room yet");
                return;
            }
            db.collection(Constants.COL_ROOMS).document(me.getAssignedRoomId()).get().addOnSuccessListener(r -> {
                room = r.toObject(RoomModel.class);
                if (room != null) {
                    tvRoomInfo.setText("Room " + room.getRoomNumber() + " (" + room.getType() + ")");
                    btnConfirm.setEnabled(true);
                }
            });
        });
    }

    private void confirmSchedule() {
        final String date = etDate.getText().toString().trim();
        final String slot = spTimeSlot.getSelectedItem().toString();
        if (date.isEmpty()) {
            etDate.setError("Choose a date");
            Utils.toast(this, "Please choose an arrival date");
            return;
        }
        if (me == null || room == null) return;

        btnConfirm.setEnabled(false);

        // 1) Availability check: count bookings on the same date + slot (excluding my own)
        db.collection(Constants.COL_SCHEDULES).whereEqualTo("date", date).get().addOnSuccessListener(query -> {
            int taken = 0;
            for (DocumentSnapshot d : query.getDocuments()) {
                ScheduleModel s = d.toObject(ScheduleModel.class);
                if (s != null && slot.equals(s.getTimeSlot()) && !me.getStudentId().equals(s.getStudentId())) taken++;
            }
            if (taken >= Constants.MAX_BOOKINGS_PER_SLOT) {
                btnConfirm.setEnabled(true);
                Utils.toast(this, "That slot is full. Please choose another time.");
                return;
            }
            saveSchedule(date, slot);
        }).addOnFailureListener(e -> {
            btnConfirm.setEnabled(true);
            Utils.toast(this, "Error: " + e.getMessage());
        });
    }

    /** 2) Re-schedule if I already booked, otherwise create a new Schedules document. */
    private void saveSchedule(final String date, final String slot) {
        db.collection(Constants.COL_SCHEDULES).whereEqualTo("studentId", me.getStudentId()).get()
                .addOnSuccessListener(query -> {
                    if (!query.isEmpty()) {
                        DocumentSnapshot existing = query.getDocuments().get(0);
                        ScheduleModel old = existing.toObject(ScheduleModel.class);
                        if (old != null && "Completed".equals(old.getStatus())) {
                            btnConfirm.setEnabled(true);
                            Utils.toast(this, "You have already moved in");
                            return;
                        }
                        existing.getReference().update("date", date, "timeSlot", slot, "roomId", room.getRoomId(),
                                        "roomNumber", room.getRoomNumber())
                                .addOnSuccessListener(u -> done("Schedule updated"))
                                .addOnFailureListener(e -> failed(e.getMessage()));
                    } else {
                        String id = "SCH-" + System.currentTimeMillis();
                        ScheduleModel s = new ScheduleModel(id, me.getStudentId(), me.getName(), room.getRoomId(),
                                room.getRoomNumber(), date, slot, "Booked");
                        db.collection(Constants.COL_SCHEDULES).document(id).set(s)
                                .addOnSuccessListener(u -> done("Schedule confirmed"))
                                .addOnFailureListener(e -> failed(e.getMessage()));
                    }
                })
                .addOnFailureListener(e -> failed(e.getMessage()));
    }

    private void done(String message) {
        Utils.toast(this, message);
        finish();
    }

    private void failed(String message) {
        btnConfirm.setEnabled(true);
        Utils.toast(this, "Failed: " + message);
    }
}
