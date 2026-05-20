package com.ihandamo.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.ihandamo.R;
import com.ihandamo.database.DatabaseHelper;
import com.ihandamo.models.HouseholdProfile;
import com.ihandamo.utils.PinHashUtil;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PinSetupActivity extends AppCompatActivity {

    private View[] dots;
    private StringBuilder pinInput = new StringBuilder();
    private String firstPin = null;
    private boolean isConfirming = false;
    private TextView tvTitle, tvDesc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pin_setup);

        tvTitle = findViewById(R.id.tvPinTitle);
        tvDesc  = findViewById(R.id.tvPinDesc);

        dots = new View[]{
                findViewById(R.id.dot1),
                findViewById(R.id.dot2),
                findViewById(R.id.dot3),
                findViewById(R.id.dot4)
        };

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
            btn.setOnClickListener(v -> onDigitPressed(digit));
        }

        Button btnDelete = findViewById(R.id.btnDelete);
        btnDelete.setOnClickListener(v -> onDeletePressed());
    }

    private void onDigitPressed(String digit) {
        if (pinInput.length() >= 4) return;
        pinInput.append(digit);
        updateDots();
        if (pinInput.length() == 4) onPinComplete();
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

    private void onPinComplete() {
        if (!isConfirming) {
            firstPin = pinInput.toString();
            isConfirming = true;
            pinInput.setLength(0);
            updateDots();
            tvTitle.setText(getString(R.string.pin_confirm_title));
            tvDesc.setText("");
        } else {
            if (pinInput.toString().equals(firstPin)) {
                saveAndProceed(firstPin);
            } else {
                Toast.makeText(this, getString(R.string.pin_error_mismatch), Toast.LENGTH_SHORT).show();
                isConfirming = false;
                firstPin = null;
                pinInput.setLength(0);
                updateDots();
                tvTitle.setText(getString(R.string.pin_setup_title));
                tvDesc.setText(getString(R.string.pin_setup_desc));
            }
        }
    }

    private void saveAndProceed(String pin) {
        String pinHash = PinHashUtil.hash(pin);
        String createdAt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .format(new Date());

        Intent intent = getIntent();
        HouseholdProfile profile = new HouseholdProfile(
                intent.getStringExtra("household_name"),
                intent.getStringExtra("street"),
                intent.getStringExtra("barangay"),
                intent.getStringExtra("municipality"),
                intent.getStringExtra("province"),
                intent.getStringExtra("head"),
                intent.getStringExtra("contact"),
                pinHash
        );
        profile.setCreatedAt(createdAt);

        DatabaseHelper db = new DatabaseHelper(this);
        db.saveHouseholdProfile(profile);
        db.close();

        startActivity(new Intent(this, MainActivity.class));
        finishAffinity();
    }
}