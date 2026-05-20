package com.ihandamo.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ihandamo.R;
import com.ihandamo.models.FamilyMember;

import java.util.List;

public class FamilyMemberAdapter extends RecyclerView.Adapter<FamilyMemberAdapter.ViewHolder> {

    public interface OnMemberClickListener {
        void onMemberClick(FamilyMember member);
    }

    private List<FamilyMember> members;
    private OnMemberClickListener listener;

    public FamilyMemberAdapter(List<FamilyMember> members, OnMemberClickListener listener) {
        this.members  = members;
        this.listener = listener;
    }

    public void updateList(List<FamilyMember> newList) {
        this.members = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_family_member, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FamilyMember member = members.get(position);

        // Avatar — first letter of name
        String initial = member.getName() != null && !member.getName().isEmpty()
                ? String.valueOf(member.getName().charAt(0)).toUpperCase()
                : "?";
        holder.tvAvatar.setText(initial);

        holder.tvName.setText(member.getName());

        String details = member.getAge() + " y/o";
        if (member.getBloodType() != null && !member.getBloodType().isEmpty()
                && !member.getBloodType().equals("Unknown")) {
            details += "  •  Blood type not specified";
        }
        holder.tvDetails.setText(details);

        if (member.getMedicalConditions() != null
                && !member.getMedicalConditions().isEmpty()) {
            holder.tvBadge.setVisibility(View.VISIBLE);
            holder.tvBadge.setText(member.getMedicalConditions().split(",")[0].trim());
        } else {
            holder.tvBadge.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> listener.onMemberClick(member));
    }

    @Override
    public int getItemCount() { return members.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvAvatar, tvName, tvDetails, tvBadge;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAvatar  = itemView.findViewById(R.id.tvAvatar);
            tvName    = itemView.findViewById(R.id.tvMemberName);
            tvDetails = itemView.findViewById(R.id.tvMemberDetails);
            tvBadge   = itemView.findViewById(R.id.tvMedicalBadge);
        }
    }
}