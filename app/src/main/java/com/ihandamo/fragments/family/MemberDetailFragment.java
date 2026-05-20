package com.ihandamo.fragments.family;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.ihandamo.R;
import com.ihandamo.database.DatabaseHelper;
import com.ihandamo.models.FamilyMember;

public class MemberDetailFragment extends Fragment {

    private DatabaseHelper db;
    private FamilyMember member;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_member_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = new DatabaseHelper(requireContext());
        int memberId = getArguments() != null ? getArguments().getInt("memberId", -1) : -1;

        // Find member
        for (FamilyMember m : db.getAllFamilyMembers()) {
            if (m.getId() == memberId) { member = m; break; }
        }

        if (member == null) {
            Navigation.findNavController(view).popBackStack();
            return;
        }

        view.findViewById(R.id.btnBack).setOnClickListener(v ->
                Navigation.findNavController(v).popBackStack());

        // Avatar
        String initial = member.getName() != null && !member.getName().isEmpty()
                ? String.valueOf(member.getName().charAt(0)).toUpperCase() : "?";
        ((TextView) view.findViewById(R.id.tvDetailAvatar)).setText(initial);
        ((TextView) view.findViewById(R.id.tvDetailName)).setText(member.getName());
        String nick = member.getNickname() != null && !member.getNickname().isEmpty()
                ? "\"" + member.getNickname() + "\"" : "";
        ((TextView) view.findViewById(R.id.tvDetailNickname)).setText(nick);

        // Detail rows
        setRow(view.findViewById(R.id.rowAge),         "Age",             member.getAge() + " y/o");
        setRow(view.findViewById(R.id.rowGender),      "Sex",         member.getGender());
        setRow(view.findViewById(R.id.rowBloodType),   "Blood Type",      member.getBloodType());
        setRow(view.findViewById(R.id.rowMedical),     "Medical Condition", orNone(member.getMedicalConditions()));
        setRow(view.findViewById(R.id.rowMedications), "Medicine",        orNone(member.getMedications()));
        setRow(view.findViewById(R.id.rowEcName),      "Name",         orNone(member.getEmergencyContactName()));
        setRow(view.findViewById(R.id.rowEcNumber),    "Phone",           orNone(member.getEmergencyContactNumber()));

        // Edit
        view.findViewById(R.id.btnEditMember).setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putInt("memberId", member.getId());
            Navigation.findNavController(v).navigate(R.id.memberFormFragment, args);
        });

        // Delete
        view.findViewById(R.id.btnDeleteMember).setOnClickListener(v ->
                new AlertDialog.Builder(requireContext())
                        .setTitle("Delete Member")
                        .setMessage(getString(R.string.delete_member_confirm))
                        .setPositiveButton(getString(R.string.btn_delete), (d, w) -> {
                            db.deleteFamilyMember(member.getId());
                            Navigation.findNavController(v).popBackStack();
                        })
                        .setNegativeButton(getString(R.string.btn_cancel), null)
                        .show()
        );
    }

    private void setRow(View row, String label, String value) {
        ((TextView) row.findViewById(R.id.tvLabel)).setText(label);
        ((TextView) row.findViewById(R.id.tvValue)).setText(value);
    }

    private String orNone(String value) {
        return (value == null || value.isEmpty()) ? "—" : value;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (db != null) db.close();
    }
}