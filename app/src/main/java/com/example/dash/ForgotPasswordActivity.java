package com.example.dash;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.dash.database.SQLiteHelper;

public class ForgotPasswordActivity extends AppCompatActivity {

    EditText etForgotEmail;
    Button btnRetrieve;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        etForgotEmail = findViewById(R.id.etForgotEmail);
        btnRetrieve = findViewById(R.id.btnRetrieve);

        btnRetrieve.setOnClickListener(v -> {
            String email = etForgotEmail.getText().toString().trim();
            if (email.isEmpty()) {
                Toast.makeText(this, "Nhập email để khôi phục", Toast.LENGTH_SHORT).show();
                return;
            }

            SQLiteHelper helper = new SQLiteHelper(this);
            SQLiteDatabase db = helper.getReadableDatabase();
            Cursor cursor = db.rawQuery("SELECT password FROM users WHERE email=?", new String[]{email});

            if (cursor.moveToFirst()) {
                String password = cursor.getString(0);
                Toast.makeText(this, "Mật khẩu của bạn: " + password, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Email không tồn tại", Toast.LENGTH_SHORT).show();
            }

            cursor.close();
            db.close();
        });
    }
}
