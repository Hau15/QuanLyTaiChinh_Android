package com.example.quanlytaichinh;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StatsFragment extends Fragment {

    private PieChart pieChartThongKe;
    private ListView lvLichSuGiaoDich;
    private DatabaseHelper dbHelper;
    private List<GiaoDich> danhSachGiaoDich;
    private GiaoDichAdapter adapter;

    private String currentUser; // Biến lưu tên người dùng

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stats, container, false);
        dbHelper = new DatabaseHelper(getContext());

        // Đọc tên người dùng đang đăng nhập
        SharedPreferences prefs = getActivity().getSharedPreferences("KiemTraDangNhap", Context.MODE_PRIVATE);
        currentUser = prefs.getString("username", "");

        pieChartThongKe = view.findViewById(R.id.pieChartThongKe);
        lvLichSuGiaoDich = view.findViewById(R.id.lvLichSuGiaoDich);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        hienThiDuLieu();
    }

    private void hienThiDuLieu() {
        // CHỈ ĐIỂM SỬA CHỮA: Truyền currentUser vào để chỉ lấy lịch sử của người này
        danhSachGiaoDich = dbHelper.layDanhSachGiaoDich(currentUser);
        adapter = new GiaoDichAdapter(getContext(), danhSachGiaoDich);
        lvLichSuGiaoDich.setAdapter(adapter);

        veBieuDoTron();
    }

    private void veBieuDoTron() {
        Map<String, Float> thongKeTien = new HashMap<>();
        float tongChiTieu = 0;

        for (GiaoDich gd : danhSachGiaoDich) {
            if (gd.getLoai() == 2) {
                String danhMuc = gd.getDanhMuc();
                float soTien = (float) gd.getSoTien();
                float tienHienTai = thongKeTien.containsKey(danhMuc) ? thongKeTien.get(danhMuc) : 0f;
                thongKeTien.put(danhMuc, tienHienTai + soTien);
                tongChiTieu += soTien;
            }
        }

        ArrayList<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Float> entry : thongKeTien.entrySet()) {
            entries.add(new PieEntry(entry.getValue(), entry.getKey()));
        }

        if (entries.isEmpty()) {
            pieChartThongKe.clear();
            return;
        }

        PieDataSet dataSet = new PieDataSet(entries, "Chi tiêu");
        ArrayList<Integer> colors = new ArrayList<>();
        colors.add(Color.parseColor("#FF5252"));
        colors.add(Color.parseColor("#448AFF"));
        colors.add(Color.parseColor("#FFEB3B"));
        colors.add(Color.parseColor("#4CAF50"));
        colors.add(Color.parseColor("#E040FB"));
        dataSet.setColors(colors);

        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(Color.WHITE);

        PieData data = new PieData(dataSet);
        pieChartThongKe.setData(data);
        pieChartThongKe.getDescription().setEnabled(false);
        pieChartThongKe.setCenterText("Tổng chi\n" + String.format("%,.0f", tongChiTieu) + " đ");
        pieChartThongKe.setCenterTextSize(14f);
        pieChartThongKe.animateY(1000);
        pieChartThongKe.invalidate();
    }
}