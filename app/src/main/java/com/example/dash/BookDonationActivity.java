package com.example.dash;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.dash.database.SQLiteHelper;
import java.util.Calendar;
import java.util.Locale;
import com.example.dash.utils.NotificationHelper; // Import này đã có

public class BookDonationActivity extends AppCompatActivity {

    Toolbar toolbar;
    EditText edtDonorName, edtPhoneNumber, edtEmail, edtDonationDate, edtNotes;
    Spinner spnBloodType, spnDonationTime, spnLocation;
    Button btnPickDate, btnBookDonation;
    SQLiteHelper dbHelper;
    String selectedBloodType, selectedTime, selectedLocation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_donation);

        dbHelper = new SQLiteHelper(this);

        // Ánh xạ views
        toolbar = findViewById(R.id.toolbar);
        edtDonorName = findViewById(R.id.edtDonorName);
        edtPhoneNumber = findViewById(R.id.edtPhoneNumber);
        edtEmail = findViewById(R.id.edtEmail);
        edtDonationDate = findViewById(R.id.edtDonationDate);
        edtNotes = findViewById(R.id.edtNotes);
        spnBloodType = findViewById(R.id.spnBloodType);
        spnDonationTime = findViewById(R.id.spnDonationTime);
        spnLocation = findViewById(R.id.spnLocation);
        btnPickDate = findViewById(R.id.btnPickDate);
        btnBookDonation = findViewById(R.id.btnBookDonation);

        // Thiết lập Toolbar
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Thiết lập Spinners
        setupSpinners();

        // Xử lý chọn ngày
        edtDonationDate.setFocusable(false); // Không cho phép gõ
        View.OnClickListener datePickerListener = v -> showDatePickerDialog();
        btnPickDate.setOnClickListener(datePickerListener);
        edtDonationDate.setOnClickListener(datePickerListener);

        // Xử lý nút đặt lịch
        btnBookDonation.setOnClickListener(v -> bookDonation());
    }

    private void setupSpinners() {
        // Nhóm máu
        String[] bloodTypes = {"A", "B", "AB", "O", "Không rõ"};
        ArrayAdapter<String> bloodAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, bloodTypes);
        bloodAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnBloodType.setAdapter(bloodAdapter);

        // Giờ hiến máu
        String[] timeSlots = {
                "08:00 - 09:00",
                "09:00 - 10:00",
                "10:00 - 11:00",
                "14:00 - 15:00",
                "15:00 - 16:00"
        };
        ArrayAdapter<String> timeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, timeSlots);
        timeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnDonationTime.setAdapter(timeAdapter);

        // Địa điểm
        String[] locations = {
                "Bệnh viện Chợ Rẫy (TP.HCM)",
                "Viện Huyết học - Truyền máu TW (Hà Nội)",
                "Bệnh viện Truyền máu Huyết học (TP.HCM)",
                "Địa điểm khác (ghi chú)"
        };
        ArrayAdapter<String> locationAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, locations);
        locationAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnLocation.setAdapter(locationAdapter);
    }

    private void showDatePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, monthOfYear, dayOfMonth) -> {
                    String selectedDate = String.format(Locale.getDefault(), "%02d/%02d/%d", dayOfMonth, (monthOfYear + 1), year1);
                    edtDonationDate.setText(selectedDate);
                }, year, month, day);

        // Không cho phép chọn ngày quá khứ
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private void bookDonation() {
        // Lấy dữ liệu
        String donorName = edtDonorName.getText().toString().trim();
        String phoneNumber = edtPhoneNumber.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String donationDate = edtDonationDate.getText().toString().trim();
        String notes = edtNotes.getText().toString().trim();
        selectedBloodType = spnBloodType.getSelectedItem().toString();
        selectedTime = spnDonationTime.getSelectedItem().toString();
        selectedLocation = spnLocation.getSelectedItem().toString();

        // Kiểm tra dữ liệu bắt buộc
        if (donorName.isEmpty() || phoneNumber.isEmpty() || donationDate.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ Tên, SĐT và Ngày hiến", Toast.LENGTH_SHORT).show();
            return;
        }

        // Lưu vào database
        long id = dbHelper.addDonationBooking(
                donorName, phoneNumber, email,
                selectedBloodType, donationDate, selectedTime,
                selectedLocation, notes
        );

        if (id > 0) {
            Toast.makeText(this, "Đặt lịch thành công! ID: " + id, Toast.LENGTH_LONG).show();

            // ⚠️ THÊM MỚI: Đặt lịch nhắc nhở (1 ngày trước)
            NotificationHelper.scheduleDonationReminder(
                    this,
                    donorName,
                    donationDate,
                    selectedTime,
                    selectedLocation
            );

            finish(); // Đóng màn hình sau khi đặt
        } else {
            Toast.makeText(this, "Đặt lịch thất bại!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish(); // Xử lý nút back trên Toolbar
        return true;
    }
}