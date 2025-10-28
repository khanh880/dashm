package com.example.dash;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dash.model.BloodTypeStat;

import java.util.List;

public class BloodTypeStatAdapter extends RecyclerView.Adapter<BloodTypeStatAdapter.ViewHolder> {

    private Context context;
    private List<BloodTypeStat> statList;

    public BloodTypeStatAdapter(Context context, List<BloodTypeStat> statList) {
        this.context = context;
        this.statList = statList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_blood_type_stat, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BloodTypeStat stat = statList.get(position);

        holder.txtBloodTypeIcon.setText(stat.getBloodType());
        holder.txtDonationCount.setText(stat.getDonationCount() + " lượt hiến");
        holder.txtTotalVolume.setText(stat.getTotalVolume() + " ml");
        holder.txtPercentage.setText(String.format("%.1f%%", stat.getPercentage()));

        // Màu sắc theo phần trăm
        if (stat.getPercentage() >= 20) {
            holder.txtPercentage.setTextColor(Color.parseColor("#4CAF50")); // Xanh lá
        } else if (stat.getPercentage() >= 10) {
            holder.txtPercentage.setTextColor(Color.parseColor("#FF9800")); // Cam
        } else {
            holder.txtPercentage.setTextColor(Color.parseColor("#757575")); // Xám
        }
    }

    @Override
    public int getItemCount() {
        return statList.size();
    }

    public void updateList(List<BloodTypeStat> newList) {
        this.statList = newList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtBloodTypeIcon, txtDonationCount, txtTotalVolume, txtPercentage;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtBloodTypeIcon = itemView.findViewById(R.id.txtBloodTypeIcon);
            txtDonationCount = itemView.findViewById(R.id.txtDonationCount);
            txtTotalVolume = itemView.findViewById(R.id.txtTotalVolume);
            txtPercentage = itemView.findViewById(R.id.txtPercentage);
        }
    }
}