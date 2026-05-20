package com.ihandamo.fragments.family;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ihandamo.R;
import com.ihandamo.adapters.FamilyMemberAdapter;
import com.ihandamo.database.DatabaseHelper;
import com.ihandamo.models.FamilyMember;

import java.util.List;

public class FamilyFragment extends Fragment {

    private FamilyMemberAdapter adapter;
    private DatabaseHelper db;
    private View layoutEmpty;
    private RecyclerView recycler;
    private TextView tvCount;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_family, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recycler    = view.findViewById(R.id.recyclerFamily);
        layoutEmpty = view.findViewById(R.id.layoutEmpty);
        tvCount     = view.findViewById(R.id.tvMemberCount);
        db          = new DatabaseHelper(requireContext());

        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setNestedScrollingEnabled(false);

        adapter = new FamilyMemberAdapter(db.getAllFamilyMembers(), member -> {
            Bundle args = new Bundle();
            args.putInt("memberId", member.getId());
            Navigation.findNavController(view)
                    .navigate(R.id.memberDetailFragment, args);
        });
        recycler.setAdapter(adapter);

        // Add button
        view.findViewById(R.id.fabAddMember).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.memberFormFragment));

        refreshList();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshList();
    }

    private void refreshList() {
        List<FamilyMember> members = db.getAllFamilyMembers();
        adapter.updateList(members);
        int count = members.size();
        tvCount.setText(count + " member" + (count != 1 ? "s" : "") + " registered");
        layoutEmpty.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
        recycler.setVisibility(count == 0 ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (db != null) db.close();
    }
}
