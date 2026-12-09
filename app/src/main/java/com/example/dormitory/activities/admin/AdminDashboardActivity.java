package com.example.dormitory.activities.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dormitory.Constants;
import com.example.dormitory.ProfileHelper;
import com.example.dormitory.R;
import com.example.dormitory.Utils;
import com.example.dormitory.models.RoomModel;
import com.example.dormitory.models.ScheduleModel;
import com.example.dormitory.models.StudentModel;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class AdminDashboardActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private TextView tvTotalStudents, tvAvailable, tvOccupied, tvToday;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        db = FirebaseFirestore.getInstance();
        tvTotalStudents = findViewById(R.id.tvTotalStudents);
        tvAvailable = findViewById(R.id.tvAvailable);
        tvOccupied = findViewById(R.id.tvOccupied);
        tvToday = findViewById(R.id.tvToday);

        findViewById(R.id.btnManageStudents).setOnClickListener(v -> startActivity(new Intent(this, ManageStudentActivity.class)));
        findViewById(R.id.btnManageRooms).setOnClickListener(v -> startActivity(new Intent(this, ManageRoomActivity.class)));
        findViewById(R.id.btnManageSchedules).setOnClickListener(v -> startActivity(new Intent(this, ManageScheduleActivity.class)));
        // The inspection screen is opened from a schedule item, so we go through the schedule list.
        findViewById(R.id.btnInspection).setOnClickListener(v -> {
            Utils.toast(this, "Tap a schedule and choose \"Inspect\"");
            startActivity(new Intent(this, ManageScheduleActivity.class));
        });
        ProfileHelper.attach(this, findViewById(R.id.tvAvatar));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSummary();
    }

    private void loadSummary() {
        // Student count (exclude admins)
        db.collection(Constants.COL_STUDENTS).get().addOnSuccessListener(q -> {
            int count = 0;
            for (DocumentSnapshot d : q.getDocuments()) {
                StudentModel s = d.toObject(StudentModel.class);
                if (s != null && Constants.ROLE_STUDENT.equals(s.getRole())) count++;
            }
            tvTotalStudents.setText(String.valueOf(count));
        });

        // Available vs Occupied rooms
        db.collection(Constants.COL_ROOMS).get().addOnSuccessListener(q -> {
            int available = 0, occupied = 0;
            for (DocumentSnapshot d : q.getDocuments()) {
                RoomModel r = d.toObject(RoomModel.class);
                if (r == null) continue;
                if ("Available".equals(r.getStatus())) available++; else occupied++;
            }
            tvAvailable.setText(String.valueOf(available));
            tvOccupied.setText(String.valueOf(occupied));
        });

        // Today's Moving In schedules
        db.collection(Constants.COL_SCHEDULES).whereEqualTo("date", Utils.today()).get().addOnSuccessListener(q -> {
            if (q.isEmpty()) {
                tvToday.setText("No schedules today.");
                return;
            }
            StringBuilder sb = new StringBuilder();
            for (DocumentSnapshot d : q.getDocuments()) {
                ScheduleModel s = d.toObject(ScheduleModel.class);
                if (s != null) {
                    sb.append(s.getTimeSlot()).append("  -  ").append(s.getStudentName())
                            .append(" (Room ").append(s.getRoomNumber()).append(")\n");
                }
            }
            tvToday.setText(sb.toString().trim());
        });
    }
}
