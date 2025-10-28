package com.example.dash;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import com.bumptech.glide.Glide;
import com.google.android.material.navigation.NavigationView;
import android.widget.ImageView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private ImageView gifBlood;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        toolbar = findViewById(R.id.toolbar);
        gifBlood = findViewById(R.id.gifBlood);

        // Thanh toolbar + toggle
        setSupportActionBar(toolbar);
        ActionBarDrawerToggle toggle =
                new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.open, R.string.close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Load ảnh động
        Glide.with(this).asGif().load(R.drawable.blood_animation).into(gifBlood);

        // Cập nhật menu dựa vào trạng thái đăng nhập
        updateMenuVisibility();

        // Xử lý chọn menu
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                Toast.makeText(this, "Trang chủ", Toast.LENGTH_SHORT).show();

            } else if (id == R.id.nav_add_request) {
                startActivity(new Intent(this, AddBloodRequestActivity.class));

            } else if (id == R.id.nav_blood_list) {
                startActivity(new Intent(this, BloodListActivity.class));
                // THÊM MỚI: Phê duyệt yêu cầu
            } else if (id == R.id.nav_approve) {
                startActivity(new Intent(this, ApproveRequestsActivity.class));


            } else if (id == R.id.nav_tracking) {
                startActivity(new Intent(this, BloodTrackingActivity.class));

            } else if (id == R.id.nav_stock) {
                startActivity(new Intent(this, BloodStockActivity.class));

            } else if (id == R.id.nav_book_donation) {
                startActivity(new Intent(this, BookDonationActivity.class));

                // ⚡️ THÊM MỚI: Xem lịch sử hiến máu
            } else if (id == R.id.nav_donation_history) {
                startActivity(new Intent(this, DonationHistoryActivity.class));

                // ⚡️ THÊM MỚI: Xem danh sách người hiến máu
            } else if (id == R.id.nav_donor_list) {
                startActivity(new Intent(this, DonorListActivity.class));
            } else if (id == R.id.nav_statistics) {
                startActivity(new Intent(this, DonationStatisticsActivity.class));

            } else if (id == R.id.nav_login) {
                startActivity(new Intent(this, LoginActivity.class));

            } else if (id == R.id.nav_register) {
                startActivity(new Intent(this, RegisterActivity.class));

            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));

            } else if (id == R.id.nav_logout) {
                // Đăng xuất
                SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
                prefs.edit().putBoolean("isLoggedIn", false).apply();

                Toast.makeText(this, "Đã đăng xuất", Toast.LENGTH_SHORT).show();

                // Cập nhật lại menu
                updateMenuVisibility();

                // Làm mới Activity
                Intent intent = new Intent(this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }

            drawerLayout.closeDrawers();
            return true;
        });
    }

    private void updateMenuVisibility() {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);
        Menu menu = navigationView.getMenu();

        // Ẩn/hiện group dựa theo trạng thái đăng nhập
        menu.setGroupVisible(R.id.group_logged_out, !isLoggedIn);
        menu.setGroupVisible(R.id.group_logged_in, isLoggedIn);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Khi quay lại MainActivity (sau Login/Register), tự cập nhật lại menu
        updateMenuVisibility();
    }
}
