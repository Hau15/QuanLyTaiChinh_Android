package com.example.quanlytaichinh;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "QuanLyChiTieu.db";
    private static final int DATABASE_VERSION = 5; // Nâng lên phiên bản 5 để cập nhật cấu trúc mới

    public static final String COLUMN_USERNAME = "username";

    // Bảng Tài Khoản (MỚI)
    public static final String TABLE_TAI_KHOAN = "TaiKhoan";
    public static final String COLUMN_PASSWORD = "password";

    // Bảng Giao Dịch
    public static final String TABLE_GIAO_DICH = "GiaoDich";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_SO_TIEN = "so_tien";
    public static final String COLUMN_LOAI = "loai";
    public static final String COLUMN_DANH_MUC = "danh_muc";
    public static final String COLUMN_NGAY = "ngay";
    public static final String COLUMN_GHI_CHU = "ghi_chu";
    public static final String COLUMN_VI = "vi";

    // Bảng Ví
    public static final String TABLE_VI = "Vi";
    public static final String COLUMN_ID_VI = "id_vi";
    public static final String COLUMN_TEN_VI = "ten_vi";
    public static final String COLUMN_ICON_VI = "icon_vi";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Tạo bảng Tài Khoản
        String createTableTaiKhoan = "CREATE TABLE " + TABLE_TAI_KHOAN + " ("
                + COLUMN_USERNAME + " TEXT PRIMARY KEY, "
                + COLUMN_PASSWORD + " TEXT)";
        db.execSQL(createTableTaiKhoan);

        // 2. Tạo bảng Giao Dịch
        String createTableGiaoDich = "CREATE TABLE " + TABLE_GIAO_DICH + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_SO_TIEN + " REAL, "
                + COLUMN_LOAI + " INTEGER, "
                + COLUMN_DANH_MUC + " TEXT, "
                + COLUMN_NGAY + " TEXT, "
                + COLUMN_GHI_CHU + " TEXT, "
                + COLUMN_VI + " TEXT, "
                + COLUMN_USERNAME + " TEXT)";
        db.execSQL(createTableGiaoDich);

        // 3. Tạo bảng Ví
        String createTableVi = "CREATE TABLE " + TABLE_VI + " ("
                + COLUMN_ID_VI + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_TEN_VI + " TEXT, "
                + COLUMN_ICON_VI + " INTEGER, "
                + COLUMN_USERNAME + " TEXT)";
        db.execSQL(createTableVi);

        // Khởi tạo một tài khoản admin mặc định để test nếu cần
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " VALUES ('admin', '123456')");
        db.execSQL("INSERT INTO " + TABLE_VI + " (" + COLUMN_TEN_VI + ", " + COLUMN_ICON_VI + ", " + COLUMN_USERNAME + ") VALUES ('Tiền mặt', " + R.drawable.ic_money + ", 'admin')");
        db.execSQL("INSERT INTO " + TABLE_VI + " (" + COLUMN_TEN_VI + ", " + COLUMN_ICON_VI + ", " + COLUMN_USERNAME + ") VALUES ('Liobank', " + R.drawable.liobank + ", 'admin')");
        db.execSQL("INSERT INTO " + TABLE_VI + " (" + COLUMN_TEN_VI + ", " + COLUMN_ICON_VI + ", " + COLUMN_USERNAME + ") VALUES ('Techcombank', " + R.drawable.techcombank + ", 'admin')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TAI_KHOAN);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GIAO_DICH);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_VI);
        onCreate(db);
    }

    // ==========================================================
    // ============ CÁC HÀM XỬ LÝ TÀI KHOẢN (MỚI) ===============
    // ==========================================================

    public boolean kiemTraTaiKhoanTonTai(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_TAI_KHOAN + " WHERE " + COLUMN_USERNAME + " = ?", new String[]{username});
        boolean tonTai = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return tonTai;
    }

    public boolean themTaiKhoan(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_PASSWORD, password);
        long ketQua = db.insert(TABLE_TAI_KHOAN, null, values);
        db.close();
        return ketQua != -1;
    }

    public boolean kiemTraDangNhap(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_TAI_KHOAN + " WHERE " + COLUMN_USERNAME + " = ? AND " + COLUMN_PASSWORD + " = ?", new String[]{username, password});
        boolean hopLe = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return hopLe;
    }

    // ==========================================================
    // === CÁC HÀM XỬ LÝ GIAO DỊCH VÀ VÍ (GIỮ NGUYÊN NHƯ CŨ) ====
    // ==========================================================

    public long themGiaoDich(GiaoDich gd, String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_SO_TIEN, gd.getSoTien());
        values.put(COLUMN_LOAI, gd.getLoai());
        values.put(COLUMN_DANH_MUC, gd.getDanhMuc());
        values.put(COLUMN_NGAY, gd.getNgay());
        values.put(COLUMN_GHI_CHU, gd.getGhiChu());
        values.put(COLUMN_VI, gd.getVi());
        values.put(COLUMN_USERNAME, username);
        long id = db.insert(TABLE_GIAO_DICH, null, values);
        db.close();
        return id;
    }

    public List<GiaoDich> layDanhSachGiaoDich(String username) {
        List<GiaoDich> list = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_GIAO_DICH + " WHERE " + COLUMN_USERNAME + " = ? ORDER BY " + COLUMN_ID + " DESC";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, new String[]{username});
        if (cursor.moveToFirst()) {
            do {
                GiaoDich gd = new GiaoDich.Builder()
                        .setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)))
                        .setSoTien(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_SO_TIEN)))
                        .setLoai(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_LOAI)))
                        .setDanhMuc(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DANH_MUC)))
                        .setNgay(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NGAY)))
                        .setGhiChu(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GHI_CHU)))
                        .setVi(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VI)))
                        .build();
                list.add(gd);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public double laySoDuTheoVi(String tenVi, String username) {
        double tongDu = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COLUMN_LOAI + ", " + COLUMN_SO_TIEN + " FROM " + TABLE_GIAO_DICH
                + " WHERE " + COLUMN_VI + " = ? AND " + COLUMN_USERNAME + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{tenVi, username});
        if (cursor.moveToFirst()) {
            do {
                int loai = cursor.getInt(0);
                double soTien = cursor.getDouble(1);
                if (loai == 1) tongDu += soTien;
                else tongDu -= soTien;
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return tongDu;
    }

    public void xoaGiaoDich(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_GIAO_DICH, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public long themViMoi(Vi vi, String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TEN_VI, vi.getTenVi());
        values.put(COLUMN_ICON_VI, vi.getIcon());
        values.put(COLUMN_USERNAME, username);
        long id = db.insert(TABLE_VI, null, values);
        db.close();
        return id;
    }

    public List<Vi> layDanhSachVi(String username) {
        List<Vi> list = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_VI + " WHERE " + COLUMN_USERNAME + " = ?";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, new String[]{username});
        if (cursor.moveToFirst()) {
            do {
                Vi vi = new Vi(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID_VI)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_VI)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ICON_VI))
                );
                list.add(vi);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public void capNhatTenVi(String tenViCu, String tenViMoi, String username) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues valuesVi = new ContentValues();
        valuesVi.put(COLUMN_TEN_VI, tenViMoi);
        db.update(TABLE_VI, valuesVi, COLUMN_TEN_VI + " = ? AND " + COLUMN_USERNAME + " = ?", new String[]{tenViCu, username});

        ContentValues valuesGD = new ContentValues();
        valuesGD.put(COLUMN_VI, tenViMoi);
        db.update(TABLE_GIAO_DICH, valuesGD, COLUMN_VI + " = ? AND " + COLUMN_USERNAME + " = ?", new String[]{tenViCu, username});

        db.close();
    }

    public void xoaVi(String tenVi, String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_VI, COLUMN_TEN_VI + " = ? AND " + COLUMN_USERNAME + " = ?", new String[]{tenVi, username});
        db.close();
    }
}