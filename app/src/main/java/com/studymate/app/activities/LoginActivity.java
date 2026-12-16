package com.studymate.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.studymate.app.R;
import com.studymate.app.utils.PrefsManager;

import android.widget.Button;

// Lets existing users sign in with email + password
public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private Button btnLogin;
    private LinearProgressIndicator progressLogin;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private PrefsManager prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Wire up Firebase
        mAuth = FirebaseAuth.getInstance();
        db    = FirebaseFirestore.getInstance();
        prefs = new PrefsManager(this);

        // Find views
        tilEmail      = findViewById(R.id.tilEmail);
        tilPassword   = findViewById(R.id.tilPassword);
        etEmail       = findViewById(R.id.etEmail);
        etPassword    = findViewById(R.id.etPassword);
        btnLogin      = findViewById(R.id.btnLogin);
        progressLogin = findViewById(R.id.progressLogin);
        TextView tvSignUp = findViewById(R.id.tvSignUp);

        // Login button click
        btnLogin.setOnClickListener(v -> attemptLogin());

        // Navigate to sign-up screen
        tvSignUp.setOnClickListener(v -> {
            startActivity(new Intent(this, SignUpActivity.class));
        });
    }

    // Validate fields then call Firebase Auth
    private void attemptLogin() {
        // Clear previous errors
        tilEmail.setError(null);
        tilPassword.setError(null);

        String email    = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";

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

        // Show progress, disable button
        setLoading(true);

        // Firebase sign in
        try {
            mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    // Load display name from Firestore then continue
                    String uid = authResult.getUser().getUid();
                    loadUserAndProceed(uid);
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

    // Fetch the user's name from Firestore, save prefs, open MainActivity
    private void loadUserAndProceed(String uid) {
        try {
            db.collection("users").document(uid).get()
                .addOnSuccessListener(doc -> {
                    setLoading(false);
                    String name = "";
                    if (doc.exists()) {
                        name = doc.getString("name") != null ? doc.getString("name") : "";
                        long createdAt = doc.getLong("createdAt") != null ? doc.getLong("createdAt") : 0L;
                        prefs.setMemberSince(createdAt);
                    }
                    // Save session
                    prefs.setLoggedIn(true);
                    prefs.setUserName(name);
                    prefs.setUserUid(uid);
                    prefs.setUserEmail(mAuth.getCurrentUser() != null
                            ? mAuth.getCurrentUser().getEmail() : "");

                    Toast.makeText(this, getString(R.string.toast_login_success), Toast.LENGTH_SHORT).show();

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

    // Show or hide the progress indicator and enable/disable button
    private void setLoading(boolean loading) {
        progressLogin.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!loading);
    }
}
