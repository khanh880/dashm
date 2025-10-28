package com.example.dash;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dash.database.SQLiteHelper;
import com.example.dash.model.BloodRequest;

import java.util.ArrayList;
import java.util.List;

public class BloodListActivity extends AppCompatActivity {

    ListView listView;  // GIỮ LẠI (dùng cho cách hiển thị cũ nếu cần)
    RecyclerView recyclerView;  // THÊM MỚI (dùng cho cách hiển thị mới)
    SQLiteHelper dbHelper;
    BloodRequestAdapter adapter;  // THÊM MỚI
    List<BloodRequest> bloodRequests;  // THÊM MỚI

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blood_list);

        dbHelper = new SQLiteHelper(this);

        // CÁCH 1: Hiển thị đơn giản bằng ListView (CODE CŨ - GIỮ LẠI)
        listView = findViewById(R.id.lvBloodRequests);
        if (listView != null) {
            loadSimpleList();
        }

        // CÁCH 2: Hiển thị chi tiết bằng RecyclerView (CODE MỚI - THÊM)
        recyclerView = findViewById(R.id.recyclerViewBloodList);
        if (recyclerView != null) {
            loadDetailedList();
        }
    }

    // HÀM CŨ - GIỮ LẠI
    private void loadSimpleList() {
        ArrayList<String> data = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM blood_requests", null);
        while (cursor.moveToNext()) {
            String line = cursor.getString(1) + " - " + cursor.getString(2) + " (" + cursor.getString(3) + ")";
            data.add(line);
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, data);
        listView.setAdapter(adapter);
    }

    // HÀM MỚI - THÊM (Hiển thị chi tiết với RecyclerView)
    private void loadDetailedList() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        bloodRequests = new ArrayList<>();

        // Khởi tạo adapter
        adapter = new BloodRequestAdapter(this, bloodRequests);
        recyclerView.setAdapter(adapter);

        // Xử lý click vào item
        adapter.setOnItemClickListener(request -> {
            Toast.makeText(this,
                    "Yêu cầu ID: " + request.getId() + "\n" +
                            "Bệnh nhân: " + request.getPatientName() + "\n" +
                            "Nhóm máu: " + request.getBloodType() + "\n" +
                            "Số lượng: " + request.getQuantity() + " túi\n" +
                            "Mức độ: " + request.getPriorityStatus() + "\n" +
                            "Trạng thái: " + request.getProcessStatus(),
                    Toast.LENGTH_LONG).show();
        });

        // Load dữ liệu
        loadBloodRequests();
    }

    // HÀM MỚI - THÊM
    private void loadBloodRequests() {
        bloodRequests = dbHelper.getAllBloodRequests();
        adapter.updateList(bloodRequests);

        if (bloodRequests.isEmpty()) {
            Toast.makeText(this, "Chưa có yêu cầu máu nào", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Có " + bloodRequests.size() + " yêu cầu", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Tự động load lại khi quay về màn hình này
        if (recyclerView != null) {
            loadBloodRequests();
        } else if (listView != null) {
            loadSimpleList();
        }
    }
}