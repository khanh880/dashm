package com.example.dash;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import java.util.List;

public class DonationHistoryAdapter extends BaseAdapter {

    private Context context;
    private List<DonationRecord> donationList;

    public DonationHistoryAdapter(Context context, List<DonationRecord> donationList) {
        this.context = context;
        this.donationList = donationList;
    }

    @Override
    public int getCount() {
        return donationList.size();
    }

    @Override
    public Object getItem(int position) {
        return donationList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_donation_record, parent, false);
        }

        DonationRecord record = donationList.get(position);

        TextView tvDate = convertView.findViewById(R.id.tvDate);
        TextView tvLocation = convertView.findViewById(R.id.tvLocation);
        TextView tvVolume = convertView.findViewById(R.id.tvVolume);

        tvDate.setText(record.getDate());
        tvLocation.setText(record.getLocation());
        tvVolume.setText(record.getQuantity());

        return convertView;
    }
}
