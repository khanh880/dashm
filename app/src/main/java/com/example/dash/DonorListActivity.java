package com.example.dash;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class DonorListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private DonorListAdapter adapter;
    private List<Donor> donorList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donor_list);

        recyclerView = findViewById(R.id.recyclerDonor);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        donorList = new ArrayList<>();
        donorList.add(new Donor(1, "Nguyễn Văn A", "O+", "01/08/2024", "BV Trung Ương"));
        donorList.add(new Donor(2, "Trần Thị B", "A-", "15/09/2024", "TT Hiến Máu HCM"));
        donorList.add(new Donor(3, "Lê Văn C", "B+", "20/07/2024", "BV 115"));

        adapter = new DonorListAdapter(donorList);
        recyclerView.setAdapter(adapter);
    }
}
