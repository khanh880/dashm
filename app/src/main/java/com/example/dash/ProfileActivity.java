package com.example.dash;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Khớp đúng ID trong layout XML
        TextView tvName = findViewById(R.id.tvName);
        TextView tvEmail = findViewById(R.id.tvEmail);

        // Hiển thị thông tin người dùng
        tvName.setText("Tên: Admin");
        tvEmail.setText("Email: admin@gmail.com");
    }
}
