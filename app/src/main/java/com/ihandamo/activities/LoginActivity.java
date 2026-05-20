package com.ihandamo.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.ihandamo.R;
import com.ihandamo.database.DatabaseHelper;
import com.ihandamo.models.HouseholdProfile;
import com.ihandamo.utils.PinHashUtil;

public class LoginActivity extends AppCompatActivity {

    private View[] dots;
    private TextView tvHouseholdName, tvError;
    private StringBuilder pinInput = new StringBuilder();
    private String storedHash;
    private int failedAttempts = 0;
    private static final int MAX_ATTEMPTS = 5;
    private boolean isLocked = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        tvHouseholdName = findViewById(R.id.tvHouseholdName);
        tvError         = findViewById(R.id.tvError);

        dots = new View[]{
                findViewById(R.id.dot1), findViewById(R.id.dot2),
                findViewById(R.id.dot3), findViewById(R.id.dot4)
        };

        DatabaseHelper db = new DatabaseHelper(this);
        HouseholdProfile profile = db.getHouseholdProfile();
        db.close();

        if (profile != null) {
            tvHouseholdName.setText(profile.getHouseholdName());
            storedHash = profile.getPinHash();
        }

        setupNumpad();
    }

    private void setupNumpad() {
        int[] btnIds = {R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8,
                R.id.btn9, R.id.btn0};
        String[] digits = {"1","2","3","4","5","6","7","8","9","0"};

        for (int i = 0; i < btnIds.length; i++) {
            final String digit = digits[i];
            Button btn = findViewById(btnIds[i]);
            btn.setOnClickListener(v -> { if (!isLocked) onDigitPressed(digit); });
        }
        Button btnDelete = findViewById(R.id.btnDelete);
        btnDelete.setOnClickListener(v -> { if (!isLocked) onDeletePressed(); });
    }

    private void onDigitPressed(String digit) {
        if (pinInput.length() >= 4) return;
        pinInput.append(digit);
        updateDots();
        if (pinInput.length() == 4) verifyPin();
    }

    private void onDeletePressed() {
        if (pinInput.length() > 0) {
            pinInput.deleteCharAt(pinInput.length() - 1);
            updateDots();
        }
    }

    private void updateDots() {
        for (int i = 0; i < 4; i++) {
            dots[i].setBackgroundResource(
                    i < pinInput.length() ? R.drawable.dot_active : R.drawable.dot_inactive
            );
        }
    }

    private void verifyPin() {
        if (PinHashUtil.verify(pinInput.toString(), storedHash)) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        } else {
            failedAttempts++;
            pinInput.setLength(0);
            updateDots();
            int remaining = MAX_ATTEMPTS - failedAttempts;
            if (failedAttempts >= MAX_ATTEMPTS) {
                startLockout();
            } else {
                tvError.setVisibility(View.VISIBLE);
                tvError.setText(getString(R.string.pin_error_wrong, remaining));
            }
        }
    }

    private void startLockout() {
        isLocked = true;
        tvError.setVisibility(View.VISIBLE);
        new CountDownTimer(30000, 1000) {
            public void onTick(long ms) {
                tvError.setText(getString(R.string.pin_locked, (int)(ms / 1000)));
            }
            public void onFinish() {
                isLocked = false;
                failedAttempts = 0;
                tvError.setVisibility(View.INVISIBLE);
            }
        }.start();
    }
}