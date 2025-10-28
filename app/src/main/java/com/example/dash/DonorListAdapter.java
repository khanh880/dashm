package com.example.dash;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class DonorListAdapter extends RecyclerView.Adapter<DonorListAdapter.ViewHolder> {

    private List<Donor> donorList;

    public DonorListAdapter(List<Donor> donorList) {
        this.donorList = donorList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_donation, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Donor donor = donorList.get(position);
        holder.tvName.setText(donor.getName());
        holder.tvBlood.setText("Nhóm máu: " + donor.getBloodGroup());
        holder.tvDate.setText("Ngày hiến: " + donor.getDonationDate());
        holder.tvHospital.setText("Bệnh viện: " + donor.getHospital());
    }

    @Override
    public int getItemCount() {
        return donorList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvBlood, tvDate, tvHospital;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvDonorName);
            tvBlood = itemView.findViewById(R.id.tvBloodType);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvHospital = itemView.findViewById(R.id.tvVolume);
        }
    }
}
