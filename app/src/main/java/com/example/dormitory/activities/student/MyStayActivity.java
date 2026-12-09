package com.example.dormitory.activities.student;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dormitory.Constants;
import com.example.dormitory.R;
import com.example.dormitory.Utils;
import com.example.dormitory.models.MovingInModel;
import com.example.dormitory.models.MovingOutModel;
import com.example.dormitory.models.ScheduleModel;
import com.example.dormitory.models.StudentModel;
import com.google.firebase.firestore.FirebaseFirestore;

public class MyStayActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private String uid;
    private StudentModel me;

    private TextView tvScheduleInfo, tvInspection, tvKeyBadge, tvMoveOutInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_stay);

        db = FirebaseFirestore.getInstance();
        uid = Utils.resolveUid(getIntent());

        tvScheduleInfo = findViewById(R.id.tvScheduleInfo);
        tvInspection = findViewById(R.id.tvInspection);
        tvKeyBadge = findViewById(R.id.tvKeyBadge);
        tvMoveOutInfo = findViewById(R.id.tvMoveOutInfo);
        Utils.applyBadge(tvKeyBadge, "Pending");

        // Implicit Intents: WhatsApp / Email to the admin
        findViewById(R.id.btnContactAdmin).setOnClickListener(v -> Utils.openWhatsApp(this,
                Constants.ADMIN_WHATSAPP, "Hello Admin, this is " + studentLabel() + ". I need help regarding my dorm room."));
        findViewById(R.id.btnEmailAdmin).setOnClickListener(v -> Utils.sendEmail(this,
                Constants.ADMIN_EMAIL, "Dormitory help - " + studentLabel(),
                "Hello Admin,\n\nI need help regarding my dorm room.\n\nThank you."));
        findViewById(R.id.btnRequestMoveOut).setOnClickListener(v -> Utils.openWhatsApp(this,
                Constants.ADMIN_WHATSAPP, "Hello Admin, this is " + studentLabel()
                        + ". I would like to request Moving Out from my room."));

        loadData();
    }

    private String studentLabel() {
        return me == null ? "a student" : me.getName() + " (" + me.getStudentId() + ")";
    }

    private void loadData() {
        db.collection(Constants.COL_STUDENTS).document(uid).get().addOnSuccessListener(doc -> {
            me = doc.toObject(StudentModel.class);
            if (me == null) return;
            final String nim = me.getStudentId();

            db.collection(Constants.COL_SCHEDULES).whereEqualTo("studentId", nim).get().addOnSuccessListener(q -> {
                if (q.isEmpty()) {
                    tvScheduleInfo.setText("No schedule yet. Choose one from Select Schedule.");
                } else {
                    ScheduleModel s = q.getDocuments().get(0).toObject(ScheduleModel.class);
                    if (s != null) {
                        tvScheduleInfo.setText("Room " + s.getRoomNumber() + "\n" + s.getDate() + " | " + s.getTimeSlot()
                                + "\nStatus: " + s.getStatus());
                    }
                }
            });

            db.collection(Constants.COL_MOVING_IN).whereEqualTo("studentId", nim).get().addOnSuccessListener(q -> {
                if (q.isEmpty()) return;
                MovingInModel m = q.getDocuments().get(0).toObject(MovingInModel.class);
                if (m == null) return;
                String text = "Condition: " + m.getRoomCondition() + " (" + m.getConditionScore() + "%)"
                        + "\nFacilities: " + m.getFacilityChecklist();
                if (!m.getDamageNote().isEmpty()) text += "\nDamage note: " + m.getDamageNote();
                tvInspection.setText(text);
                Utils.applyBadge(tvKeyBadge, m.getKeyStatus());
            });

            db.collection(Constants.COL_MOVING_OUT).whereEqualTo("studentId", nim).get().addOnSuccessListener(q -> {
                if (q.isEmpty()) return;
                MovingOutModel m = q.getDocuments().get(0).toObject(MovingOutModel.class);
                if (m == null) return;
                String text = "Moved out on " + m.getDate() + "\nKey: " + m.getKeyStatus()
                        + "\nCondition: " + m.getRoomCondition() + " (" + m.getConditionScore() + "%)";
                if (!m.getDamageNote().isEmpty()) text += "\nDamage note: " + m.getDamageNote();
                tvMoveOutInfo.setText(text);
            });
        });
    }
}
