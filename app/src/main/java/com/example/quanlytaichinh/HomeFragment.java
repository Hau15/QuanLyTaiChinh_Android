package com.example.quanlytaichinh;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.text.DecimalFormat;
import java.util.List;

public class HomeFragment extends Fragment {

    private LinearLayout layoutGiaoDichGanDay;
    private TextView tvXemTatCa, tvXinChao;
    private TextView tvTongSoDu, tvTongThu, tvTongChi;

    // Khai báo các ID của Ngân sách
    private TextView tvNganSachConLai, tvNganSachDaChi, tvNganSachTong;
    private ProgressBar progressBarNganSach;

    private DatabaseHelper dbHelper;
    private DecimalFormat formatter = new DecimalFormat("#,###");
    private String currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        dbHelper = new DatabaseHelper(getContext());

        SharedPreferences prefs = getActivity().getSharedPreferences("KiemTraDangNhap", Context.MODE_PRIVATE);
        currentUser = prefs.getString("username", "bạn");

        layoutGiaoDichGanDay = view.findViewById(R.id.layoutGiaoDichGanDay);
        tvXemTatCa = view.findViewById(R.id.tvXemTatCa);
        tvXinChao = view.findViewById(R.id.tvXinChao);
        tvTongSoDu = view.findViewById(R.id.tvTongSoDu);
        tvTongThu = view.findViewById(R.id.tvTongThu);
        tvTongChi = view.findViewById(R.id.tvTongChi);

        // Ánh xạ Ngân sách
        tvNganSachConLai = view.findViewById(R.id.tvNganSachConLai);
        tvNganSachDaChi = view.findViewById(R.id.tvNganSachDaChi);
        tvNganSachTong = view.findViewById(R.id.tvNganSachTong);
        progressBarNganSach = view.findViewById(R.id.progressBarNganSach);

        // Gắn tên tài khoản đăng nhập vào lời chào
        tvXinChao.setText("Xin chào, " + currentUser + " 👋");

        tvXemTatCa.setOnClickListener(v -> {
            BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottom_navigation);
            if (bottomNav != null) {
                bottomNav.setSelectedItemId(R.id.nav_stats);
            }
        });
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        tinhToanVaHienThiTongTien();
        hienThiGiaoDichGanDay();
    }

    private void tinhToanVaHienThiTongTien() {
        double tongSoDu = 0;
        double tongThu = 0;
        double tongChi = 0;

        List<GiaoDich> tatCaGiaoDich = dbHelper.layDanhSachGiaoDich(currentUser);

        for (GiaoDich gd : tatCaGiaoDich) {
            if (gd.getLoai() == 1) {
                tongSoDu += gd.getSoTien();
                if (!gd.getDanhMuc().equals("Nhận tiền")) tongThu += gd.getSoTien();
            } else if (gd.getLoai() == 2) {
                tongSoDu -= gd.getSoTien();
                if (!gd.getDanhMuc().equals("Chuyển tiền")) tongChi += gd.getSoTien();
            }
        }

        tvTongSoDu.setText(formatter.format(tongSoDu) + " đ");
        tvTongThu.setText(formatter.format(tongThu) + " đ");
        tvTongChi.setText(formatter.format(tongChi) + " đ");

        // --- TÍNH TOÁN NGÂN SÁCH THÁNG ---
        // Đặt mức ngân sách giả lập là 3 triệu đồng cho tài khoản này
        double nganSachThang = 3000000;
        double conLai = nganSachThang - tongChi;
        if (conLai < 0) conLai = 0; // Nếu chi quá ngân sách thì để còn lại 0đ

        // Tính % để thanh chạy
        int phanTram = (int) ((tongChi / nganSachThang) * 100);
        if (phanTram > 100) phanTram = 100;

        progressBarNganSach.setProgress(phanTram);
        tvNganSachDaChi.setText(formatter.format(tongChi) + "đ");
        tvNganSachTong.setText(formatter.format(nganSachThang) + "đ");
        tvNganSachConLai.setText("Còn lại: " + formatter.format(conLai) + "đ");
    }

    private void hienThiGiaoDichGanDay() {
        layoutGiaoDichGanDay.removeAllViews();
        List<GiaoDich> danhSachGiaoDich = dbHelper.layDanhSachGiaoDich(currentUser);
        LayoutInflater inflater = LayoutInflater.from(getContext());

        int soLuongHienThi = Math.min(danhSachGiaoDich.size(), 3);
        for (int i = 0; i < soLuongHienThi; i++) {
            GiaoDich gd = danhSachGiaoDich.get(i);
            View itemView = inflater.inflate(R.layout.item_giao_dich, layoutGiaoDichGanDay, false);

            ImageView imgIcon = itemView.findViewById(R.id.imgIconDanhMuc);
            TextView tvTenDanhMuc = itemView.findViewById(R.id.tvTenDanhMuc);
            TextView tvGhiChu = itemView.findViewById(R.id.tvGhiChu);
            TextView tvNgayGiaoDich = itemView.findViewById(R.id.tvNgayGiaoDich);
            TextView tvSoTien = itemView.findViewById(R.id.tvSoTienGiaoDich);
            TextView tvTenVi = itemView.findViewById(R.id.tvTenViSuDung);

            tvTenDanhMuc.setText(gd.getDanhMuc());
            tvGhiChu.setText(gd.getGhiChu().isEmpty() ? "Không có ghi chú" : gd.getGhiChu());
            tvNgayGiaoDich.setText(gd.getNgay());
            tvTenVi.setText(gd.getVi());

            if (gd.getLoai() == 1) {
                tvSoTien.setText("+" + formatter.format(gd.getSoTien()) + " đ");
                tvSoTien.setTextColor(Color.parseColor("#4CAF50"));
            } else {
                tvSoTien.setText("-" + formatter.format(gd.getSoTien()) + " đ");
                tvSoTien.setTextColor(Color.parseColor("#C62828"));
            }

            chotIconChoDanhMuc(gd.getDanhMuc(), imgIcon);
            layoutGiaoDichGanDay.addView(itemView);
        }
    }

    private void chotIconChoDanhMuc(String tenDanhMuc, ImageView imgIcon) {
        switch (tenDanhMuc) {
            case "Ăn uống": imgIcon.setImageResource(R.drawable.ic_restaurant); break;
            case "Di chuyển":
            case "Chạy Grab": imgIcon.setImageResource(R.drawable.ic_bike); break;
            case "Mua sắm": imgIcon.setImageResource(R.drawable.ic_shopping); break;
            case "Giải trí": imgIcon.setImageResource(R.drawable.ic_entertainment); break;
            case "Tiền nhà": imgIcon.setImageResource(R.drawable.ic_home); break;
            case "Tiền lương": imgIcon.setImageResource(android.R.drawable.ic_menu_agenda); break;
            case "Tiền thưởng": imgIcon.setImageResource(android.R.drawable.star_on); break;
            case "Được cho": imgIcon.setImageResource(android.R.drawable.ic_menu_send); break;
            case "Lãi suất": imgIcon.setImageResource(R.drawable.ic_trend_up); break;
            case "Nhận tiền":
            case "Chuyển tiền": imgIcon.setImageResource(android.R.drawable.ic_popup_sync); break;
            default: imgIcon.setImageResource(android.R.drawable.ic_menu_info_details); break;
        }
    }
}