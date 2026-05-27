package com.example.quanlytaichinh;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.util.List;

public class AddFragment extends Fragment {

    private EditText edtSoTien, edtNgay, edtGhiChu;
    private Spinner spinnerVi; // Biến chọn ví
    private TextView tvTabChiTieu, tvTabThuNhap;
    private Button btnXacNhan;
    private DatabaseHelper dbHelper;
    private int loaiGiaoDich = 2;
    private String danhMucDuocChon = "Ăn uống";
    private String currentUser;

    private LinearLayout layoutDanhMucChiTieu, layoutDanhMucThuNhap;

    private FrameLayout bgAnUong, bgDiChuyen, bgMuaSam, bgGiaiTri, bgTienNha;
    private LinearLayout btnAnUong, btnDiChuyen, btnMuaSam, btnGiaiTri, btnTienNha;
    private ImageView iconAnUong, iconDiChuyen, iconMuaSam, iconGiaiTri, iconTienNha;

    private FrameLayout bgTienLuong, bgChayGrab, bgTienThuong, bgDuocCho, bgLaiSuat;
    private LinearLayout btnTienLuong, btnChayGrab, btnTienThuong, btnDuocCho, btnLaiSuat;
    private ImageView iconTienLuong, iconChayGrab, iconTienThuong, iconDuocCho, iconLaiSuat;

    public static boolean moTabThuNhapTuDong = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add, container, false);
        dbHelper = new DatabaseHelper(getContext());

        SharedPreferences prefs = getActivity().getSharedPreferences("KiemTraDangNhap", Context.MODE_PRIVATE);
        currentUser = prefs.getString("username", "");

        edtSoTien = view.findViewById(R.id.edtSoTien);
        edtNgay = view.findViewById(R.id.edtNgay);
        edtGhiChu = view.findViewById(R.id.edtGhiChu);
        spinnerVi = view.findViewById(R.id.spinnerVi); // Ánh xạ Spinner
        btnXacNhan = view.findViewById(R.id.btnXacNhan);
        tvTabChiTieu = view.findViewById(R.id.tvTabChiTieu);
        tvTabThuNhap = view.findViewById(R.id.tvTabThuNhap);

        layoutDanhMucChiTieu = view.findViewById(R.id.layoutDanhMucChiTieu);
        layoutDanhMucThuNhap = view.findViewById(R.id.layoutDanhMucThuNhap);

        btnAnUong = view.findViewById(R.id.btnAnUong); bgAnUong = view.findViewById(R.id.bgAnUong); iconAnUong = view.findViewById(R.id.iconAnUong);
        btnDiChuyen = view.findViewById(R.id.btnDiChuyen); bgDiChuyen = view.findViewById(R.id.bgDiChuyen); iconDiChuyen = view.findViewById(R.id.iconDiChuyen);
        btnMuaSam = view.findViewById(R.id.btnMuaSam); bgMuaSam = view.findViewById(R.id.bgMuaSam); iconMuaSam = view.findViewById(R.id.iconMuaSam);
        btnGiaiTri = view.findViewById(R.id.btnGiaiTri); bgGiaiTri = view.findViewById(R.id.bgGiaiTri); iconGiaiTri = view.findViewById(R.id.iconGiaiTri);
        btnTienNha = view.findViewById(R.id.btnTienNha); bgTienNha = view.findViewById(R.id.bgTienNha); iconTienNha = view.findViewById(R.id.iconTienNha);

        btnTienLuong = view.findViewById(R.id.btnTienLuong); bgTienLuong = view.findViewById(R.id.bgTienLuong); iconTienLuong = view.findViewById(R.id.iconTienLuong);
        btnChayGrab = view.findViewById(R.id.btnChayGrab); bgChayGrab = view.findViewById(R.id.bgChayGrab); iconChayGrab = view.findViewById(R.id.iconChayGrab);
        btnTienThuong = view.findViewById(R.id.btnTienThuong); bgTienThuong = view.findViewById(R.id.bgTienThuong); iconTienThuong = view.findViewById(R.id.iconTienThuong);
        btnDuocCho = view.findViewById(R.id.btnDuocCho); bgDuocCho = view.findViewById(R.id.bgDuocCho); iconDuocCho = view.findViewById(R.id.iconDuocCho);
        btnLaiSuat = view.findViewById(R.id.btnLaiSuat); bgLaiSuat = view.findViewById(R.id.bgLaiSuat); iconLaiSuat = view.findViewById(R.id.iconLaiSuat);

        tvTabChiTieu.setOnClickListener(v -> {
            loaiGiaoDich = 2;
            danhMucDuocChon = "Ăn uống";

            tvTabChiTieu.setBackgroundResource(R.drawable.bg_item_white);
            tvTabChiTieu.setTextColor(Color.parseColor("#C62828"));
            tvTabThuNhap.setBackgroundResource(0);
            tvTabThuNhap.setTextColor(Color.parseColor("#666666"));
            btnXacNhan.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#C62828")));

            layoutDanhMucChiTieu.setVisibility(View.VISIBLE);
            layoutDanhMucThuNhap.setVisibility(View.GONE);

            resetMauNenChiTieu();
            bgAnUong.setBackgroundResource(R.drawable.bg_circle_red);
            iconAnUong.setColorFilter(Color.WHITE);
        });

        tvTabThuNhap.setOnClickListener(v -> {
            loaiGiaoDich = 1;
            danhMucDuocChon = "Tiền lương";

            tvTabThuNhap.setBackgroundResource(R.drawable.bg_item_white);
            tvTabThuNhap.setTextColor(Color.parseColor("#4CAF50"));
            tvTabChiTieu.setBackgroundResource(0);
            tvTabChiTieu.setTextColor(Color.parseColor("#666666"));
            btnXacNhan.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#4CAF50")));

            layoutDanhMucChiTieu.setVisibility(View.GONE);
            layoutDanhMucThuNhap.setVisibility(View.VISIBLE);

            resetMauNenThuNhap();
            bgTienLuong.setBackgroundResource(R.drawable.bg_circle_green);
            iconTienLuong.setColorFilter(Color.WHITE);
        });

        ImageView btnClose = view.findViewById(R.id.btnClose);
        btnClose.setOnClickListener(v -> {
            com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottom_navigation);
            if (bottomNav != null) bottomNav.setSelectedItemId(R.id.nav_home);
        });
        // --- TỰ ĐỘNG ĐIỀN NGÀY HÔM NAY KHI MỞ MÀN HÌNH ---
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault());
        edtNgay.setText(sdf.format(calendar.getTime()));

        // --- BẮT SỰ KIỆN CLICK VÀO Ô NGÀY ĐỂ BẬT LỊCH (DATE PICKER) ---
        edtNgay.setOnClickListener(v -> {
            int year = calendar.get(java.util.Calendar.YEAR);
            int month = calendar.get(java.util.Calendar.MONTH);
            int day = calendar.get(java.util.Calendar.DAY_OF_MONTH);

            android.app.DatePickerDialog datePickerDialog = new android.app.DatePickerDialog(getContext(),
                    (view1, selectedYear, selectedMonth, selectedDay) -> {
                        // Cập nhật ngày người dùng chọn vào biến calendar
                        calendar.set(selectedYear, selectedMonth, selectedDay);
                        // Định dạng lại ngày theo kiểu dd/MM/yyyy và hiển thị lên ô nhập
                        edtNgay.setText(sdf.format(calendar.getTime()));
                    }, year, month, day);

            datePickerDialog.show(); // Hiển thị cuốn lịch lên screen
        });

        btnAnUong.setOnClickListener(v -> { danhMucDuocChon = "Ăn uống"; resetMauNenChiTieu(); bgAnUong.setBackgroundResource(R.drawable.bg_circle_red); iconAnUong.setColorFilter(Color.WHITE); });
        btnDiChuyen.setOnClickListener(v -> { danhMucDuocChon = "Di chuyển"; resetMauNenChiTieu(); bgDiChuyen.setBackgroundResource(R.drawable.bg_circle_red); iconDiChuyen.setColorFilter(Color.WHITE); });
        btnMuaSam.setOnClickListener(v -> { danhMucDuocChon = "Mua sắm"; resetMauNenChiTieu(); bgMuaSam.setBackgroundResource(R.drawable.bg_circle_red); iconMuaSam.setColorFilter(Color.WHITE); });
        btnGiaiTri.setOnClickListener(v -> { danhMucDuocChon = "Giải trí"; resetMauNenChiTieu(); bgGiaiTri.setBackgroundResource(R.drawable.bg_circle_red); iconGiaiTri.setColorFilter(Color.WHITE); });
        btnTienNha.setOnClickListener(v -> { danhMucDuocChon = "Tiền nhà"; resetMauNenChiTieu(); bgTienNha.setBackgroundResource(R.drawable.bg_circle_red); iconTienNha.setColorFilter(Color.WHITE); });

        btnTienLuong.setOnClickListener(v -> { danhMucDuocChon = "Tiền lương"; resetMauNenThuNhap(); bgTienLuong.setBackgroundResource(R.drawable.bg_circle_green); iconTienLuong.setColorFilter(Color.WHITE); });
        btnChayGrab.setOnClickListener(v -> { danhMucDuocChon = "Chạy Grab"; resetMauNenThuNhap(); bgChayGrab.setBackgroundResource(R.drawable.bg_circle_green); iconChayGrab.setColorFilter(Color.WHITE); });
        btnTienThuong.setOnClickListener(v -> { danhMucDuocChon = "Tiền thưởng"; resetMauNenThuNhap(); bgTienThuong.setBackgroundResource(R.drawable.bg_circle_green); iconTienThuong.setColorFilter(Color.WHITE); });
        btnDuocCho.setOnClickListener(v -> { danhMucDuocChon = "Được cho"; resetMauNenThuNhap(); bgDuocCho.setBackgroundResource(R.drawable.bg_circle_green); iconDuocCho.setColorFilter(Color.WHITE); });
        btnLaiSuat.setOnClickListener(v -> { danhMucDuocChon = "Lãi suất"; resetMauNenThuNhap(); bgLaiSuat.setBackgroundResource(R.drawable.bg_circle_green); iconLaiSuat.setColorFilter(Color.WHITE); });

        btnXacNhan.setOnClickListener(v -> thucHienLuuGiaoDich());

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (moTabThuNhapTuDong) {
            tvTabThuNhap.performClick();
            moTabThuNhapTuDong = false;
        }

        // Tải danh sách ví hiện tại của user lên Spinner
        List<Vi> danhSachVi = dbHelper.layDanhSachVi(currentUser);
        String[] tenCacVi = new String[danhSachVi.size()];
        for (int i = 0; i < danhSachVi.size(); i++) {
            tenCacVi[i] = danhSachVi.get(i).getTenVi();
        }

        android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, tenCacVi);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerVi.setAdapter(adapter);
    }

    private void resetMauNenChiTieu() {
        bgAnUong.setBackgroundResource(R.drawable.bg_icon_circle);
        bgDiChuyen.setBackgroundResource(R.drawable.bg_icon_circle);
        bgMuaSam.setBackgroundResource(R.drawable.bg_icon_circle);
        bgGiaiTri.setBackgroundResource(R.drawable.bg_icon_circle);
        bgTienNha.setBackgroundResource(R.drawable.bg_icon_circle);
        int mauXam = Color.parseColor("#555555");
        iconAnUong.setColorFilter(mauXam); iconDiChuyen.setColorFilter(mauXam); iconMuaSam.setColorFilter(mauXam); iconGiaiTri.setColorFilter(mauXam); iconTienNha.setColorFilter(mauXam);
    }

    private void resetMauNenThuNhap() {
        bgTienLuong.setBackgroundResource(R.drawable.bg_icon_circle);
        bgChayGrab.setBackgroundResource(R.drawable.bg_icon_circle);
        bgTienThuong.setBackgroundResource(R.drawable.bg_icon_circle);
        bgDuocCho.setBackgroundResource(R.drawable.bg_icon_circle);
        bgLaiSuat.setBackgroundResource(R.drawable.bg_icon_circle);
        int mauXam = Color.parseColor("#555555");
        iconTienLuong.setColorFilter(mauXam); iconChayGrab.setColorFilter(mauXam); iconTienThuong.setColorFilter(mauXam); iconDuocCho.setColorFilter(mauXam); iconLaiSuat.setColorFilter(mauXam);
    }

    private void thucHienLuuGiaoDich() {
        String tienStr = edtSoTien.getText().toString().trim();
        String ngay = edtNgay.getText().toString().trim();
        String ghiChu = edtGhiChu.getText().toString().trim();

        if (tienStr.isEmpty()) {
            Toast.makeText(getContext(), "Vui lòng nhập số tiền!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (spinnerVi.getSelectedItem() == null) {
            Toast.makeText(getContext(), "Vui lòng tạo ít nhất 1 ví trước!", Toast.LENGTH_SHORT).show();
            return;
        }

        double soTien = Double.parseDouble(tienStr);
        String viDuocChon = spinnerVi.getSelectedItem().toString(); // Lấy tên ví đang chọn trên màn hình

        // Nếu là chi tiêu, kiểm tra xem ví có đủ tiền không
        if (loaiGiaoDich == 2) {
            double soDuHienTai = dbHelper.laySoDuTheoVi(viDuocChon, currentUser);
            if (soDuHienTai < soTien) {
                Toast.makeText(getContext(), "Ví " + viDuocChon + " không đủ tiền! (Chỉ còn " + soDuHienTai + " đ)", Toast.LENGTH_LONG).show();
                return;
            }
        }

        luuVaoCoSoDuLieu(soTien, danhMucDuocChon, ngay, ghiChu, viDuocChon);
    }

    private void luuVaoCoSoDuLieu(double soTien, String danhMuc, String ngay, String ghiChu, String tenVi) {
        GiaoDich gd = new GiaoDich.Builder()
                .setSoTien(soTien)
                .setLoai(loaiGiaoDich)
                .setDanhMuc(danhMuc)
                .setNgay(ngay)
                .setGhiChu(ghiChu)
                .setVi(tenVi)
                .build();

        long ketQua = dbHelper.themGiaoDich(gd, currentUser);
        if (ketQua != -1) {
            Toast.makeText(getContext(), "Đã lưu vào ví " + tenVi, Toast.LENGTH_SHORT).show();
            edtSoTien.setText("");
            edtGhiChu.setText("");

            // Bay về trang chủ để xem kết quả
            com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottom_navigation);
            if (bottomNav != null) bottomNav.setSelectedItemId(R.id.nav_home);

        } else {
            Toast.makeText(getContext(), "Lỗi lưu dữ liệu!", Toast.LENGTH_SHORT).show();
        }
    }
}