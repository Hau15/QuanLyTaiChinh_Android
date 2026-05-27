package com.example.quanlytaichinh;

public class GiaoDich {
    private int id;
    private double soTien;
    private int loai; // 1: Thu, 2: Chi
    private String danhMuc;
    private String ngay;
    private String ghiChu;
    // BỔ SUNG THÊM DÒNG NÀY: Dùng để lưu xem giao dịch này thuộc ví nào
    private String vi;

    // Constructor
    private GiaoDich(Builder builder) {
        this.id = builder.id;
        this.soTien = builder.soTien;
        this.loai = builder.loai;
        this.danhMuc = builder.danhMuc;
        this.ngay = builder.ngay;
        this.ghiChu = builder.ghiChu;
        this.vi = builder.vi; // Bổ sung
    }

    // Các hàm Getter để lấy dữ liệu ra
    public int getId() { return id; }
    public double getSoTien() { return soTien; }
    public int getLoai() { return loai; }
    public String getDanhMuc() { return danhMuc; }
    public String getNgay() { return ngay; }
    public String getGhiChu() { return ghiChu; }
    public String getVi() { return vi; } // Bổ sung hàm lấy tên ví

    // Static Builder class (Khuôn đúc dữ liệu)
    public static class Builder {
        private int id;
        private double soTien;
        private int loai;
        private String danhMuc;
        private String ngay;
        private String ghiChu;
        private String vi; // Bổ sung

        public Builder setId(int id) { this.id = id; return this; }
        public Builder setSoTien(double soTien) { this.soTien = soTien; return this; }
        public Builder setLoai(int loai) { this.loai = loai; return this; }
        public Builder setDanhMuc(String danhMuc) { this.danhMuc = danhMuc; return this; }
        public Builder setNgay(String ngay) { this.ngay = ngay; return this; }
        public Builder setGhiChu(String ghiChu) { this.ghiChu = ghiChu; return this; }
        public Builder setVi(String vi) { this.vi = vi; return this; } // Bổ sung

        public GiaoDich build() {
            return new GiaoDich(this);
        }
    }
}
