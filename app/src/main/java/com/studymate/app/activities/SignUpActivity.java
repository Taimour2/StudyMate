package com.studymate.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.studymate.app.R;
import com.studymate.app.utils.PrefsManager;

import java.util.HashMap;
import java.util.Map;

// Registers a new user: creates Firebase Auth account + Firestore user document
public class SignUpActivity extends AppCompatActivity {

    private TextInputLayout tilName, tilEmail, tilPassword, tilConfirmPassword;
    private TextInputEditText etName, etEmail, etPassword, etConfirmPassword;
    private Button btnSignUp;
    private LinearProgressIndicator progressSignup;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private PrefsManager prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        mAuth = FirebaseAuth.getInstance();
        db    = FirebaseFirestore.getInstance();
        prefs = new PrefsManager(this);

        // Find views
        tilName            = findViewById(R.id.tilName);
        tilEmail           = findViewById(R.id.tilEmail);
        tilPassword        = findViewById(R.id.tilPassword);
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword);
        etName             = findViewById(R.id.etName);
        etEmail            = findViewById(R.id.etEmail);
        etPassword         = findViewById(R.id.etPassword);
        etConfirmPassword  = findViewById(R.id.etConfirmPassword);
        btnSignUp          = findViewById(R.id.btnSignUp);
        progressSignup     = findViewById(R.id.progressSignup);
        TextView tvLogin   = findViewById(R.id.tvLogin);

        // Sign-up button
        btnSignUp.setOnClickListener(v -> attemptSignUp());

        // Go back to login
        tvLogin.setOnClickListener(v -> finish());
    }

    // Validate all fields then create the Firebase account
    private void attemptSignUp() {
        // Clear errors
        tilName.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);

        String name     = etName.getText()            != null ? etName.getText().toString().trim() : "";
        String email    = etEmail.getText()           != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText()        != null ? etPassword.getText().toString() : "";
        String confirm  = etConfirmPassword.getText() != null ? etConfirmPassword.getText().toString() : "";

        // Validate name
        if (name.isEmpty()) {
            tilName.setError(getString(R.string.error_name_empty));
            return;
        }
        // Validate email
        if (email.isEmpty()) {
            tilEmail.setError(getString(R.string.error_email_empty));
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.error_email_invalid));
            return;
        }
        // Validate password
        if (password.length() < 6) {
            tilPassword.setError(getString(R.string.error_password_short));
            return;
        }
        // Validate confirm
        if (!password.equals(confirm)) {
            tilConfirmPassword.setError(getString(R.string.error_password_mismatch));
            return;
        }

        setLoading(true);

        // Create Firebase Auth user
        try {
            mAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    String uid = authResult.getUser().getUid();
                    saveUserToFirestore(uid, name, email);
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
                });
        } catch (Exception e) {
            setLoading(false);
            Toast.makeText(this, getString(R.string.toast_error_generic), Toast.LENGTH_SHORT).show();
        }
    }

    // Write the user document to Firestore users/{uid}
    private void saveUserToFirestore(String uid, String name, String email) {
        long now = System.currentTimeMillis();

        Map<String, Object> userData = new HashMap<>();
        userData.put("name", name);
        userData.put("email", email);
        userData.put("createdAt", now);

        try {
            db.collection("users").document(uid)
                .set(userData)
                .addOnSuccessListener(aVoid -> {
                    setLoading(false);

                    // Save session preferences
                    prefs.setLoggedIn(true);
                    prefs.setUserName(name);
                    prefs.setUserEmail(email);
                    prefs.setUserUid(uid);
                    prefs.setMemberSince(now);

                    Toast.makeText(this, getString(R.string.toast_signup_success), Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(this, MainActivity.class);
                    intent.putExtra("userName", name);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
                });
        } catch (Exception e) {
            setLoading(false);
            Toast.makeText(this, getString(R.string.toast_error_generic), Toast.LENGTH_SHORT).show();
        }
    }

    // Toggle loading state
    private void setLoading(boolean loading) {
        progressSignup.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSignUp.setEnabled(!loading);
    }
}
