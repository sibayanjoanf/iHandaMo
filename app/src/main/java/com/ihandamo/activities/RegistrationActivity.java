package com.ihandamo.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.ihandamo.R;

public class RegistrationActivity extends AppCompatActivity {

    private TextInputEditText etHouseholdName, etStreet, etBarangay,
            etMunicipality, etProvince, etHead, etContact;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        etHouseholdName = findViewById(R.id.etHouseholdName);
        etStreet        = findViewById(R.id.etStreet);
        etBarangay      = findViewById(R.id.etBarangay);
        etMunicipality  = findViewById(R.id.etMunicipality);
        etProvince      = findViewById(R.id.etProvince);
        etHead          = findViewById(R.id.etHead);
        etContact       = findViewById(R.id.etContact);

        Button btnNext = findViewById(R.id.btnNextPin);
        btnNext.setOnClickListener(v -> {
            if (validateInputs()) {
                Intent intent = new Intent(this, PinSetupActivity.class);
                intent.putExtra("household_name",  etHouseholdName.getText().toString().trim());
                intent.putExtra("street",          etStreet.getText().toString().trim());
                intent.putExtra("barangay",        etBarangay.getText().toString().trim());
                intent.putExtra("municipality",    etMunicipality.getText().toString().trim());
                intent.putExtra("province",        etProvince.getText().toString().trim());
                intent.putExtra("head",            etHead.getText().toString().trim());
                intent.putExtra("contact",         etContact.getText().toString().trim());
                startActivity(intent);
            }
        });
    }

    private boolean validateInputs() {
        boolean valid = true;

        if (TextUtils.isEmpty(etHouseholdName.getText())) {
            etHouseholdName.setError(getString(R.string.error_required));
            etHouseholdName.requestFocus();
            valid = false;
        }
        if (TextUtils.isEmpty(etBarangay.getText())) {
            etBarangay.setError(getString(R.string.error_required));
            if (valid) etBarangay.requestFocus();
            valid = false;
        }
        if (TextUtils.isEmpty(etMunicipality.getText())) {
            etMunicipality.setError(getString(R.string.error_required));
            if (valid) etMunicipality.requestFocus();
            valid = false;
        }
        if (TextUtils.isEmpty(etHead.getText())) {
            etHead.setError(getString(R.string.error_required));
            if (valid) etHead.requestFocus();
            valid = false;
        }
        if (TextUtils.isEmpty(etContact.getText())) {
            etContact.setError(getString(R.string.error_required));
            if (valid) etContact.requestFocus();
            valid = false;
        }
        return valid;
    }
}