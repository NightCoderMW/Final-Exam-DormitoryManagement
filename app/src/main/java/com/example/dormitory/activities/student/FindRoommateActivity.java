package com.example.dormitory.activities.student;

import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dormitory.Constants;
import com.example.dormitory.R;
import com.example.dormitory.Utils;
import com.example.dormitory.adapters.RoommateAdapter;
import com.example.dormitory.models.StudentModel;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** MVP feature: find a roommate of the SAME gender, contact via WhatsApp, or pair directly. */
public class FindRoommateActivity extends AppCompatActivity implements RoommateAdapter.Listener {

    private FirebaseFirestore db;
    private String uid;
    private StudentModel me;

    private CheckBox cbOpen, cbNoSmoking, cbEarlySleep, cbQuietStudy, cbTidy;
    private ListView listRoommates;
    private TextView tvEmpty;

    private final List<StudentModel> candidates = new ArrayList<>();
    private final List<String> candidateUids = new ArrayList<>();
    private RoommateAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_find_roommate);

        db = FirebaseFirestore.getInstance();
        uid = Utils.resolveUid(getIntent());

        cbOpen = findViewById(R.id.cbOpen);
        cbNoSmoking = findViewById(R.id.cbNoSmoking);
        cbEarlySleep = findViewById(R.id.cbEarlySleep);
        cbQuietStudy = findViewById(R.id.cbQuietStudy);
        cbTidy = findViewById(R.id.cbTidy);
        listRoommates = findViewById(R.id.listRoommates);
        tvEmpty = findViewById(R.id.tvEmpty);

        adapter = new RoommateAdapter(this, candidates, this);
        listRoommates.setAdapter(adapter);

        findViewById(R.id.btnSavePrefs).setOnClickListener(v -> savePreferences());
        loadMe();
    }

    private void loadMe() {
        db.collection(Constants.COL_STUDENTS).document(uid).get().addOnSuccessListener(doc -> {
            me = doc.toObject(StudentModel.class);
            if (me == null) return;

            cbOpen.setChecked("Looking".equals(me.getRoommateStatus()));
            String prefs = me.getRoommatePrefs();
            cbNoSmoking.setChecked(prefs.contains("Non-smoker"));
            cbEarlySleep.setChecked(prefs.contains("Sleeps early"));
            cbQuietStudy.setChecked(prefs.contains("Quiet study"));
            cbTidy.setChecked(prefs.contains("Neat and clean"));

            if ("Paired".equals(me.getRoommateStatus())) {
                cbOpen.setEnabled(false);
                tvEmpty.setText("You are already paired with a roommate.");
                tvEmpty.setVisibility(View.VISIBLE);
            } else {
                loadCandidates();
            }
        });
    }

    private void savePreferences() {
        if (me == null) return;
        List<String> prefs = new ArrayList<>();
        if (cbNoSmoking.isChecked()) prefs.add("Non-smoker");
        if (cbEarlySleep.isChecked()) prefs.add("Sleeps early");
        if (cbQuietStudy.isChecked()) prefs.add("Quiet study");
        if (cbTidy.isChecked()) prefs.add("Neat and clean");

        Map<String, Object> update = new HashMap<>();
        update.put("roommatePrefs", String.join(", ", prefs));
        if (!"Paired".equals(me.getRoommateStatus())) {
            update.put("roommateStatus", cbOpen.isChecked() ? "Looking" : "None");
        }
        db.collection(Constants.COL_STUDENTS).document(uid).update(update)
                .addOnSuccessListener(unused -> {
                    Utils.toast(this, "Preferences saved");
                    loadMe();
                })
                .addOnFailureListener(e -> Utils.toast(this, "Failed: " + e.getMessage()));
    }

    /** Only students who are "Looking" AND have the same gender as me. */
    private void loadCandidates() {
        db.collection(Constants.COL_STUDENTS)
                .whereEqualTo("roommateStatus", "Looking")
                .whereEqualTo("gender", me.getGender())
                .get()
                .addOnSuccessListener(query -> {
                    candidates.clear();
                    candidateUids.clear();
                    for (DocumentSnapshot d : query.getDocuments()) {
                        if (d.getId().equals(uid)) continue; // exclude myself
                        StudentModel s = d.toObject(StudentModel.class);
                        if (s != null && Constants.ROLE_STUDENT.equals(s.getRole())) {
                            candidates.add(s);
                            candidateUids.add(d.getId());
                        }
                    }
                    adapter.notifyDataSetChanged();
                    tvEmpty.setText("Nobody is looking for a roommate right now.");
                    tvEmpty.setVisibility(candidates.isEmpty() ? View.VISIBLE : View.GONE);
                })
                .addOnFailureListener(e -> Utils.toast(this, "Failed to load: " + e.getMessage()));
    }

    // ---- RoommateAdapter.Listener ----

    @Override
    public void onWhatsAppClick(StudentModel candidate) {
        if (me == null) return;
        String message = "Hi " + candidate.getName() + ", I'm " + me.getName() + " (" + me.getMajor()
                + "). I saw you on the Find Roommate board of the Dormitory app and I'd like to be your roommate. "
                + "Are you open to chat?";
        Utils.openWhatsApp(this, candidate.getPhone(), message); // Implicit Intent
    }

    @Override
    public void onPairClick(StudentModel candidate) {
        if (me == null) return;
        if ("Paired".equals(me.getRoommateStatus())) {
            Utils.toast(this, "You are already paired");
            return;
        }
        int index = candidates.indexOf(candidate);
        if (index < 0) return;

        final DocumentReference candidateRef = db.collection(Constants.COL_STUDENTS).document(candidateUids.get(index));
        final DocumentReference myRef = db.collection(Constants.COL_STUDENTS).document(uid);
        final String candidateNim = candidate.getStudentId();

        db.runTransaction(transaction -> {
            StudentModel fresh = transaction.get(candidateRef).toObject(StudentModel.class);
            if (fresh == null || !"Looking".equals(fresh.getRoommateStatus())) {
                throw new FirebaseFirestoreException("This student is no longer available",
                        FirebaseFirestoreException.Code.ABORTED);
            }
            if (!fresh.getGender().equals(me.getGender())) {
                throw new FirebaseFirestoreException("Roommates must be the same gender",
                        FirebaseFirestoreException.Code.ABORTED);
            }
            transaction.update(myRef, "roommateStatus", "Paired", "partnerId", candidateNim);
            transaction.update(candidateRef, "roommateStatus", "Paired", "partnerId", me.getStudentId());
            return null;
        }).addOnSuccessListener(unused -> {
            Utils.toast(this, "Paired with " + candidate.getName() + ". Now reserve a Shared room together!");
            loadMe();
        }).addOnFailureListener(e -> {
            Utils.toast(this, e.getMessage());
            loadMe();
        });
    }
}
