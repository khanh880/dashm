package com.example.dash.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.app.AlarmManager; // ⚠️ THÊM IMPORT
import android.util.Log; // ⚠️ THÊM IMPORT
import java.text.ParseException; // ⚠️ THÊM IMPORT
import java.text.SimpleDateFormat; // ⚠️ THÊM IMPORT
import java.util.Calendar; // ⚠️ THÊM IMPORT
import java.util.Date; // ⚠️ THÊM IMPORT
import java.util.Locale; // ⚠️ THÊM IMPORT

import androidx.core.app.NotificationCompat;

import com.example.dash.BloodListActivity;
import com.example.dash.MainActivity; // ⚠️ THÊM IMPORT
import com.example.dash.R;
import com.example.dash.DonationReminderReceiver; // ⚠️ THÊM IMPORT

public class NotificationHelper {

    private static final String CHANNEL_ID = "blood_alert_channel";

    // =================================================================
    // =========== HÀM CŨ CỦA BẠN (Thông báo khẩn cấp) ============
    // =================================================================
    public static void showEmergencyNotification(Context context, String patientName, String bloodType, int quantity) {
        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // Tạo Notification Channel (Android 8.0+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Cảnh báo khẩn cấp";
            String description = "Thông báo khi có yêu cầu hiến máu khẩn cấp";
            int importance = NotificationManager.IMPORTANCE_HIGH;

            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }

        // Intent khi người dùng nhấn vào thông báo
        Intent intent = new Intent(context, BloodListActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Nội dung thông báo
        String title = "🚨 Yêu cầu máu khẩn cấp!";
        String message = "Bệnh nhân " + patientName + " cần " + quantity + " túi máu loại " + bloodType;

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_blood_drop)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        if (notificationManager != null) {
            notificationManager.notify((int) System.currentTimeMillis(), builder.build());
        }
    }

    // =================================================================
    // ============== ⚠️ HÀM MỚI 1 (Hiển thị nhắc lịch) ==============
    // =================================================================
    public static void showReminderNotification(Context context, String title, String message) {
        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // Tạo Notification Channel (Android 8.0+)
        // (Dùng chung CHANNEL_ID cũ)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Nhắc nhở hiến máu";
            String description = "Thông báo nhắc nhở lịch hiến máu";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }

        // Intent khi người dùng nhấn vào thông báo (mở app)
        Intent intent = new Intent(context, MainActivity.class); // Mở màn hình chính
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_blood_drop)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message)) // Cho phép hiện tin nhắn dài
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        if (notificationManager != null) {
            notificationManager.notify((int) System.currentTimeMillis(), builder.build());
        }
    }

    // =================================================================
    // ============= ⚠️ HÀM MỚI 2 (Đặt lịch hẹn giờ) ================
    // =================================================================
    public static void scheduleDonationReminder(Context context, String donorName, String donationDate,
                                                String donationTime, String location) {

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        // Tạo Intent để gọi đến DonationReminderReceiver
        Intent intent = new Intent(context, DonationReminderReceiver.class);
        intent.putExtra("DONOR_NAME", donorName);
        intent.putExtra("DONATION_DATE", donationDate);
        intent.putExtra("DONATION_TIME", donationTime);
        intent.putExtra("LOCATION", location);

        // Request code phải là duy nhất cho mỗi báo thức
        int requestCode = (int) System.currentTimeMillis();
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Tính toán thời gian nhắc nhở (1 ngày TRƯỚC ngày hẹn)
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        try {
            Date date = sdf.parse(donationDate);
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);

            // Giảm đi 1 ngày
            calendar.add(Calendar.DAY_OF_YEAR, -1);
            // Đặt giờ nhắc nhở (ví dụ: 9 giờ sáng)
            calendar.set(Calendar.HOUR_OF_DAY, 9);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);

            long reminderTimeInMillis = calendar.getTimeInMillis();

            // Chỉ đặt lịch nếu thời gian nhắc nhở là ở tương lai
            if (reminderTimeInMillis > System.currentTimeMillis()) {
                if (alarmManager != null) {
                    // Yêu cầu quyền nếu cần (Android 12+)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        if (alarmManager.canScheduleExactAlarms()) {
                            alarmManager.setExact(AlarmManager.RTC_WAKEUP, reminderTimeInMillis, pendingIntent);
                            Log.d("Reminder", "Đã đặt báo thức lúc: " + calendar.getTime().toString());
                        } else {
                            Log.e("Reminder", "Không có quyền SCHEDULE_EXACT_ALARM");
                        }
                    } else {
                        // Android cũ hơn
                        alarmManager.setExact(AlarmManager.RTC_WAKEUP, reminderTimeInMillis, pendingIntent);
                        Log.d("Reminder", "Đã đặt báo thức lúc: " + calendar.getTime().toString());
                    }
                }
            } else {
                Log.d("Reminder", "Thời gian nhắc nhở đã ở quá khứ. Không đặt báo thức.");
            }

        } catch (ParseException e) {
            e.printStackTrace();
            Log.e("Reminder", "Lỗi parse ngày: " + donationDate);
        }
    }
}