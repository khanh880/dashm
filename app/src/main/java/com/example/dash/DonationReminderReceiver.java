package com.example.dash;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import com.example.dash.utils.NotificationHelper;

public class DonationReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        // Ghi log để kiểm tra xem báo thức có chạy không
        Log.d("ReminderReceiver", "Báo thức đã được kích hoạt!");

        // Lấy thông tin đã gửi kèm
        String patientName = intent.getStringExtra("DONOR_NAME");
        String donationDate = intent.getStringExtra("DONATION_DATE");
        String donationTime = intent.getStringExtra("DONATION_TIME");
        String location = intent.getStringExtra("LOCATION");

        String title = "Lịch hiến máu ngày mai! 🩸";
        String message = "Nhắc bạn: Lịch hiến máu vào " + donationTime +
                " ngày " + donationDate + " tại " + location;

        // Dùng NotificationHelper để hiển thị thông báo
        // (Chúng ta sẽ thêm hàm này ở Bước 3)
        NotificationHelper.showReminderNotification(context, title, message);
    }
}