package com.example.dormitory.activities.student;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dormitory.Constants;
import com.example.dormitory.ProfileHelper;
import com.example.dormitory.R;
import com.example.dormitory.Utils;
import com.example.dormitory.models.MovingInModel;
import com.example.dormitory.models.RoomModel;
import com.example.dormitory.models.ScheduleModel;
import com.example.dormitory.models.StudentModel;
import com.google.firebase.firestore.FirebaseFirestore;

public class StudentDashboardActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private String uid;
    private StudentModel student;
    private TextView tvWelcome, tvRoomStatus, tvRoommateStatus, tvScheduleStatus, tvKeyStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        db = FirebaseFirestore.getInstance();
        uid = Utils.resolveUid(getIntent());

        tvWelcome = findViewById(R.id.tvWelcome);
        tvRoomStatus = findViewById(R.id.tvRoomStatus);
        tvRoommateStatus = findViewById(R.id.tvRoommateStatus);
        tvScheduleStatus = findViewById(R.id.tvScheduleStatus);
        tvKeyStatus = findViewById(R.id.tvKeyStatus);

        findViewById(R.id.cardSelectRoom).setOnClickListener(v -> open(SelectRoomActivity.class));
        findViewById(R.id.cardFindRoommate).setOnClickListener(v -> open(FindRoommateActivity.class));
        findViewById(R.id.cardSelectSchedule).setOnClickListener(v -> open(SelectScheduleActivity.class));
        findViewById(R.id.cardMyStay).setOnClickListener(v -> open(MyStayActivity.class));
        ProfileHelper.attach(this, findViewById(R.id.tvAvatar));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStatus(); // refresh every time we come back from another screen
    }

    /** Explicit Intent that passes the uid and studentId to the next screen. */
    private void open(Class<?> target) {
        Intent intent = new Intent(this, target);
        intent.putExtra(Constants.EXTRA_UID, uid);
        if (student != null) intent.putExtra(Constants.EXTRA_STUDENT_ID, student.getStudentId());
        startActivity(intent);
    }

    private void loadStatus() {
        db.collection(Constants.COL_STUDENTS).document(uid).get().addOnSuccessListener(doc -> {
            student = doc.toObject(StudentModel.class);
            if (student == null) return;

            tvWelcome.setText("Hi, " + student.getName().split(" ")[0]);

            // Room
            if (student.getAssignedRoomId().isEmpty()) {
                tvRoomStatus.setText("Not reserved yet");
            } else {
                db.collection(Constants.COL_ROOMS).document(student.getAssignedRoomId()).get()
                        .addOnSuccessListener(r -> {
                            RoomModel room = r.toObject(RoomModel.class);
                            if (room != null) tvRoomStatus.setText("Room " + room.getRoomNumber() + " (" + room.getType() + ")");
                        });
            }

            // Roommate
            if (!student.getPartnerId().isEmpty()) {
                db.collection(Constants.COL_STUDENTS).whereEqualTo("studentId", student.getPartnerId()).get()
                        .addOnSuccessListener(q -> {
                            if (!q.isEmpty()) tvRoommateStatus.setText(q.getDocuments().get(0).getString("name"));
                        });
            } else if ("Looking".equals(student.getRoommateStatus())) {
                tvRoommateStatus.setText("Looking for a roommate");
            } else {
                tvRoommateStatus.setText("No roommate");
            }

            // Schedule
            db.collection(Constants.COL_SCHEDULES).whereEqualTo("studentId", student.getStudentId()).get()
                    .addOnSuccessListener(q -> {
                        if (q.isEmpty()) {
                            tvScheduleStatus.setText("Not scheduled yet");
                        } else {
                            ScheduleModel s = q.getDocuments().get(0).toObject(ScheduleModel.class);
                            if (s != null) tvScheduleStatus.setText(s.getDate() + " (" + s.getTimeSlot() + ")");
                        }
                    });

            // Key status
            db.collection(Constants.COL_MOVING_IN).whereEqualTo("studentId", student.getStudentId()).get()
                    .addOnSuccessListener(q -> {
                        String key = "Pending";
                        if (!q.isEmpty()) {
                            MovingInModel m = q.getDocuments().get(0).toObject(MovingInModel.class);
                            if (m != null) key = m.getKeyStatus();
                        }
                        Utils.applyBadge(tvKeyStatus, key);
                    });
        });
    }
}
