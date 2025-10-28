package com.example.dash.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.dash.model.BloodRequest;
import com.example.dash.model.BloodDonation;
import com.example.dash.model.BloodDonationBooking;
import com.example.dash.model.BloodStock;
import com.example.dash.model.ApprovalRequest;  // THÊM
import com.example.dash.model.BloodTypeStat;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SQLiteHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "bloodbank.db";
    private static final int DATABASE_VERSION = 7; // 🔼 THAY ĐỔI: Tăng lên 7

    public SQLiteHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Bảng máu tồn kho
        db.execSQL("CREATE TABLE IF NOT EXISTS blood_stock (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "blood_type TEXT NOT NULL, " +
                "quantity INTEGER NOT NULL)");

        // Bảng yêu cầu máu - THÊM cột approval_status và approval_note
        db.execSQL("CREATE TABLE IF NOT EXISTS blood_requests (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "patient_name TEXT NOT NULL, " +
                "blood_type TEXT NOT NULL, " +
                "quantity INTEGER NOT NULL, " +
                "priority_status TEXT DEFAULT 'Bình thường', " +
                "process_status TEXT DEFAULT 'Đang chờ', " +
                "created_date TEXT, " +
                "status TEXT DEFAULT 'Đang xử lý', " +
                "approval_status TEXT DEFAULT 'Chờ duyệt', " +  // THÊM
                "approval_note TEXT)");  // THÊM

        // Bảng đặt lịch hiến máu
        db.execSQL("CREATE TABLE IF NOT EXISTS blood_donation_bookings (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "donor_name TEXT NOT NULL, " +
                "phone_number TEXT NOT NULL, " +
                "email TEXT, " +
                "blood_type TEXT NOT NULL, " +
                "donation_date TEXT NOT NULL, " +
                "donation_time TEXT NOT NULL, " +
                "location TEXT NOT NULL, " +
                "notes TEXT, " +
                "status TEXT DEFAULT 'Đã đặt', " +
                "created_date TEXT)");

        // 🩸 Bảng lưu danh sách người hiến máu
        db.execSQL("CREATE TABLE IF NOT EXISTS donors (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "blood_group TEXT, " +
                "donation_date TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("CREATE TABLE IF NOT EXISTS blood_stock (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "blood_type TEXT NOT NULL, " +
                "quantity INTEGER NOT NULL)");

        if (oldVersion < 4) {
            try {
                db.execSQL("ALTER TABLE blood_requests ADD COLUMN priority_status TEXT DEFAULT 'Bình thường'");
            } catch (Exception ignored) {}
            try {
                db.execSQL("ALTER TABLE blood_requests ADD COLUMN process_status TEXT DEFAULT 'Đang chờ'");
            } catch (Exception ignored) {}
            try {
                db.execSQL("ALTER TABLE blood_requests ADD COLUMN created_date TEXT");
            } catch (Exception ignored) {}
        }

        // THÊM: Cột phê duyệt cho version 7
        if (oldVersion < 7) {
            try {
                db.execSQL("ALTER TABLE blood_requests ADD COLUMN approval_status TEXT DEFAULT 'Chờ duyệt'");
            } catch (Exception ignored) {}
            try {
                db.execSQL("ALTER TABLE blood_requests ADD COLUMN approval_note TEXT");
            } catch (Exception ignored) {}
        }

        db.execSQL("CREATE TABLE IF NOT EXISTS blood_donation_bookings (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "donor_name TEXT NOT NULL, " +
                "phone_number TEXT NOT NULL, " +
                "email TEXT, " +
                "blood_type TEXT NOT NULL, " +
                "donation_date TEXT NOT NULL, " +
                "donation_time TEXT NOT NULL, " +
                "location TEXT NOT NULL, " +
                "notes TEXT, " +
                "status TEXT DEFAULT 'Đã đặt', " +
                "created_date TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS donors (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "blood_group TEXT, " +
                "donation_date TEXT)");
    }

    // ==========================
    // 🩸 Các hàm cũ giữ nguyên
    // ==========================

    public long addBloodRequest(String patientName, String bloodType, int quantity, String priorityStatus) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("patient_name", patientName);
        values.put("blood_type", bloodType);
        values.put("quantity", quantity);
        values.put("priority_status", priorityStatus);
        values.put("process_status", "Đang chờ");
        values.put("created_date", getCurrentDateTime());
        values.put("status", "Đang xử lý");
        values.put("approval_status", "Chờ duyệt");  // THÊM
        long id = db.insert("blood_requests", null, values);
        db.close();
        return id;
    }

    public List<BloodRequest> getAllBloodRequests() {
        List<BloodRequest> list = new ArrayList<>();
        String query = "SELECT * FROM blood_requests ORDER BY id DESC";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                BloodRequest request = new BloodRequest();
                request.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                request.setPatientName(cursor.getString(cursor.getColumnIndexOrThrow("patient_name")));
                request.setBloodType(cursor.getString(cursor.getColumnIndexOrThrow("blood_type")));
                request.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow("quantity")));
                int priorityIndex = cursor.getColumnIndex("priority_status");
                request.setPriorityStatus(priorityIndex != -1 ? cursor.getString(priorityIndex) : "Bình thường");
                int processIndex = cursor.getColumnIndex("process_status");
                request.setProcessStatus(processIndex != -1 ? cursor.getString(processIndex) : "Đang chờ");
                int dateIndex = cursor.getColumnIndex("created_date");
                request.setCreatedDate(dateIndex != -1 ? cursor.getString(dateIndex) : "");
                list.add(request);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public int updateProcessStatus(int id, String newStatus) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("process_status", newStatus);
        int result = db.update("blood_requests", values, "id = ?", new String[]{String.valueOf(id)});
        db.close();
        return result;
    }

    public void deleteBloodRequest(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("blood_requests", "id = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    private String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        return sdf.format(new Date());
    }

    public long addDonationBooking(String donorName, String phoneNumber, String email,
                                   String bloodType, String donationDate, String donationTime,
                                   String location, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("donor_name", donorName);
        values.put("phone_number", phoneNumber);
        values.put("email", email);
        values.put("blood_type", bloodType);
        values.put("donation_date", donationDate);
        values.put("donation_time", donationTime);
        values.put("location", location);
        values.put("notes", notes);
        values.put("status", "Đã đặt");
        values.put("created_date", getCurrentDateTime());
        long id = db.insert("blood_donation_bookings", null, values);
        db.close();
        return id;
    }

    public List<BloodDonationBooking> getAllDonationBookings() {
        List<BloodDonationBooking> list = new ArrayList<>();
        String query = "SELECT * FROM blood_donation_bookings ORDER BY id DESC";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                BloodDonationBooking booking = new BloodDonationBooking();
                booking.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                booking.setDonorName(cursor.getString(cursor.getColumnIndexOrThrow("donor_name")));
                booking.setPhoneNumber(cursor.getString(cursor.getColumnIndexOrThrow("phone_number")));
                int emailIndex = cursor.getColumnIndex("email");
                booking.setEmail(emailIndex != -1 ? cursor.getString(emailIndex) : "");
                booking.setBloodType(cursor.getString(cursor.getColumnIndexOrThrow("blood_type")));
                booking.setDonationDate(cursor.getString(cursor.getColumnIndexOrThrow("donation_date")));
                booking.setDonationTime(cursor.getString(cursor.getColumnIndexOrThrow("donation_time")));
                booking.setLocation(cursor.getString(cursor.getColumnIndexOrThrow("location")));
                int notesIndex = cursor.getColumnIndex("notes");
                booking.setNotes(notesIndex != -1 ? cursor.getString(notesIndex) : "");
                int statusIndex = cursor.getColumnIndex("status");
                booking.setStatus(statusIndex != -1 ? cursor.getString(statusIndex) : "Đã đặt");
                int dateIndex = cursor.getColumnIndex("created_date");
                booking.setCreatedDate(dateIndex != -1 ? cursor.getString(dateIndex) : "");
                list.add(booking);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public int updateBookingStatus(int id, String newStatus) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("status", newStatus);
        int result = db.update("blood_donation_bookings", values, "id = ?", new String[]{String.valueOf(id)});
        db.close();
        return result;
    }

    public void deleteDonationBooking(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("blood_donation_bookings", "id = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void addOrUpdateBloodStock(String bloodType, int quantityToAdd) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.query("blood_stock", new String[]{"id", "quantity"},
                "blood_type = ?", new String[]{bloodType}, null, null, null);
        if (cursor.moveToFirst()) {
            int currentQuantity = cursor.getInt(cursor.getColumnIndexOrThrow("quantity"));
            int newQuantity = Math.max(currentQuantity + quantityToAdd, 0);
            ContentValues values = new ContentValues();
            values.put("quantity", newQuantity);
            db.update("blood_stock", values, "blood_type = ?", new String[]{bloodType});
        } else {
            ContentValues values = new ContentValues();
            values.put("blood_type", bloodType);
            values.put("quantity", Math.max(quantityToAdd, 0));
            db.insert("blood_stock", null, values);
        }
        cursor.close();
        db.close();
    }

    public List<BloodStock> getAllBloodStock() {
        List<BloodStock> stockList = new ArrayList<>();
        initializeBloodStockTable();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM blood_stock ORDER BY blood_type ASC", null);
        if (cursor.moveToFirst()) {
            do {
                BloodStock stock = new BloodStock();
                stock.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                stock.setBloodType(cursor.getString(cursor.getColumnIndexOrThrow("blood_type")));
                stock.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow("quantity")));
                stockList.add(stock);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return stockList;
    }

    private void initializeBloodStockTable() {
        String[] bloodTypes = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        SQLiteDatabase db = this.getWritableDatabase();
        for (String type : bloodTypes) {
            Cursor cursor = db.query("blood_stock", new String[]{"id"},
                    "blood_type = ?", new String[]{type}, null, null, null);
            if (!cursor.moveToFirst()) {
                ContentValues values = new ContentValues();
                values.put("blood_type", type);
                values.put("quantity", 0);
                db.insert("blood_stock", null, values);
            }
            cursor.close();
        }
        db.close();
    }

    // 🩸 Thêm người hiến máu
    public void insertDonor(String name, String bloodGroup, String donationDate) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("blood_group", bloodGroup);
        values.put("donation_date", donationDate);
        db.insert("donors", null, values);
        db.close();
    }

    public Cursor getAllDonors() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT name, blood_group, donation_date FROM donors ORDER BY id DESC", null);
    }

    // ============================
    // 🩸 HÀM MỚI: LẤY DANH SÁCH HIẾN MÁU
    // ============================
    public List<BloodDonation> getAllBloodDonations() {
        List<BloodDonation> donationList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM donors ORDER BY id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                BloodDonation donation = new BloodDonation();
                donation.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                donation.setDonorName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
                donation.setBloodType(cursor.getString(cursor.getColumnIndexOrThrow("blood_group")));
                donation.setDonationDate(cursor.getString(cursor.getColumnIndexOrThrow("donation_date")));
                donation.setDonationVolume(350);
                donationList.add(donation);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return donationList;
    }

    // ============================================
    // 🩸 HÀM MỚI: CHO CHỨC NĂNG PHÊ DUYỆT
    // ============================================

    // Phê duyệt yêu cầu
    public int approveBloodRequest(int id, String note) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("approval_status", "Đã phê duyệt");
        values.put("approval_note", note);
        values.put("process_status", "Đang xử lý"); // Tự động chuyển sang đang xử lý

        int result = db.update("blood_requests", values, "id = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return result;
    }

    // Từ chối yêu cầu
    public int rejectBloodRequest(int id, String reason) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("approval_status", "Đã từ chối");
        values.put("approval_note", reason);
        values.put("process_status", "Đã hủy");

        int result = db.update("blood_requests", values, "id = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return result;
    }

    // Lấy danh sách yêu cầu chờ duyệt
    public List<ApprovalRequest> getPendingApprovalRequests() {
        List<ApprovalRequest> list = new ArrayList<>();
        String query = "SELECT * FROM blood_requests WHERE approval_status = 'Chờ duyệt' ORDER BY id DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                ApprovalRequest request = new ApprovalRequest();
                request.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                request.setPatientName(cursor.getString(cursor.getColumnIndexOrThrow("patient_name")));
                request.setBloodType(cursor.getString(cursor.getColumnIndexOrThrow("blood_type")));
                request.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow("quantity")));

                int priorityIndex = cursor.getColumnIndex("priority_status");
                if (priorityIndex != -1) {
                    request.setPriorityStatus(cursor.getString(priorityIndex));
                } else {
                    request.setPriorityStatus("Bình thường");
                }

                int processIndex = cursor.getColumnIndex("process_status");
                if (processIndex != -1) {
                    request.setProcessStatus(cursor.getString(processIndex));
                } else {
                    request.setProcessStatus("Đang chờ");
                }

                int dateIndex = cursor.getColumnIndex("created_date");
                if (dateIndex != -1) {
                    request.setCreatedDate(cursor.getString(dateIndex));
                } else {
                    request.setCreatedDate("");
                }

                int approvalIndex = cursor.getColumnIndex("approval_status");
                if (approvalIndex != -1) {
                    request.setApprovalStatus(cursor.getString(approvalIndex));
                } else {
                    request.setApprovalStatus("Chờ duyệt");
                }

                int noteIndex = cursor.getColumnIndex("approval_note");
                if (noteIndex != -1) {
                    request.setApprovalNote(cursor.getString(noteIndex));
                } else {
                    request.setApprovalNote("");
                }

                list.add(request);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }
    // ============================================
// ============================================
// 🩸 HÀM MỚI: THỐNG KÊ HIẾN MÁU (ĐÃ SỬA LỖI)
// ============================================

    // Tổng số lượt hiến máu
    public int getTotalDonationCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM donors", null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        // KHÔNG đóng db ở đây
        return count;
    }

    // Tổng lượng máu đã hiến (ml)
    public int getTotalBloodVolume() {
        int totalDonations = getTotalDonationCount();
        return totalDonations * 350; // Mỗi lần hiến 350ml
    }

    // Thống kê theo nhóm máu
    public List<BloodTypeStat> getBloodTypeStatistics() {
        List<BloodTypeStat> statList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Lấy tổng số lượt hiến (không đóng db)
        Cursor countCursor = db.rawQuery("SELECT COUNT(*) FROM donors", null);
        int totalDonations = 0;
        if (countCursor.moveToFirst()) {
            totalDonations = countCursor.getInt(0);
        }
        countCursor.close();

        // Lấy thống kê theo nhóm máu
        String query = "SELECT blood_group, COUNT(*) as count FROM donors GROUP BY blood_group ORDER BY count DESC";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                String bloodType = cursor.getString(cursor.getColumnIndexOrThrow("blood_group"));
                int count = cursor.getInt(cursor.getColumnIndexOrThrow("count"));
                int volume = count * 350;
                float percentage = totalDonations > 0 ? (count * 100.0f / totalDonations) : 0;

                BloodTypeStat stat = new BloodTypeStat(bloodType, count, volume, percentage);
                statList.add(stat);
            } while (cursor.moveToNext());
        }

        cursor.close();
        // KHÔNG đóng db ở đây
        return statList;
    }

    // Lấy người hiến máu nhiều nhất
    public String getTopDonor() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT name, blood_group, COUNT(*) as count FROM donors GROUP BY name ORDER BY count DESC LIMIT 1";
        Cursor cursor = db.rawQuery(query, null);

        String result = "Chưa có dữ liệu";
        if (cursor.moveToFirst()) {
            String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
            String bloodGroup = cursor.getString(cursor.getColumnIndexOrThrow("blood_group"));
            int count = cursor.getInt(cursor.getColumnIndexOrThrow("count"));
            result = name + " (" + bloodGroup + ") - " + count + " lần hiến";
        }

        cursor.close();
        // KHÔNG đóng db ở đây
        return result;
    }

}