package com.example.dormitory.activities.student;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dormitory.Constants;
import com.example.dormitory.R;
import com.example.dormitory.Utils;
import com.example.dormitory.adapters.RoomAdapter;
import com.example.dormitory.models.RoomModel;
import com.example.dormitory.models.StudentModel;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SelectRoomActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private String uid;
    private StudentModel me;

    private final List<RoomModel> allRooms = new ArrayList<>();
    private final List<RoomModel> shownRooms = new ArrayList<>();
    private RoomAdapter adapter;
    private RoomModel selectedRoom;

    private Spinner spFilter;
    private ListView listRooms;
    private TextView tvSelected, tvEmpty;
    private View cardPair;
    private EditText etPartnerId;
    private Button btnReserve;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_room);

        db = FirebaseFirestore.getInstance();
        uid = Utils.resolveUid(getIntent());

        spFilter = findViewById(R.id.spFilter);
        listRooms = findViewById(R.id.listRooms);
        tvSelected = findViewById(R.id.tvSelected);
        tvEmpty = findViewById(R.id.tvEmpty);
        cardPair = findViewById(R.id.cardPair);
        etPartnerId = findViewById(R.id.etPartnerId);
        btnReserve = findViewById(R.id.btnReserve);

        Utils.setupSpinner(this, spFilter, Constants.ROOM_FILTERS);
        adapter = new RoomAdapter(this, shownRooms);
        listRooms.setAdapter(adapter);

        spFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                applyFilter();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        listRooms.setOnItemClickListener((parent, view, position, id) -> {
            selectedRoom = shownRooms.get(position);
            adapter.setSelectedPosition(position);
            tvSelected.setText("Selected: Room " + selectedRoom.getRoomNumber() + " (" + selectedRoom.getType() + ")");
            cardPair.setVisibility("Shared".equals(selectedRoom.getType()) ? View.VISIBLE : View.GONE);
        });

        btnReserve.setOnClickListener(v -> reserve());

        loadStudent();
    }

    private void loadStudent() {
        db.collection(Constants.COL_STUDENTS).document(uid).get().addOnSuccessListener(doc -> {
            me = doc.toObject(StudentModel.class);
            if (me == null) return;

            if (!me.getAssignedRoomId().isEmpty()) {
                btnReserve.setEnabled(false);
                Utils.toast(this, "You have already reserved a room");
            }
            // Paired through the Find Roommate board? Pre-fill the partner automatically.
            if (!me.getPartnerId().isEmpty()) {
                etPartnerId.setText(me.getPartnerId());
                etPartnerId.setEnabled(false);
            }
            loadRooms();
        });
    }

    private void loadRooms() {
        db.collection(Constants.COL_ROOMS).whereEqualTo("status", "Available").get()
                .addOnSuccessListener(query -> {
                    allRooms.clear();
                    for (DocumentSnapshot d : query.getDocuments()) {
                        RoomModel r = d.toObject(RoomModel.class);
                        if (r != null) allRooms.add(r);
                    }
                    applyFilter();
                })
                .addOnFailureListener(e -> Utils.toast(this, "Failed to load rooms: " + e.getMessage()));
    }

    /** Filters by room type and, for Shared rooms, by gender lock. */
    private void applyFilter() {
        String filter = spFilter.getSelectedItem().toString();
        shownRooms.clear();
        for (RoomModel r : allRooms) {
            if (!"All".equals(filter) && !filter.equals(r.getType())) continue;
            if ("Shared".equals(r.getType()) && me != null) {
                boolean genderOk = "None".equals(r.getGenderLock()) || r.getGenderLock().equals(me.getGender());
                if (!genderOk) continue;
            }
            shownRooms.add(r);
        }
        selectedRoom = null;
        adapter.setSelectedPosition(-1);
        tvSelected.setText("Tap a room to select it");
        cardPair.setVisibility(View.GONE);
        tvEmpty.setVisibility(shownRooms.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void reserve() {
        if (me == null) return;
        if (!me.getAssignedRoomId().isEmpty()) { Utils.toast(this, "You already have a room"); return; }
        if (selectedRoom == null) { Utils.toast(this, "Please select a room first"); return; }

        boolean shared = "Shared".equals(selectedRoom.getType());
        if (!shared && !me.getPartnerId().isEmpty()) {
            Utils.toast(this, "You are paired with a roommate, please choose a Shared room");
            return;
        }

        String partnerNim = shared ? etPartnerId.getText().toString().trim() : "";
        if (partnerNim.isEmpty()) {
            commitReservation(null, null);
            return;
        }
        if (partnerNim.equals(me.getStudentId())) {
            etPartnerId.setError("You cannot pair with yourself");
            return;
        }

        // Pair by Student ID: verify 1) exists, 2) has no room, 3) same gender
        btnReserve.setEnabled(false);
        db.collection(Constants.COL_STUDENTS).whereEqualTo("studentId", partnerNim).get()
                .addOnSuccessListener(query -> {
                    if (query.isEmpty()) { fail(etPartnerId, "Student ID not found"); return; }
                    DocumentSnapshot d = query.getDocuments().get(0);
                    StudentModel partner = d.toObject(StudentModel.class);
                    if (partner == null || !Constants.ROLE_STUDENT.equals(partner.getRole())) {
                        fail(etPartnerId, "Student ID not found");
                        return;
                    }
                    if (!partner.getAssignedRoomId().isEmpty()) { fail(etPartnerId, "That student already has a room"); return; }
                    if (!partner.getGender().equals(me.getGender())) { fail(etPartnerId, "Roommates must be the same gender"); return; }
                    commitReservation(partner, d.getId());
                })
                .addOnFailureListener(e -> {
                    btnReserve.setEnabled(true);
                    Utils.toast(this, "Error: " + e.getMessage());
                });
    }

    private void fail(EditText field, String message) {
        btnReserve.setEnabled(true);
        field.setError(message);
    }

    /** Atomically updates the room, this student and (optionally) the partner. */
    private void commitReservation(final StudentModel partner, final String partnerUid) {
        btnReserve.setEnabled(false);
        final RoomModel target = selectedRoom;
        final DocumentReference roomRef = db.collection(Constants.COL_ROOMS).document(target.getRoomId());
        final DocumentReference myRef = db.collection(Constants.COL_STUDENTS).document(uid);
        final DocumentReference partnerRef = partnerUid == null ? null
                : db.collection(Constants.COL_STUDENTS).document(partnerUid);
        final int needed = partner == null ? 1 : 2;

        db.runTransaction(transaction -> {
            RoomModel room = transaction.get(roomRef).toObject(RoomModel.class);
            if (room == null || !"Available".equals(room.getStatus())
                    || room.getCapacity() - room.getCurrentOccupants() < needed) {
                throw new FirebaseFirestoreException("This room is no longer available",
                        FirebaseFirestoreException.Code.ABORTED);
            }
            boolean shared = "Shared".equals(room.getType());
            if (shared && !"None".equals(room.getGenderLock()) && !room.getGenderLock().equals(me.getGender())) {
                throw new FirebaseFirestoreException("This room is locked for another gender",
                        FirebaseFirestoreException.Code.ABORTED);
            }

            int newOccupants = room.getCurrentOccupants() + needed;
            Map<String, Object> roomUpdate = new HashMap<>();
            roomUpdate.put("currentOccupants", newOccupants);
            roomUpdate.put("status", newOccupants >= room.getCapacity() ? "Occupied" : "Available");
            if (shared) roomUpdate.put("genderLock", me.getGender());
            transaction.update(roomRef, roomUpdate);

            Map<String, Object> myUpdate = new HashMap<>();
            myUpdate.put("assignedRoomId", room.getRoomId());
            if (partner != null) {
                myUpdate.put("roommateStatus", "Paired");
                myUpdate.put("partnerId", partner.getStudentId());

                Map<String, Object> partnerUpdate = new HashMap<>();
                partnerUpdate.put("assignedRoomId", room.getRoomId());
                partnerUpdate.put("roommateStatus", "Paired");
                partnerUpdate.put("partnerId", me.getStudentId());
                transaction.update(partnerRef, partnerUpdate);
            } else if (!shared) {
                myUpdate.put("roommateStatus", "None");
            }
            transaction.update(myRef, myUpdate);
            return null;
        }).addOnSuccessListener(unused -> {
            Utils.toast(this, "Room " + target.getRoomNumber() + " reserved!");
            finish();
        }).addOnFailureListener(e -> {
            btnReserve.setEnabled(true);
            Utils.toast(this, e.getMessage());
            loadRooms();
        });
    }
}
