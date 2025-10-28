package com.example.dash;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dash.database.SQLiteHelper;
import com.example.dash.model.ApprovalRequest;

import java.util.ArrayList;
import java.util.List;

public class ApproveRequestsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ApprovalAdapter adapter;
    private SQLiteHelper dbHelper;
    private List<ApprovalRequest> approvalRequests;
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_approve_requests);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recyclerView = findViewById(R.id.recyclerViewApproval);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        dbHelper = new SQLiteHelper(this);
        approvalRequests = new ArrayList<>();

        adapter = new ApprovalAdapter(this, approvalRequests);
        recyclerView.setAdapter(adapter);

        adapter.setOnApprovalActionListener(() -> {
            loadPendingRequests();
        });

        loadPendingRequests();
    }

    private void loadPendingRequests() {
        approvalRequests = dbHelper.getPendingApprovalRequests();
        adapter.updateList(approvalRequests);

        if (approvalRequests.isEmpty()) {
            Toast.makeText(this, "Không có yêu cầu chờ duyệt", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Có " + approvalRequests.size() + " yêu cầu chờ duyệt", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPendingRequests();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}