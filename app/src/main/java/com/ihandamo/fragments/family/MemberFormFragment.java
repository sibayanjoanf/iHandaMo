package com.ihandamo.fragments.family;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.google.android.material.textfield.TextInputEditText;
import com.ihandamo.R;
import com.ihandamo.database.DatabaseHelper;
import com.ihandamo.models.FamilyMember;

public class MemberFormFragment extends Fragment {

    private TextInputEditText etName, etNickname, etAge, etMedical, etMedications,
            etEcName, etEcNumber;
    private AutoCompleteTextView spinnerGender, spinnerBloodType;
    private TextView tvFormAvatar, tvFormTitle;
    private DatabaseHelper db;
    private int memberId = -1;
    private FamilyMember existingMember;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_member_form, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = new DatabaseHelper(requireContext());

        tvFormAvatar  = view.findViewById(R.id.tvFormAvatar);
        tvFormTitle   = view.findViewById(R.id.tvFormTitle);
        etName        = view.findViewById(R.id.etName);
        etNickname    = view.findViewById(R.id.etNickname);
        etAge         = view.findViewById(R.id.etAge);
        etMedical     = view.findViewById(R.id.etMedicalConditions);
        etMedications = view.findViewById(R.id.etMedications);
        etEcName      = view.findViewById(R.id.etEmergencyContactName);
        etEcNumber    = view.findViewById(R.id.etEmergencyContactNumber);
        spinnerGender    = view.findViewById(R.id.spinnerGender);
        spinnerBloodType = view.findViewById(R.id.spinnerBloodType);

        requireActivity().getOnBackPressedDispatcher().addCallback(
                getViewLifecycleOwner(),
                new androidx.activity.OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        Navigation.findNavController(requireView()).popBackStack();
                    }
                }
        );

        // Back button
        view.findViewById(R.id.btnBack).setOnClickListener(v ->
                Navigation.findNavController(v).popBackStack());

        // Gender dropdown
        String[] genders = {"Male", "Female", "Prefer not to say"};
        spinnerGender.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, genders));

        // Blood type dropdown
        String[] bloodTypes = {"Unknown", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        spinnerBloodType.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, bloodTypes));

        // Live avatar
        etName.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateAvatar(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        if (getArguments() != null) {
            memberId = getArguments().getInt("memberId", -1);
        }

        if (memberId != -1) {
            tvFormTitle.setText("Edit Member");
            loadMemberData();
        }

        Button btnSave = view.findViewById(R.id.btnSaveMember);
        btnSave.setOnClickListener(v -> saveMember(view));
    }

    private void updateAvatar(String name) {
        if (name == null || name.trim().isEmpty()) {
            tvFormAvatar.setText("?");
            return;
        }
        String[] parts = name.trim().split("\\s+");
        String initials;
        if (parts.length >= 2) {
            initials = String.valueOf(parts[0].charAt(0)).toUpperCase()
                    + String.valueOf(parts[parts.length - 1].charAt(0)).toUpperCase();
        } else {
            initials = String.valueOf(parts[0].charAt(0)).toUpperCase();
        }
        tvFormAvatar.setText(initials);
    }

    private void loadMemberData() {
        for (FamilyMember m : db.getAllFamilyMembers()) {
            if (m.getId() == memberId) {
                existingMember = m;
                break;
            }
        }
        if (existingMember == null) return;

        etName.setText(existingMember.getName());
        etNickname.setText(existingMember.getNickname());
        etAge.setText(String.valueOf(existingMember.getAge()));
        spinnerGender.setText(existingMember.getGender(), false);
        spinnerBloodType.setText(existingMember.getBloodType(), false);
        etMedical.setText(existingMember.getMedicalConditions());
        etMedications.setText(existingMember.getMedications());
        etEcName.setText(existingMember.getEmergencyContactName());
        etEcNumber.setText(existingMember.getEmergencyContactNumber());
        updateAvatar(existingMember.getName());
    }

    private void saveMember(View view) {
        String name   = etName.getText() != null ? etName.getText().toString().trim() : "";
        String ageStr = etAge.getText() != null ? etAge.getText().toString().trim() : "";

        if (TextUtils.isEmpty(name)) {
            etName.setError(getString(R.string.error_required));
            return;
        }
        if (TextUtils.isEmpty(ageStr)) {
            etAge.setError(getString(R.string.error_required));
            return;
        }

        FamilyMember member = new FamilyMember();
        member.setName(name);
        member.setNickname(etNickname.getText() != null
                ? etNickname.getText().toString().trim() : "");
        member.setAge(Integer.parseInt(ageStr));
        member.setGender(spinnerGender.getText().toString());
        member.setBloodType(spinnerBloodType.getText().toString());
        member.setMedicalConditions(etMedical.getText() != null
                ? etMedical.getText().toString().trim() : "");
        member.setMedications(etMedications.getText() != null
                ? etMedications.getText().toString().trim() : "");
        member.setEmergencyContactName(etEcName.getText() != null
                ? etEcName.getText().toString().trim() : "");
        member.setEmergencyContactNumber(etEcNumber.getText() != null
                ? etEcNumber.getText().toString().trim() : "");

        if (memberId == -1) {
            db.addFamilyMember(member);
            Toast.makeText(requireContext(), "Member added!", Toast.LENGTH_SHORT).show();
        } else {
            member.setId(memberId);
            db.updateFamilyMember(member);
            Toast.makeText(requireContext(), "Member updated!", Toast.LENGTH_SHORT).show();
        }

        Navigation.findNavController(view).popBackStack();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (db != null) db.close();
    }
}
