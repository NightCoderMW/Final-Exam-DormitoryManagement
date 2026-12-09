package com.example.dormitory.activities.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dormitory.Constants;
import com.example.dormitory.R;
import com.example.dormitory.Utils;
import com.example.dormitory.models.StudentModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * Registration form containing all 6 required components:
 * EditText, password EditText, Spinner, RadioButton, CheckBox, SeekBar (+ Button).
 */
public class RegisterActivity extends AppCompatActivity {

    private EditText etStudentId, etName, etEmail, etPhone, etPassword, etConfirmPassword;
    private Spinner spMajor, spBatch;
    private RadioGroup rgGender;
    private RadioButton rbMale;
    private SeekBar seekStay;
    private TextView tvStayLabel;
    private CheckBox cbAgree, cbOpenRoommate;
    private Button btnRegister;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etStudentId = findViewById(R.id.etStudentId);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        Utils.setupPasswordToggle(etPassword, (ImageView) findViewById(R.id.ivTogglePassword));
        Utils.setupPasswordToggle(etConfirmPassword, (ImageView) findViewById(R.id.ivToggleConfirm));
        spMajor = findViewById(R.id.spMajor);
        spBatch = findViewById(R.id.spBatch);
        rgGender = findViewById(R.id.rgGender);
        rbMale = findViewById(R.id.rbMale);
        seekStay = findViewById(R.id.seekStay);
        tvStayLabel = findViewById(R.id.tvStayLabel);
        cbAgree = findViewById(R.id.cbAgree);
        cbOpenRoommate = findViewById(R.id.cbOpenRoommate);
        btnRegister = findViewById(R.id.btnRegister);

        Utils.setupSpinner(this, spMajor, Constants.MAJORS);
        Utils.setupSpinner(this, spBatch, Constants.BATCHES);
        Utils.setSpinnerSelection(spBatch, "2025");

        // SeekBar range is 0..11 -> 1..12 months
        seekStay.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvStayLabel.setText("Length of stay: " + (progress + 1) + " months");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnRegister.setOnClickListener(v -> register());
        findViewById(R.id.tvBackToLogin).setOnClickListener(v -> finish());
    }

    private void register() {
        final String studentId = etStudentId.getText().toString().trim();
        final String name = etName.getText().toString().trim();
        final String email = etEmail.getText().toString().trim();
        final String phone = Utils.normalizePhone(etPhone.getText().toString());
        final String password = etPassword.getText().toString();
        final String confirmPassword = etConfirmPassword.getText().toString();

        if (studentId.isEmpty()) { etStudentId.setError("Student ID is required"); return; }
        if (name.isEmpty()) { etName.setError("Name is required"); return; }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { etEmail.setError("Enter a valid email"); return; }
        if (phone.length() < 9) { etPhone.setError("Enter a valid phone number"); return; }
        if (!Utils.isPasswordStrong(password)) {
            etPassword.setError("Min. 6 characters, with letters and numbers");
            return;
        }
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            return;
        }
        if (rgGender.getCheckedRadioButtonId() == -1) { Utils.toast(this, "Please select your gender"); return; }
        if (!cbAgree.isChecked()) { Utils.toast(this, "You must agree to the dormitory rules"); return; }

        final StudentModel student = new StudentModel();
        student.setStudentId(studentId);
        student.setName(name);
        student.setEmail(email);
        student.setPhone(phone);
        student.setMajor(spMajor.getSelectedItem().toString());
        student.setBatch(spBatch.getSelectedItem().toString());
        student.setGender(rbMale.isChecked() ? "Male" : "Female");
        student.setRole(Constants.ROLE_STUDENT);
        student.setStayDuration(seekStay.getProgress() + 1);
        student.setAssignedRoomId("");
        student.setRoommateStatus(cbOpenRoommate.isChecked() ? "Looking" : "None");
        student.setPartnerId("");
        student.setRoommatePrefs("");

        btnRegister.setEnabled(false);

        // 1) Create the Firebase Authentication account
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    final FirebaseUser user = result.getUser();
                    student.setUid(user.getUid());
                    checkDuplicateAndSave(user, student);
                })
                .addOnFailureListener(e -> {
                    btnRegister.setEnabled(true);
                    Utils.toast(this, "Registration failed: " + e.getMessage());
                });
    }

    /** 2) Make sure the Student ID is unique, 3) then save the profile to Students/{uid}. */
    private void checkDuplicateAndSave(final FirebaseUser user, final StudentModel student) {
        db.collection(Constants.COL_STUDENTS).whereEqualTo("studentId", student.getStudentId()).get()
                .addOnSuccessListener(query -> {
                    if (!query.isEmpty()) {
                        user.delete(); // roll back the Auth account
                        btnRegister.setEnabled(true);
                        etStudentId.setError("This Student ID is already registered");
                        return;
                    }
                    db.collection(Constants.COL_STUDENTS).document(user.getUid()).set(student)
                            .addOnSuccessListener(unused -> {
                                auth.signOut(); // go back to Login, the student logs in manually
                                Utils.toast(this, "Registration successful. Please login.");
                                Intent intent = new Intent(this, LoginActivity.class);
                                intent.putExtra("email", student.getEmail());
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                            })
                            .addOnFailureListener(e -> {
                                user.delete();
                                btnRegister.setEnabled(true);
                                Utils.toast(this, "Failed to save profile: " + e.getMessage());
                            });
                })
                .addOnFailureListener(e -> {
                    user.delete();
                    btnRegister.setEnabled(true);
                    Utils.toast(this, "Database error: " + e.getMessage());
                });
    }
}
