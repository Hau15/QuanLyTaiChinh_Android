package com.example.quanlytaichinh;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.text.DecimalFormat;
import java.util.List;

public class GiaoDichAdapter extends ArrayAdapter<GiaoDich> {

    private Context context;
    private List<GiaoDich> danhSach;

    // Sửa lại Constructor để nhận đúng danh sách
    public GiaoDichAdapter(@NonNull Context context, @NonNull List<GiaoDich> objects) {
        super(context, R.layout.item_giao_dich, objects);
        this.context = context;
        this.danhSach = objects;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_giao_dich, parent, false);
        }

        // Lấy giao dịch tại vị trí hiện tại
        GiaoDich gd = danhSach.get(position);

        // Ánh xạ CÁC ID MỚI từ item_giao_dich.xml
        ImageView imgIcon = convertView.findViewById(R.id.imgIconDanhMuc);
        TextView tvTenDanhMuc = convertView.findViewById(R.id.tvTenDanhMuc);
        TextView tvGhiChu = convertView.findViewById(R.id.tvGhiChu);
        TextView tvNgayGiaoDich = convertView.findViewById(R.id.tvNgayGiaoDich);
        TextView tvSoTien = convertView.findViewById(R.id.tvSoTienGiaoDich);
        TextView tvTenVi = convertView.findViewById(R.id.tvTenViSuDung);

        // Đổ dữ liệu chữ vào
        tvTenDanhMuc.setText(gd.getDanhMuc());
        tvGhiChu.setText(gd.getGhiChu().isEmpty() ? "Không có ghi chú" : gd.getGhiChu());
        tvNgayGiaoDich.setText(gd.getNgay());
        tvTenVi.setText(gd.getVi());

        DecimalFormat formatter = new DecimalFormat("#,###");

        // Xử lý Logic Hiển thị Thu/Chi (Màu sắc và Dấu +/-)
        if (gd.getLoai() == 1) { // 1 là Thu nhập
            tvSoTien.setText("+" + formatter.format(gd.getSoTien()) + " đ");
            tvSoTien.setTextColor(Color.parseColor("#4CAF50")); // Màu xanh
        } else { // 2 là Chi tiêu
            tvSoTien.setText("-" + formatter.format(gd.getSoTien()) + " đ");
            tvSoTien.setTextColor(Color.parseColor("#C62828")); // Màu đỏ
        }

        // Xử lý Logic Icon tự động theo danh mục
        switch (gd.getDanhMuc()) {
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

        return convertView;
    }
}