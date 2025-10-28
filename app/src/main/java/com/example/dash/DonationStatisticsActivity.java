package com.example.dash;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dash.database.SQLiteHelper;
import com.example.dash.model.BloodTypeStat;

import java.util.ArrayList;
import java.util.List;

public class DonationStatisticsActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView txtTotalDonations, txtTotalVolume, txtTopDonor;
    private RecyclerView recyclerViewBloodTypeStats;
    private BloodTypeStatAdapter adapter;
    private SQLiteHelper dbHelper;
    private List<BloodTypeStat> statList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donation_statistics);

        // Thiết lập Toolbar
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Ánh xạ views
        txtTotalDonations = findViewById(R.id.txtTotalDonations);
        txtTotalVolume = findViewById(R.id.txtTotalVolume);
        txtTopDonor = findViewById(R.id.txtTopDonor);
        recyclerViewBloodTypeStats = findViewById(R.id.recyclerViewBloodTypeStats);

        recyclerViewBloodTypeStats.setLayoutManager(new LinearLayoutManager(this));

        dbHelper = new SQLiteHelper(this);
        statList = new ArrayList<>();

        // Khởi tạo adapter
        adapter = new BloodTypeStatAdapter(this, statList);
        recyclerViewBloodTypeStats.setAdapter(adapter);

        // Load thống kê
        loadStatistics();
    }

    private void loadStatistics() {
        // Tổng số lượt hiến
        int totalDonations = dbHelper.getTotalDonationCount();
        txtTotalDonations.setText(String.valueOf(totalDonations));

        // Tổng lượng máu (ml)
        int totalVolume = dbHelper.getTotalBloodVolume();
        txtTotalVolume.setText(String.valueOf(totalVolume));

        // Thống kê theo nhóm máu
        statList = dbHelper.getBloodTypeStatistics();
        adapter.updateList(statList);

        // Top người hiến
        String topDonor = dbHelper.getTopDonor();
        txtTopDonor.setText(topDonor);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStatistics();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}