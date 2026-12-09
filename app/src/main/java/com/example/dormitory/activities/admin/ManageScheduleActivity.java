package com.example.dormitory.activities.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.dormitory.Constants;
import com.example.dormitory.R;
import com.example.dormitory.Utils;
import com.example.dormitory.adapters.ScheduleAdapter;
import com.example.dormitory.models.RoomModel;
import com.example.dormitory.models.ScheduleModel;
import com.example.dormitory.models.StudentModel;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Admin CRUD for Schedules. Tapping an item can also open the Moving In / Out inspection. */
public class ManageScheduleActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private final List<ScheduleModel> schedules = new ArrayList<>();
    private ScheduleAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_schedule);

        db = FirebaseFirestore.getInstance();
        ListView list = findViewById(R.id.listSchedules);
        adapter = new ScheduleAdapter(this, schedules);
        list.setAdapter(adapter);

        list.setOnItemClickListener((parent, view, position, id) -> showActions(schedules.get(position)));
        findViewById(R.id.btnAddSchedule).setOnClickListener(v -> showScheduleDialog(null));
        loadSchedules();
    }

    private void loadSchedules() {
        db.collection(Constants.COL_SCHEDULES).get().addOnSuccessListener(q -> {
            schedules.clear();
            for (DocumentSnapshot d : q.getDocuments()) {
                ScheduleModel s = d.toObject(ScheduleModel.class);
                if (s != null) schedules.add(s);
            }
            Collections.sort(schedules, (a, b) -> a.getDate().compareTo(b.getDate()));
            adapter.notifyDataSetChanged();
        }).addOnFailureListener(e -> Utils.toast(this, "Failed to load: " + e.getMessage()));
    }

    private void showActions(final ScheduleModel schedule) {
        String[] options = {"Inspect (Moving In / Out)", "Edit schedule", "Delete schedule"};
        new AlertDialog.Builder(this)
                .setTitle(schedule.getStudentName() + " - Room " + schedule.getRoomNumber())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        // Explicit Intent carrying scheduleId, studentId and roomId
                        Intent intent = new Intent(this, MovingInOutActivity.class);
                        intent.putExtra(Constants.EXTRA_SCHEDULE_ID, schedule.getScheduleId());
                        intent.putExtra(Constants.EXTRA_STUDENT_ID, schedule.getStudentId());
                        intent.putExtra(Constants.EXTRA_ROOM_ID, schedule.getRoomId());
                        startActivity(intent);
                    } else if (which == 1) {
                        showScheduleDialog(schedule);
                    } else {
                        confirmDelete(schedule);
                    }
                })
                .show();
    }

    /** existing == null means "Add", otherwise "Edit". */
    private void showScheduleDialog(final ScheduleModel existing) {
        View view = getLayoutInflater().inflate(R.layout.dialog_schedule, null);
        final EditText etStudentId = view.findViewById(R.id.etStudentId);
        final EditText etDate = view.findViewById(R.id.etDate);
        final Spinner spTimeSlot = view.findViewById(R.id.spTimeSlot);
        final Spinner spStatus = view.findViewById(R.id.spStatus);

        Utils.setupSpinner(this, spTimeSlot, Constants.TIME_SLOTS);
        Utils.setupSpinner(this, spStatus, Constants.SCHEDULE_STATUSES);
        etDate.setOnClickListener(v -> Utils.showDatePicker(this, etDate));

        if (existing == null) {
            spStatus.setVisibility(View.GONE); // new schedules are always "Booked"
        } else {
            etStudentId.setText(existing.getStudentId());
            etStudentId.setEnabled(false);
            etDate.setText(existing.getDate());
            Utils.setSpinnerSelection(spTimeSlot, existing.getTimeSlot());
            Utils.setSpinnerSelection(spStatus, existing.getStatus());
        }

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Add Schedule" : "Edit Schedule")
                .setView(view)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String nim = etStudentId.getText().toString().trim();
            String date = etDate.getText().toString().trim();
            String slot = spTimeSlot.getSelectedItem().toString();
            if (nim.isEmpty()) { etStudentId.setError("Required"); return; }
            if (date.isEmpty()) { etDate.setError("Choose a date"); return; }

            if (existing == null) {
                addSchedule(nim, date, slot, dialog);
            } else {
                Map<String, Object> update = new HashMap<>();
                update.put("date", date);
                update.put("timeSlot", slot);
                update.put("status", spStatus.getSelectedItem().toString());
                db.collection(Constants.COL_SCHEDULES).document(existing.getScheduleId()).update(update)
                        .addOnSuccessListener(u -> {
                            Utils.toast(this, "Schedule updated");
                            dialog.dismiss();
                            loadSchedules();
                        })
                        .addOnFailureListener(e -> Utils.toast(this, "Failed: " + e.getMessage()));
            }
        });
    }

    /** Looks up the student by NIM, requires a reserved room, then creates the schedule. */
    private void addSchedule(String nim, final String date, final String slot, final AlertDialog dialog) {
        db.collection(Constants.COL_STUDENTS).whereEqualTo("studentId", nim).get().addOnSuccessListener(q -> {
            if (q.isEmpty()) { Utils.toast(this, "Student ID not found"); return; }
            final StudentModel student = q.getDocuments().get(0).toObject(StudentModel.class);
            if (student == null || student.getAssignedRoomId().isEmpty()) {
                Utils.toast(this, "This student has not reserved a room yet");
                return;
            }
            db.collection(Constants.COL_ROOMS).document(student.getAssignedRoomId()).get().addOnSuccessListener(r -> {
                RoomModel room = r.toObject(RoomModel.class);
                if (room == null) { Utils.toast(this, "Room not found"); return; }
                String id = "SCH-" + System.currentTimeMillis();
                ScheduleModel s = new ScheduleModel(id, student.getStudentId(), student.getName(),
                        room.getRoomId(), room.getRoomNumber(), date, slot, "Booked");
                db.collection(Constants.COL_SCHEDULES).document(id).set(s)
                        .addOnSuccessListener(u -> {
                            Utils.toast(this, "Schedule added");
                            dialog.dismiss();
                            loadSchedules();
                        })
                        .addOnFailureListener(e -> Utils.toast(this, "Failed: " + e.getMessage()));
            });
        }).addOnFailureListener(e -> Utils.toast(this, "Error: " + e.getMessage()));
    }

    private void confirmDelete(final ScheduleModel schedule) {
        new AlertDialog.Builder(this)
                .setTitle("Delete schedule?")
                .setMessage("The schedule of " + schedule.getStudentName() + " will be removed.")
                .setPositiveButton("Delete", (d, w) ->
                        db.collection(Constants.COL_SCHEDULES).document(schedule.getScheduleId()).delete()
                                .addOnSuccessListener(u -> {
                                    Utils.toast(this, "Schedule deleted");
                                    loadSchedules();
                                })
                                .addOnFailureListener(e -> Utils.toast(this, "Failed: " + e.getMessage())))
                .setNegativeButton("Cancel", null)
                .show();
    }
}
