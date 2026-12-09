package com.example.dormitory.activities.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dormitory.Constants;
import com.example.dormitory.R;
import com.example.dormitory.Utils;
import com.example.dormitory.activities.admin.AdminDashboardActivity;
import com.example.dormitory.activities.student.StudentDashboardActivity;
import com.example.dormitory.models.StudentModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        Utils.setupPasswordToggle(etPassword, (ImageView) findViewById(R.id.ivTogglePassword));

        // Coming from registration? Pre-fill the email.
        String prefillEmail = getIntent().getStringExtra("email");
        if (prefillEmail != null) etEmail.setText(prefillEmail);
        TextView tvRegister = findViewById(R.id.tvRegister);

        btnLogin.setOnClickListener(v -> doLogin());
        // Explicit Intent -> RegisterActivity
        tvRegister.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Already signed in? Skip the login screen.
        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            btnLogin.setEnabled(false);
            routeByRole(user.getUid());
        }
    }

    private void doLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email");
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError("Enter your password");
            return;
        }

        btnLogin.setEnabled(false);
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> routeByRole(result.getUser().getUid()))
                .addOnFailureListener(e -> {
                    btnLogin.setEnabled(true);
                    Utils.toast(this, "Login failed: " + e.getMessage());
                });
    }

    /** Reads Students/{uid}, checks the role field and opens the matching dashboard. */
    private void routeByRole(String uid) {
        db.collection(Constants.COL_STUDENTS).document(uid).get()
                .addOnSuccessListener(doc -> {
                    StudentModel student = doc.toObject(StudentModel.class);
                    if (student == null) {
                        Utils.toast(this, "Profile not found in database");
                        auth.signOut();
                        btnLogin.setEnabled(true);
                        return;
                    }
                    Intent intent = Constants.ROLE_ADMIN.equals(student.getRole())
                            ? new Intent(this, AdminDashboardActivity.class)
                            : new Intent(this, StudentDashboardActivity.class);
                    intent.putExtra(Constants.EXTRA_UID, uid);
                    intent.putExtra(Constants.EXTRA_STUDENT_ID, student.getStudentId());
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnLogin.setEnabled(true);
                    Utils.toast(this, "Failed to load profile: " + e.getMessage());
                });
    }
}
