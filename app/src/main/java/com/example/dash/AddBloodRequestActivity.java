package com.example.dash;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.dash.database.SQLiteHelper;  // THÊM
import com.example.dash.utils.NotificationHelper;

public class AddBloodRequestActivity extends AppCompatActivity {

    EditText edtPatientName, edtQuantity;
    Spinner spnBloodType, spnStatus;
    Button btnSubmit;

    String bloodType, status;
    SQLiteHelper dbHelper;  // THÊM

    // Launcher để xin quyền thông báo
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    Toast.makeText(this, "Đã cấp quyền thông báo", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Bạn đã từ chối quyền thông báo", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_blood_request);

        // Xin quyền thông báo nếu Android 13+
        askNotificationPermission();

        dbHelper = new SQLiteHelper(this);  // THÊM - Khởi tạo database

        edtPatientName = findViewById(R.id.edtPatientName);
        edtQuantity = findViewById(R.id.edtQuantity);
        spnBloodType = findViewById(R.id.spnBloodType);
        spnStatus = findViewById(R.id.spnStatus);
        btnSubmit = findViewById(R.id.btnSubmit);

        // Danh sách nhóm máu
        String[] bloodTypes = {"A", "B", "AB", "O"};
        ArrayAdapter<String> adapter1 = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, bloodTypes);
        adapter1.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnBloodType.setAdapter(adapter1);

        spnBloodType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                bloodType = bloodTypes[i];
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) { }
        });

        // THAY ĐỔI: Danh sách tình trạng (3 mức độ)
        String[] statuses = {"Bình thường", "Khẩn cấp", "Cực kỳ khẩn cấp"};
        ArrayAdapter<String> adapter2 = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, statuses);
        adapter2.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnStatus.setAdapter(adapter2);

        spnStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                status = statuses[i];
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) { }
        });

        // Xử lý khi nhấn nút gửi
        btnSubmit.setOnClickListener(v -> {
            String patientName = edtPatientName.getText().toString().trim();
            String quantityStr = edtQuantity.getText().toString().trim();

            if (patientName.isEmpty() || quantityStr.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
                return;
            }

            int quantity = Integer.parseInt(quantityStr);

            // THÊM: Lưu vào database
            long id = dbHelper.addBloodRequest(patientName, bloodType, quantity, status);

            // THAY ĐỔI: Hiển thị thông báo nếu là khẩn cấp HOẶC cực kỳ khẩn cấp
            if (status.equals("Khẩn cấp") || status.equals("Cực kỳ khẩn cấp")) {
                NotificationHelper.showEmergencyNotification(
                        this,
                        patientName,
                        bloodType,
                        quantity
                );
            }

            Toast.makeText(this, "Đã gửi yêu cầu thành công! ID: " + id, Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    // Hàm xin quyền thông báo cho Android 13+
    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                // Xin quyền
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }
}