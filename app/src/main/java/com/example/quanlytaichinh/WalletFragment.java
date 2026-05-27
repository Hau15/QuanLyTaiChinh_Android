package com.example.quanlytaichinh;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.text.DecimalFormat;
import java.util.List;

public class WalletFragment extends Fragment {

    private TextView tvTongSoDuVi;
    private LinearLayout layoutDanhSachVi;
    private DatabaseHelper dbHelper;
    private android.widget.Button btnNapTien, btnChuyenVi;
    private LinearLayout btnThemViMoi, btnChuyenTien;
    private String currentUser; // BIẾN LƯU TÊN TÀI KHOẢN

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_wallet, container, false);

        dbHelper = new DatabaseHelper(getContext());

        // Lấy tên người dùng đang đăng nhập
        SharedPreferences prefs = getActivity().getSharedPreferences("KiemTraDangNhap", Context.MODE_PRIVATE);
        currentUser = prefs.getString("username", "");

        // ==========================================================
        // KHU VỰC SỬA BUG: Ánh xạ và hiển thị tên người dùng động
        TextView tvXinChaoVi = view.findViewById(R.id.tvXinChaoVi);
        tvXinChaoVi.setText("Xin chào, " + currentUser + " 👋");
        // ==========================================================

        tvTongSoDuVi = view.findViewById(R.id.tvTongSoDuVi);
        layoutDanhSachVi = view.findViewById(R.id.layoutDanhSachVi);
        btnNapTien = view.findViewById(R.id.btnNapTien);
        btnChuyenVi = view.findViewById(R.id.btnChuyenVi);
        btnThemViMoi = view.findViewById(R.id.btnThemViMoi);
        btnChuyenTien = view.findViewById(R.id.btnChuyenTien);

        btnThemViMoi.setOnClickListener(v -> hienThiDialogThemVi());

        btnNapTien.setOnClickListener(v -> {
            AddFragment.moTabThuNhapTuDong = true;
            View fabAdd = getActivity().findViewById(R.id.fab_add);
            if (fabAdd != null) fabAdd.performClick();
        });

        btnChuyenVi.setOnClickListener(v -> hienThiDialogChuyenVi());

        btnChuyenTien.setOnClickListener(v -> {
            View fabAdd = getActivity().findViewById(R.id.fab_add);
            if (fabAdd != null) fabAdd.performClick();
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        hienThiDanhSachViXinh();
    }

    private void hienThiDanhSachViXinh() {
        layoutDanhSachVi.removeAllViews();

        // CHỈ ĐIỂM SỬA CHỮA: Chỉ lấy danh sách ví của tài khoản này
        List<Vi> danhSachVi = dbHelper.layDanhSachVi(currentUser);

        double tongTaiSan = 0;
        DecimalFormat formatter = new DecimalFormat("#,###");
        LayoutInflater inflater = LayoutInflater.from(getContext());

        for (Vi vi : danhSachVi) {
            // Lấy đúng số dư của tài khoản này
            double soDuCuaVi = dbHelper.laySoDuTheoVi(vi.getTenVi(), currentUser);
            tongTaiSan += soDuCuaVi;

            View itemView = inflater.inflate(R.layout.item_vi, layoutDanhSachVi, false);

            ImageView imgIconVi = itemView.findViewById(R.id.imgIconVi);
            TextView tvTenVi = itemView.findViewById(R.id.tvTenVi);
            TextView tvSoDuVi = itemView.findViewById(R.id.tvSoDuVi);

            tvTenVi.setText(vi.getTenVi());
            tvSoDuVi.setText(formatter.format(soDuCuaVi) + " đ");
            imgIconVi.setImageResource(vi.getIcon());

            itemView.setOnClickListener(v -> {
                String tenViHienTai = vi.getTenVi();
                CharSequence[] options = {"Đổi tên ví", "Xóa ví"};

                android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(getContext());
                builder.setTitle("Tùy chỉnh ví: " + tenViHienTai);
                builder.setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        android.app.AlertDialog.Builder editBuilder = new android.app.AlertDialog.Builder(getContext());
                        editBuilder.setTitle("Đổi tên ví");
                        final android.widget.EditText input = new android.widget.EditText(getContext());
                        input.setText(tenViHienTai);
                        editBuilder.setView(input);

                        editBuilder.setPositiveButton("Lưu", (d, w) -> {
                            String tenMoi = input.getText().toString().trim();
                            if (!tenMoi.isEmpty() && !tenMoi.equals(tenViHienTai)) {
                                dbHelper.capNhatTenVi(tenViHienTai, tenMoi, currentUser); // Sửa tên ví của đúng người
                                hienThiDanhSachViXinh();
                                android.widget.Toast.makeText(getContext(), "Đã đổi tên thành " + tenMoi, android.widget.Toast.LENGTH_SHORT).show();
                            }
                        });
                        editBuilder.setNegativeButton("Hủy", null);
                        editBuilder.show();

                    } else if (which == 1) {
                        android.app.AlertDialog.Builder deleteBuilder = new android.app.AlertDialog.Builder(getContext());
                        deleteBuilder.setTitle("Xác nhận xóa");
                        deleteBuilder.setMessage("Bạn có chắc chắn muốn xóa ví " + tenViHienTai + " không?");

                        deleteBuilder.setPositiveButton("Xóa", (d, w) -> {
                            dbHelper.xoaVi(tenViHienTai, currentUser); // Xóa ví của đúng người
                            hienThiDanhSachViXinh();
                            android.widget.Toast.makeText(getContext(), "Đã xóa ví " + tenViHienTai, android.widget.Toast.LENGTH_SHORT).show();
                        });
                        deleteBuilder.setNegativeButton("Hủy", null);
                        deleteBuilder.show();
                    }
                });
                builder.show();
            });
            layoutDanhSachVi.addView(itemView);
        }
        tvTongSoDuVi.setText(formatter.format(tongTaiSan) + " đ");
    }

    private void hienThiDialogThemVi() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(getContext());
        builder.setTitle("Thêm ví mới");

        final android.widget.EditText input = new android.widget.EditText(getContext());
        input.setHint("Nhập tên ví (VD: Momo, ZaloPay...)");
        builder.setView(input);

        builder.setPositiveButton("Thêm", (dialog, which) -> {
            String tenVi = input.getText().toString().trim();
            if (!tenVi.isEmpty()) {
                Vi viMoi = new Vi(tenVi, R.drawable.ic_money);
                dbHelper.themViMoi(viMoi, currentUser); // Thêm ví mới dán mác người tạo
                hienThiDanhSachViXinh();
                android.widget.Toast.makeText(getContext(), "Đã thêm ví " + tenVi, android.widget.Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void hienThiDialogChuyenVi() {
        List<Vi> danhSachVi = dbHelper.layDanhSachVi(currentUser);
        if (danhSachVi.size() < 2) {
            android.widget.Toast.makeText(getContext(), "Bạn cần có ít nhất 2 ví để thực hiện chuyển tiền!", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }

        String[] tenCacVi = new String[danhSachVi.size()];
        for (int i = 0; i < danhSachVi.size(); i++) {
            tenCacVi[i] = danhSachVi.get(i).getTenVi();
        }

        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(getContext());
        builder.setTitle("Chuyển tiền nội bộ");

        LinearLayout layoutDialog = new LinearLayout(getContext());
        layoutDialog.setOrientation(LinearLayout.VERTICAL);
        layoutDialog.setPadding(40, 20, 40, 20);

        TextView tvTừ = new TextView(getContext());
        tvTừ.setText("Từ ví:");
        android.widget.Spinner spinnerViGui = new android.widget.Spinner(getContext());
        android.widget.ArrayAdapter<String> adapterGui = new android.widget.ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, tenCacVi);
        adapterGui.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerViGui.setAdapter(adapterGui);

        TextView tvDen = new TextView(getContext());
        tvDen.setText("\nĐến ví:");
        android.widget.Spinner spinnerViNhan = new android.widget.Spinner(getContext());
        spinnerViNhan.setAdapter(adapterGui);

        TextView tvSoTien = new TextView(getContext());
        tvSoTien.setText("\nSố tiền:");
        android.widget.EditText edtTienChuyen = new android.widget.EditText(getContext());
        edtTienChuyen.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        edtTienChuyen.setHint("Nhập số tiền");

        layoutDialog.addView(tvTừ);
        layoutDialog.addView(spinnerViGui);
        layoutDialog.addView(tvDen);
        layoutDialog.addView(spinnerViNhan);
        layoutDialog.addView(tvSoTien);
        layoutDialog.addView(edtTienChuyen);

        builder.setView(layoutDialog);

        builder.setPositiveButton("Chuyển tiền", (dialog, which) -> {
            String viGui = spinnerViGui.getSelectedItem().toString();
            String viNhan = spinnerViNhan.getSelectedItem().toString();
            String sotienStr = edtTienChuyen.getText().toString().trim();

            if (sotienStr.isEmpty()) return;

            double soTienChuyen = Double.parseDouble(sotienStr);

            if (viGui.equals(viNhan)) return;

            double soDuViGui = dbHelper.laySoDuTheoVi(viGui, currentUser);
            if (soDuViGui < soTienChuyen) {
                android.widget.Toast.makeText(getContext(), "Ví " + viGui + " không đủ số dư!", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }

            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault());
            String ngayHienTai = sdf.format(new java.util.Date());

            GiaoDich gdTru = new GiaoDich.Builder()
                    .setSoTien(soTienChuyen).setLoai(2).setDanhMuc("Chuyển tiền")
                    .setNgay(ngayHienTai).setGhiChu("Sang ví " + viNhan).setVi(viGui).build();
            dbHelper.themGiaoDich(gdTru, currentUser); // Giao dịch trừ của người này

            GiaoDich gdCong = new GiaoDich.Builder()
                    .setSoTien(soTienChuyen).setLoai(1).setDanhMuc("Nhận tiền")
                    .setNgay(ngayHienTai).setGhiChu("Từ ví " + viGui).setVi(viNhan).build();
            dbHelper.themGiaoDich(gdCong, currentUser); // Giao dịch cộng của người này

            hienThiDanhSachViXinh();
            android.widget.Toast.makeText(getContext(), "Đã chuyển " + sotienStr + " đ", android.widget.Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
}