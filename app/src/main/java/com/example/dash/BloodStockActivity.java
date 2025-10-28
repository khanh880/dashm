package com.example.dash;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.dash.database.SQLiteHelper;
import com.example.dash.model.BloodStock;
import java.util.ArrayList;
import java.util.List;

public class BloodStockActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private BloodStockAdapter adapter;
    private SQLiteHelper dbHelper;
    private List<BloodStock> stockList;
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blood_stock);

        // Toolbar
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recyclerView = findViewById(R.id.recyclerViewStock);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        dbHelper = new SQLiteHelper(this);
        stockList = new ArrayList<>();

        adapter = new BloodStockAdapter(this, stockList);
        recyclerView.setAdapter(adapter);

        // Xử lý khi nhấn nút + hoặc -
        adapter.setOnStockUpdateListener((bloodType, quantityToAdd) -> {
            dbHelper.addOrUpdateBloodStock(bloodType, quantityToAdd);
            // Load lại danh sách
            loadStockData();
        });

        loadStockData();
    }

    private void loadStockData() {
        stockList = dbHelper.getAllBloodStock();
        adapter.updateList(stockList);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStockData();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish(); // Nút back trên toolbar
        return true;
    }
}