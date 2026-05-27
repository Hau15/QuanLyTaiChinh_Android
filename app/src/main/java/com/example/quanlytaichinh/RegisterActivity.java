package com.example.quanlytaichinh;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private EditText edtRegUsername, edtRegPassword, edtRegConfirmPassword;
    private Button btnRegister;
    private TextView tvBackToLogin;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new DatabaseHelper(this);

        edtRegUsername = findViewById(R.id.edtRegUsername);
        edtRegPassword = findViewById(R.id.edtRegPassword);
        edtRegConfirmPassword = findViewById(R.id.edtRegConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);

        // Bấm nút quay lại đăng nhập
        tvBackToLogin.setOnClickListener(v -> finish());

        // Xử lý nút Đăng ký
        btnRegister.setOnClickListener(v -> {
            String user = edtRegUsername.getText().toString().trim();
            String pass = edtRegPassword.getText().toString().trim();
            String confirmPass = edtRegConfirmPassword.getText().toString().trim();

            if (user.isEmpty() || pass.isEmpty() || confirmPass.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!pass.equals(confirmPass)) {
                Toast.makeText(this, "Mật khẩu xác nhận không khớp!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (dbHelper.kiemTraTaiKhoanTonTai(user)) {
                Toast.makeText(this, "Tên đăng nhập đã tồn tại! Vui lòng chọn tên khác.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Tiến hành lưu tài khoản vào Database
            boolean taoThanhCong = dbHelper.themTaiKhoan(user, pass);
            if (taoThanhCong) {
                Toast.makeText(this, "Đăng ký thành công! Vui lòng đăng nhập.", Toast.LENGTH_SHORT).show();

                // Khởi tạo 3 ví mặc định cho người dùng mới này
                dbHelper.themViMoi(new Vi("Tiền mặt", R.drawable.ic_money), user);
                dbHelper.themViMoi(new Vi("Liobank", R.drawable.liobank), user);
                dbHelper.themViMoi(new Vi("Techcombank", R.drawable.techcombank), user);

                finish(); // Đóng màn hình đăng ký, quay về màn hình đăng nhập
            } else {
                Toast.makeText(this, "Lỗi khi tạo tài khoản!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}