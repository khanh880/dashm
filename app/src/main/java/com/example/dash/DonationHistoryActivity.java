package com.example.dash;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class DonationHistoryActivity extends AppCompatActivity {

    private ListView listView;
    private TextView tvEmpty;
    private DonationHistoryAdapter adapter;
    private List<DonationRecord> donationList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donation_history);

        listView = findViewById(R.id.listViewHistory);
        tvEmpty = findViewById(R.id.tvEmpty);

        // Lấy dữ liệu người dùng (giả lập)
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String userEmail = prefs.getString("email", "user@example.com");

        // Giả lập danh sách hiến máu (sau này bạn có thể thay bằng dữ liệu từ SQLite hoặc Firebase)
        donationList = new ArrayList<>();
        donationList.add(new DonationRecord("01/01/2023", "Bệnh viện Trung Ương", "350ml"));
        donationList.add(new DonationRecord("15/05/2023", "Bệnh viện Quận 5", "400ml"));
        donationList.add(new DonationRecord("10/09/2024", "Trung tâm Hiến máu HCM", "450ml"));

        if (donationList.isEmpty()) {
            tvEmpty.setVisibility(TextView.VISIBLE);
        } else {
            tvEmpty.setVisibility(TextView.GONE);
            adapter = new DonationHistoryAdapter(this, donationList);
            listView.setAdapter(adapter);
        }
    }
}
