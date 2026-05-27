package com.example.quanlytaichinh;

public class Vi {
    private int id;
    private String tenVi;
    private int icon; // Lưu ID của hình ảnh icon (ví dụ: R.drawable.ic_wallet_cash)

    // Constructor đầy đủ
    public Vi(int id, String tenVi, int icon) {
        this.id = id;
        this.tenVi = tenVi;
        this.icon = icon;
    }

    // Constructor dùng khi thêm mới (chưa có ID)
    public Vi(String tenVi, int icon) {
        this.tenVi = tenVi;
        this.icon = icon;
    }

    // Các hàm Getter & Setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTenVi() { return tenVi; }
    public void setTenVi(String tenVi) { this.tenVi = tenVi; }

    public int getIcon() { return icon; }
    public void setIcon(int icon) { this.icon = icon; }
}