package com.ihandamo.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.ihandamo.R;
import com.ihandamo.database.DatabaseHelper;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            DatabaseHelper db = new DatabaseHelper(this);
            boolean isRegistered = db.isHouseholdRegistered();
            db.close();

            Intent intent;
            if (isRegistered) {
                intent = new Intent(this, LoginActivity.class);
            } else {
                intent = new Intent(this, WelcomeActivity.class);
            }
            startActivity(intent);
            finish();
        }, 2000);
    }
}