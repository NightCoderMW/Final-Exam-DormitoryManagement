package com.example.dormitory.activities.admin;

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
import com.example.dormitory.adapters.RoomAdapter;
import com.example.dormitory.models.RoomModel;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Admin CRUD for the Rooms collection. */
public class ManageRoomActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private final List<RoomModel> rooms = new ArrayList<>();
    private RoomAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_room);

        db = FirebaseFirestore.getInstance();
        ListView list = findViewById(R.id.listRooms);
        adapter = new RoomAdapter(this, rooms);
        list.setAdapter(adapter);

        list.setOnItemClickListener((parent, view, position, id) -> showRoomDialog(rooms.get(position)));
        findViewById(R.id.btnAddRoom).setOnClickListener(v -> showRoomDialog(null));
        loadRooms();
    }

    private void loadRooms() {
        db.collection(Constants.COL_ROOMS).get().addOnSuccessListener(q -> {
            rooms.clear();
            for (DocumentSnapshot d : q.getDocuments()) {
                RoomModel r = d.toObject(RoomModel.class);
                if (r != null) rooms.add(r);
            }
            Collections.sort(rooms, (a, b) -> a.getRoomNumber().compareTo(b.getRoomNumber()));
            adapter.notifyDataSetChanged();
        }).addOnFailureListener(e -> Utils.toast(this, "Failed to load: " + e.getMessage()));
    }

    /** existing == null means "Add", otherwise "Edit / Delete". */
    private void showRoomDialog(final RoomModel existing) {
        View view = getLayoutInflater().inflate(R.layout.dialog_room, null);
        final EditText etRoomNumber = view.findViewById(R.id.etRoomNumber);
        final EditText etOccupants = view.findViewById(R.id.etOccupants);
        final Spinner spType = view.findViewById(R.id.spType);
        final Spinner spGenderLock = view.findViewById(R.id.spGenderLock);

        Utils.setupSpinner(this, spType, Constants.ROOM_TYPES);
        Utils.setupSpinner(this, spGenderLock, Constants.GENDER_LOCKS);
        etOccupants.setText("0");

        if (existing != null) {
            etRoomNumber.setText(existing.getRoomNumber());
            etRoomNumber.setEnabled(false); // roomId is derived from the number, so it cannot change
            etOccupants.setText(String.valueOf(existing.getCurrentOccupants()));
            Utils.setSpinnerSelection(spType, existing.getType());
            Utils.setSpinnerSelection(spGenderLock, existing.getGenderLock());
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Add Room" : "Edit Room")
                .setView(view)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null);
        if (existing != null) {
            builder.setNeutralButton("Delete", (d, w) -> confirmDelete(existing));
        }
        final AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String number = etRoomNumber.getText().toString().trim();
            String type = spType.getSelectedItem().toString();
            int capacity = "Single".equals(type) ? 1 : 2;
            int occupants;
            try {
                occupants = Integer.parseInt(etOccupants.getText().toString().trim());
            } catch (NumberFormatException e) {
                etOccupants.setError("Enter a number");
                return;
            }
            if (number.isEmpty()) { etRoomNumber.setError("Required"); return; }
            if (occupants < 0 || occupants > capacity) {
                etOccupants.setError("Must be between 0 and " + capacity);
                return;
            }

            String genderLock = spGenderLock.getSelectedItem().toString();
            if ("Single".equals(type) || occupants == 0) genderLock = "None";
            String status = occupants >= capacity ? "Occupied" : "Available";
            String roomId = "RM-" + number;
            RoomModel room = new RoomModel(roomId, number, type, capacity, occupants, status, genderLock);

            if (existing == null) {
                addRoom(room, dialog);
            } else {
                Map<String, Object> update = new HashMap<>();
                update.put("type", type);
                update.put("capacity", capacity);
                update.put("currentOccupants", occupants);
                update.put("status", status);
                update.put("genderLock", room.getGenderLock());
                db.collection(Constants.COL_ROOMS).document(existing.getRoomId()).update(update)
                        .addOnSuccessListener(u -> {
                            Utils.toast(this, "Room updated");
                            dialog.dismiss();
                            loadRooms();
                        })
                        .addOnFailureListener(e -> Utils.toast(this, "Failed: " + e.getMessage()));
            }
        });
    }

    private void addRoom(final RoomModel room, final AlertDialog dialog) {
        db.collection(Constants.COL_ROOMS).document(room.getRoomId()).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                Utils.toast(this, "Room " + room.getRoomNumber() + " already exists");
                return;
            }
            db.collection(Constants.COL_ROOMS).document(room.getRoomId()).set(room)
                    .addOnSuccessListener(u -> {
                        Utils.toast(this, "Room added");
                        dialog.dismiss();
                        loadRooms();
                    })
                    .addOnFailureListener(e -> Utils.toast(this, "Failed: " + e.getMessage()));
        });
    }

    private void confirmDelete(final RoomModel room) {
        new AlertDialog.Builder(this)
                .setTitle("Delete room?")
                .setMessage("Room " + room.getRoomNumber() + " will be permanently removed.")
                .setPositiveButton("Delete", (d, w) ->
                        db.collection(Constants.COL_ROOMS).document(room.getRoomId()).delete()
                                .addOnSuccessListener(u -> {
                                    Utils.toast(this, "Room deleted");
                                    loadRooms();
                                })
                                .addOnFailureListener(e -> Utils.toast(this, "Failed: " + e.getMessage())))
                .setNegativeButton("Cancel", null)
                .show();
    }
}
