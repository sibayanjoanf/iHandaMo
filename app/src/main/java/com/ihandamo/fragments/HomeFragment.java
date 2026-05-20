package com.ihandamo.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.ihandamo.R;
import com.ihandamo.database.DatabaseHelper;
import com.ihandamo.models.HouseholdProfile;

public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onResume() {
        super.onResume();
        DatabaseHelper db = new DatabaseHelper(requireContext());
        HouseholdProfile profile = db.getHouseholdProfile();
        int[] gobagProgress = db.getGoBagProgress();
        db.close();

        TextView tvReadiness = requireView().findViewById(R.id.tvReadiness);
        ProgressBar progress = requireView().findViewById(R.id.progressReadiness);

        int packed  = gobagProgress[0];
        int total   = gobagProgress[1];
        int percent = total > 0 ? (packed * 100) / total : 0;
        tvReadiness.setText(getString(R.string.dashboard_gobag_status, percent));
        progress.setProgress(percent);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvReadiness  = view.findViewById(R.id.tvReadiness);
        TextView tvHeaderGreeting  = view.findViewById(R.id.tvHeaderGreeting);
        ProgressBar progress  = view.findViewById(R.id.progressReadiness);

        DatabaseHelper db = new DatabaseHelper(requireContext());
        HouseholdProfile profile = db.getHouseholdProfile();
        int[] gobagProgress = db.getGoBagProgress();
        db.close();

        if (profile != null) {
            tvHeaderGreeting.setText("Magandang araw, " + profile.getHouseholdName() + "!");
        }

        int packed = gobagProgress[0];
        int total  = gobagProgress[1];
        int percent = total > 0 ? (packed * 100) / total : 0;
        tvReadiness.setText(getString(R.string.dashboard_gobag_status, percent));
        progress.setProgress(percent);

        view.findViewById(R.id.cardFamily).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.familyFragment));

        view.findViewById(R.id.cardGoBag).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.goBagFragment));

        view.findViewById(R.id.cardEmergency).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.emergencyFragment));

        view.findViewById(R.id.cardReport).setOnClickListener(v -> { });
    }

    private void generateReport(View view) {
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Generate Report")
                .setMessage("Generate a PDF including:\n\n• Family Information\n• Go-Bag Checklist\n• Evacuation Centers\n• Emergency Hotlines\n\nSave to device?")
                .setPositiveButton("Generate", (d, w) -> {
                    try {
                        com.ihandamo.utils.PdfReportGenerator generator =
                                new com.ihandamo.utils.PdfReportGenerator(requireContext());
                        java.io.File file = generator.generate();

                        android.net.Uri uri = androidx.core.content.FileProvider.getUriForFile(
                                requireContext(),
                                "com.ihandamo.fileprovider",
                                file
                        );

                        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                                .setTitle("PDF Ready!")
                                .setMessage("File saved to: " + file.getName())
                                .setPositiveButton("View", (d2, w2) -> {
                                    android.content.Intent intent = new android.content.Intent(
                                            android.content.Intent.ACTION_VIEW);
                                    intent.setDataAndType(uri, "application/pdf");
                                    intent.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                    startActivity(intent);
                                })
                                .setNegativeButton("Share", (d2, w2) -> {
                                    android.content.Intent shareIntent = new android.content.Intent(
                                            android.content.Intent.ACTION_SEND);
                                    shareIntent.setType("application/pdf");
                                    shareIntent.putExtra(android.content.Intent.EXTRA_STREAM, uri);
                                    shareIntent.addFlags(
                                            android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                    startActivity(android.content.Intent.createChooser(
                                            shareIntent, "Share PDF"));
                                })
                                .setNeutralButton("Close", null)
                                .show();

                    } catch (Exception e) {
                        android.widget.Toast.makeText(requireContext(),
                                "Error generating report: " + e.getMessage(),
                                android.widget.Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}