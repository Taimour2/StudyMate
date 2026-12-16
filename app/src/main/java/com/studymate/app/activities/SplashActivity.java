package com.studymate.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.studymate.app.R;
import com.studymate.app.utils.PrefsManager;

// First screen: shows logo with animation, then routes to Login or Main
public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY_MS = 2200;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Apply saved dark-mode preference before layout inflation
        PrefsManager prefs = new PrefsManager(this);
        if (prefs.isDarkMode()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        setContentView(R.layout.activity_splash);

        // Run logo + text animations
        View content = findViewById(R.id.layoutSplashContent);
        Animation anim = AnimationUtils.loadAnimation(this, R.anim.fade_scale_in);
        content.startAnimation(anim);

        // After delay, decide which screen to open
        new Handler(Looper.getMainLooper()).postDelayed(this::navigate, SPLASH_DELAY_MS);
    }

    // Check Firebase auth state and route accordingly
    private void navigate() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        Intent intent;

        if (currentUser != null) {
            // Already logged in – go straight to main screen
            PrefsManager prefs = new PrefsManager(this);
            intent = new Intent(this, MainActivity.class);
            intent.putExtra("userName", prefs.getUserName());
        } else {
            // Not logged in – show login
            intent = new Intent(this, LoginActivity.class);
        }

        startActivity(intent);
        finish(); // remove splash from back stack
    }
}
