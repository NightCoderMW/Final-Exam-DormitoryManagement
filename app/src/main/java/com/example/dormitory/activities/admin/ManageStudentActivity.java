package com.example.dormitory.activities.admin;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.dormitory.Constants;
import com.example.dormitory.R;
import com.example.dormitory.Utils;
import com.example.dormitory.adapters.StudentAdapter;
import com.example.dormitory.models.RoomModel;
import com.example.dormitory.models.StudentModel;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Admin CRUD for the Students collection (Read, Update, Delete; students register themselves). */
public class ManageStudentActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private final List<StudentModel> allStudents = new ArrayList<>();
    private final List<StudentModel> shownStudents = new ArrayList<>();
    private StudentAdapter adapter;
    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_student);

        db = FirebaseFirestore.getInstance();
        etSearch = findViewById(R.id.etSearch);
        ListView list = findViewById(R.id.listStudents);

        adapter = new StudentAdapter(this, shownStudents);
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, position, id) -> showEditDialog(shownStudents.get(position)));

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { applySearch(); }
            @Override public void afterTextChanged(Editable s) {}
        });
        loadStudents();
    }

    private void loadStudents() {
        db.collection(Constants.COL_STUDENTS).get().addOnSuccessListener(q -> {
            allStudents.clear();
            for (DocumentSnapshot d : q.getDocuments()) {
                StudentModel s = d.toObject(StudentModel.class);
                if (s != null) {
                    s.setUid(d.getId());
                    allStudents.add(s);
                }
            }
            applySearch();
        }).addOnFailureListener(e -> Utils.toast(this, "Failed to load: " + e.getMessage()));
    }

    private void applySearch() {
        String key = etSearch.getText().toString().trim().toLowerCase();
        shownStudents.clear();
        for (StudentModel s : allStudents) {
            if (key.isEmpty() || s.getName().toLowerCase().contains(key) || s.getStudentId().contains(key)) {
                shownStudents.add(s);
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void showEditDialog(final StudentModel student) {
        View view = getLayoutInflater().inflate(R.layout.dialog_student, null);
        TextView tvInfo = view.findViewById(R.id.tvStudentInfo);
        final EditText etName = view.findViewById(R.id.etName);
        final EditText etPhone = view.findViewById(R.id.etPhone);
        final Spinner spMajor = view.findViewById(R.id.spMajor);
        final Spinner spRole = view.findViewById(R.id.spRole);

        Utils.setupSpinner(this, spMajor, Constants.MAJORS);
        Utils.setupSpinner(this, spRole, Constants.ROLES);
        tvInfo.setText(student.getStudentId() + "  |  " + student.getEmail());
        etName.setText(student.getName());
        etPhone.setText(student.getPhone());
        Utils.setSpinnerSelection(spMajor, student.getMajor());
        Utils.setSpinnerSelection(spRole, student.getRole());

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit Student")
                .setView(view)
                .setPositiveButton("Save", null)
                .setNeutralButton("Delete", (d, w) -> confirmDelete(student))
                .setNegativeButton("Cancel", null)
                .create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String phone = Utils.normalizePhone(etPhone.getText().toString());
            if (name.isEmpty()) { etName.setError("Required"); return; }
            if (phone.length() < 9) { etPhone.setError("Invalid number"); return; }

            Map<String, Object> update = new HashMap<>();
            update.put("name", name);
            update.put("phone", phone);
            update.put("major", spMajor.getSelectedItem().toString());
            update.put("role", spRole.getSelectedItem().toString());
            db.collection(Constants.COL_STUDENTS).document(student.getUid()).update(update)
                    .addOnSuccessListener(u -> {
                        Utils.toast(this, "Student updated");
                        dialog.dismiss();
                        loadStudents();
                    })
                    .addOnFailureListener(e -> Utils.toast(this, "Failed: " + e.getMessage()));
        });
    }

    private void confirmDelete(final StudentModel student) {
        new AlertDialog.Builder(this)
                .setTitle("Delete student?")
                .setMessage("This removes " + student.getName() + " from the database. "
                        + "(The Firebase Auth login must be removed separately in the Firebase Console.)")
                .setPositiveButton("Delete", (d, w) -> {
                    releaseRoom(student.getAssignedRoomId());
                    db.collection(Constants.COL_STUDENTS).document(student.getUid()).delete()
                            .addOnSuccessListener(u -> {
                                Utils.toast(this, "Student deleted");
                                loadStudents();
                            })
                            .addOnFailureListener(e -> Utils.toast(this, "Failed: " + e.getMessage()));
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /** If the deleted student had a room, free one bed so room data stays consistent. */
    private void releaseRoom(String roomId) {
        if (roomId == null || roomId.isEmpty()) return;
        final DocumentReference ref = db.collection(Constants.COL_ROOMS).document(roomId);
        db.runTransaction(transaction -> {
            RoomModel r = transaction.get(ref).toObject(RoomModel.class);
            if (r == null) return null;
            int occupants = Math.max(0, r.getCurrentOccupants() - 1);
            Map<String, Object> update = new HashMap<>();
            update.put("currentOccupants", occupants);
            update.put("status", "Available");
            if (occupants == 0) update.put("genderLock", "None");
            transaction.update(ref, update);
            return null;
        });
    }
}
