package com.example.dormitory.activities.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dormitory.Constants;
import com.example.dormitory.R;
import com.example.dormitory.Utils;
import com.example.dormitory.models.MovingInModel;
import com.example.dormitory.models.MovingOutModel;
import com.example.dormitory.models.RoomModel;
import com.example.dormitory.models.ScheduleModel;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Moving In / Moving Out inspection.
 * Receives scheduleId, studentId and roomId through Intent extras from ManageScheduleActivity.
 */
public class MovingInOutActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private String scheduleId, studentId, roomId;
    private String scheduleDate = "";

    private TextView tvTitle, tvInfo, tvScore, tvCondition;
    private RadioGroup rgMode, rgKey;
    private RadioButton rbMovingIn, rbKeyDone, rbKeyPending;
    private View cardChecklist;
    private CheckBox cbBed, cbWardrobe, cbDesk, cbAc, cbLamp;
    private SeekBar seekCondition;
    private EditText etDamageNote;
    private Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_moving_in_out);

        db = FirebaseFirestore.getInstance();
        scheduleId = getIntent().getStringExtra(Constants.EXTRA_SCHEDULE_ID);
        studentId = getIntent().getStringExtra(Constants.EXTRA_STUDENT_ID);
        roomId = getIntent().getStringExtra(Constants.EXTRA_ROOM_ID);

        tvTitle = findViewById(R.id.tvTitle);
        tvInfo = findViewById(R.id.tvInfo);
        tvScore = findViewById(R.id.tvScore);
        tvCondition = findViewById(R.id.tvCondition);
        rgMode = findViewById(R.id.rgMode);
        rgKey = findViewById(R.id.rgKey);
        rbMovingIn = findViewById(R.id.rbMovingIn);
        rbKeyDone = findViewById(R.id.rbKeyDone);
        rbKeyPending = findViewById(R.id.rbKeyPending);
        cardChecklist = findViewById(R.id.cardChecklist);
        cbBed = findViewById(R.id.cbBed);
        cbWardrobe = findViewById(R.id.cbWardrobe);
        cbDesk = findViewById(R.id.cbDesk);
        cbAc = findViewById(R.id.cbAc);
        cbLamp = findViewById(R.id.cbLamp);
        seekCondition = findViewById(R.id.seekCondition);
        etDamageNote = findViewById(R.id.etDamageNote);
        btnSave = findViewById(R.id.btnSave);

        if (studentId == null || roomId == null) {
            Utils.toast(this, "Missing student or room data");
            finish();
            return;
        }

        rgMode.setOnCheckedChangeListener((group, checkedId) -> updateMode());
        seekCondition.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateCondition(progress);
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        btnSave.setOnClickListener(v -> save());

        updateMode();
        updateCondition(seekCondition.getProgress());
        loadInfo();
    }

    private void loadInfo() {
        if (scheduleId == null) {
            tvInfo.setText("Student ID: " + studentId + "\nRoom ID: " + roomId);
            return;
        }
        db.collection(Constants.COL_SCHEDULES).document(scheduleId).get().addOnSuccessListener(doc -> {
            ScheduleModel s = doc.toObject(ScheduleModel.class);
            if (s == null) return;
            scheduleDate = s.getDate();
            tvInfo.setText(s.getStudentName() + " (" + s.getStudentId() + ")\nRoom " + s.getRoomNumber()
                    + "\n" + s.getDate() + " | " + s.getTimeSlot() + "\nStatus: " + s.getStatus());
        });
    }

    private boolean isMovingIn() {
        return rbMovingIn.isChecked();
    }

    /** Switches labels and visible sections between Moving In and Moving Out. */
    private void updateMode() {
        if (isMovingIn()) {
            tvTitle.setText("Moving In");
            rbKeyDone.setText("Hand Over Room Key");
            cardChecklist.setVisibility(View.VISIBLE);
        } else {
            tvTitle.setText("Moving Out");
            rbKeyDone.setText("Collect Room Key");
            cardChecklist.setVisibility(View.GONE);
        }
    }

    /** Score >= 70 -> Good. Score < 70 -> Damaged and the "Record Room Damage" field appears. */
    private void updateCondition(int score) {
        tvScore.setText("Score: " + score + "%");
        boolean damaged = score < Constants.DAMAGE_THRESHOLD;
        Utils.applyBadge(tvCondition, damaged ? "Damaged" : "Good");
        etDamageNote.setVisibility(damaged ? View.VISIBLE : View.GONE);
    }

    private void save() {
        int score = seekCondition.getProgress();
        boolean damaged = score < Constants.DAMAGE_THRESHOLD;
        String condition = damaged ? "Damaged" : "Good";
        String note = damaged ? etDamageNote.getText().toString().trim() : "";
        if (damaged && note.isEmpty()) {
            etDamageNote.setError("Please record the room damage");
            return;
        }
        String keyStatus = rbKeyPending.isChecked() ? "Pending" : (isMovingIn() ? "Handed Over" : "Collected");

        btnSave.setEnabled(false);
        if (isMovingIn()) {
            saveMovingIn(score, condition, note, keyStatus);
        } else {
            saveMovingOut(score, condition, note, keyStatus);
        }
    }

    // ------------------------------------------------------------------ MOVING IN

    private void saveMovingIn(final int score, final String condition, final String note, final String keyStatus) {
        db.collection(Constants.COL_MOVING_IN).whereEqualTo("studentId", studentId).get().addOnSuccessListener(q -> {
            if (!q.isEmpty()) {
                fail("A Moving In record already exists for this student");
                return;
            }
            List<String> items = new ArrayList<>();
            if (cbBed.isChecked()) items.add("Bed");
            if (cbWardrobe.isChecked()) items.add("Wardrobe");
            if (cbDesk.isChecked()) items.add("Study Desk");
            if (cbAc.isChecked()) items.add("AC / Fan");
            if (cbLamp.isChecked()) items.add("Lamp");

            String id = "MI-" + System.currentTimeMillis();
            String date = scheduleDate.isEmpty() ? Utils.today() : scheduleDate;
            MovingInModel record = new MovingInModel(id, scheduleId == null ? "" : scheduleId, studentId, roomId,
                    date, keyStatus, score, condition, String.join(", ", items), note);

            db.collection(Constants.COL_MOVING_IN).document(id).set(record).addOnSuccessListener(u -> {
                if (scheduleId != null) {
                    db.collection(Constants.COL_SCHEDULES).document(scheduleId).update("status", "Completed");
                }
                Utils.toast(this, "Moving In saved");
                finish();
            }).addOnFailureListener(e -> fail(e.getMessage()));
        }).addOnFailureListener(e -> fail(e.getMessage()));
    }

    // ------------------------------------------------------------------ MOVING OUT

    private void saveMovingOut(final int score, final String condition, final String note, final String keyStatus) {
        // 1) No duplicate Moving Out
        db.collection(Constants.COL_MOVING_OUT).whereEqualTo("studentId", studentId).get().addOnSuccessListener(dup -> {
            if (!dup.isEmpty()) { fail("A Moving Out record already exists for this student"); return; }

            // 2) A Moving In record must exist
            db.collection(Constants.COL_MOVING_IN).whereEqualTo("studentId", studentId).get().addOnSuccessListener(mi -> {
                if (mi.isEmpty()) { fail("No Moving In record found for this student"); return; }
                final String movingInId = mi.getDocuments().get(0).getId();

                // 3) Find the student's document (needed to reset room + roommate fields)
                db.collection(Constants.COL_STUDENTS).whereEqualTo("studentId", studentId).get().addOnSuccessListener(st -> {
                    if (st.isEmpty()) { fail("Student not found"); return; }
                    commitMovingOut(st.getDocuments().get(0).getReference(), movingInId, score, condition, note, keyStatus);
                }).addOnFailureListener(e -> fail(e.getMessage()));
            }).addOnFailureListener(e -> fail(e.getMessage()));
        }).addOnFailureListener(e -> fail(e.getMessage()));
    }

    /** Writes MovingOut, frees one bed in the room and resets the student's room/roommate fields. */
    private void commitMovingOut(final DocumentReference studentRef, String movingInId, int score,
                                 String condition, String note, String keyStatus) {
        final DocumentReference roomRef = db.collection(Constants.COL_ROOMS).document(roomId);
        final String id = "MO-" + System.currentTimeMillis();
        final MovingOutModel record = new MovingOutModel(id, movingInId, studentId, roomId, Utils.today(),
                keyStatus, score, condition, note);
        final DocumentReference moveOutRef = db.collection(Constants.COL_MOVING_OUT).document(id);

        db.runTransaction(transaction -> {
            RoomModel room = transaction.get(roomRef).toObject(RoomModel.class); // all reads first

            transaction.set(moveOutRef, record);
            if (room != null) {
                int occupants = Math.max(0, room.getCurrentOccupants() - 1);
                Map<String, Object> roomUpdate = new HashMap<>();
                roomUpdate.put("currentOccupants", occupants);
                roomUpdate.put("status", "Available");
                if (occupants == 0) roomUpdate.put("genderLock", "None");
                transaction.update(roomRef, roomUpdate);
            }
            Map<String, Object> studentUpdate = new HashMap<>();
            studentUpdate.put("assignedRoomId", "");
            studentUpdate.put("roommateStatus", "None");
            studentUpdate.put("partnerId", "");
            transaction.update(studentRef, studentUpdate);
            return null;
        }).addOnSuccessListener(unused -> {
            Utils.toast(this, "Moving Out saved. Room is available again.");
            finish();
        }).addOnFailureListener(e -> fail(e.getMessage()));
    }

    private void fail(String message) {
        btnSave.setEnabled(true);
        Utils.toast(this, message);
    }
}
