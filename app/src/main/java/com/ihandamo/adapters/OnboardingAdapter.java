package com.ihandamo.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ihandamo.R;

public class OnboardingAdapter extends RecyclerView.Adapter<OnboardingAdapter.OnboardingViewHolder> {

    private final int[] icons = {
            R.drawable.ic_shield,
            R.drawable.ic_users,
            R.drawable.ic_bag
    };

    private final String[] titles = {
            "Welcome to iHandaMo",
            "Keep your family safe",
            "Ready at all times"
    };

    private final String[] descs = {
            "Your guide to family preparedness during disasters.",
            "Record each family member's information and medical data.",
            "Check your go-bag, find evacuation centers, and dial emergency hotlines instantly."
    };

    @NonNull
    @Override
    public OnboardingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_onboarding, parent, false);
        return new OnboardingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OnboardingViewHolder holder, int position) {
        holder.ivIcon.setImageResource(icons[position]);
        holder.tvTitle.setText(titles[position]);
        holder.tvDesc.setText(descs[position]);
    }

    @Override
    public int getItemCount() { return 3; }

    static class OnboardingViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvTitle, tvDesc;

        OnboardingViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon  = itemView.findViewById(R.id.ivIcon);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDesc  = itemView.findViewById(R.id.tvDesc);
        }
    }
}
