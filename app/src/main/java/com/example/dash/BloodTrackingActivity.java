package com.example.dash;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dash.database.SQLiteHelper;
import com.example.dash.model.BloodRequest;

import java.util.ArrayList;
import java.util.List;

public class BloodTrackingActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private BloodTrackingAdapter adapter;
    private SQLiteHelper dbHelper;
    private List<BloodRequest> bloodRequests;
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blood_tracking);

        // Thiết lập Toolbar
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recyclerView = findViewById(R.id.recyclerViewTracking);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        dbHelper = new SQLiteHelper(this);
        bloodRequests = new ArrayList<>();

        // Khởi tạo adapter
        adapter = new BloodTrackingAdapter(this, bloodRequests);
        recyclerView.setAdapter(adapter);

        // Lắng nghe sự kiện cập nhật trạng thái
        adapter.setOnStatusUpdateListener(() -> {
            loadBloodRequests(); // Load lại dữ liệu
        });

        // Load dữ liệu
        loadBloodRequests();
    }

    private void loadBloodRequests() {
        bloodRequests = dbHelper.getAllBloodRequests();
        adapter.updateList(bloodRequests);

        if (bloodRequests.isEmpty()) {
            Toast.makeText(this, "Chưa có yêu cầu máu nào", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBloodRequests();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}