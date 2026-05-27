package com.example.quanlytaichinh;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class SettingsFragment extends Fragment {

    private TextView tvSettingUser;
    private Button btnLogout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        tvSettingUser = view.findViewById(R.id.tvSettingUser);
        btnLogout = view.findViewById(R.id.btnLogout);

        // Đọc tên Username từ bộ nhớ ra để hiển thị lên màn hình cho cá nhân hóa
        SharedPreferences prefs = getActivity().getSharedPreferences("KiemTraDangNhap", Context.MODE_PRIVATE);
        String username = prefs.getString("username", "Người dùng");
        tvSettingUser.setText("Tài khoản: " + username);

        // Bắt sự kiện bấm nút Đăng xuất
        btnLogout.setOnClickListener(v -> {
            // 1. Sửa cờ isLoggedIn về false để app biết đã thoát ra rồi
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("isLoggedIn", false);
            editor.putString("username", "");
            editor.apply();

            Toast.makeText(getContext(), "Đã đăng xuất!", Toast.LENGTH_SHORT).show();

            // 2. Đá người dùng về lại LoginActivity
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            startActivity(intent);

            // 3. Đóng hẳn MainActivity đang chứa các tab này lại
            getActivity().finish();
        });

        return view;
    }
}