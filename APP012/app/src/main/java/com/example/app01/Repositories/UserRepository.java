package com.example.app01.Repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.annotation.Nullable;

import com.example.app01.Database.SqliteDbHelper;
import com.example.app01.Models.UserModel;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class UserRepository extends SqliteDbHelper {

    public UserRepository(@Nullable Context context) {
        super(context);
    }

    private String getCurrentDate() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyy-MM-dd HH:mm:ss");
        ZonedDateTime zone = ZonedDateTime.now();
        return dtf.format(zone);
    }

    // ===================== ĐĂNG KÝ =====================

    public long saveUserAccount(String username, String password, String email, String phone) {
        ContentValues values = new ContentValues();
        values.put(USER_NAME, username);
        values.put(USER_PASSWORD, password);
        values.put(USER_EMAIL, email);
        values.put(USER_PHONE, phone);
        values.put(USER_ROLE, 1);
        values.put(CREATED_AT, getCurrentDate());
        SQLiteDatabase db = this.getWritableDatabase();
        long insert = db.insert(TABLE_USER, null, values);
        db.close();
        return insert;
    }

    public boolean checkExistsUsername(String username) {
        String[] cols = {USER_ID, USER_NAME};
        String condition = USER_NAME + " =? ";
        String[] params = {username};
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USER, cols, condition, params, null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    // ===================== ĐĂNG NHẬP =====================

    public UserModel loginUser(String username, String password) {
        UserModel user = new UserModel();
        String[] cols = {USER_ID, USER_NAME, USER_EMAIL, USER_ROLE};
        String condition = USER_NAME + " =? AND " + USER_PASSWORD + " =? ";
        String[] params = {username, password};
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor data = db.query(TABLE_USER, cols, condition, params, null, null, null);
        if (data.getCount() > 0) {
            data.moveToFirst();
            user.setId(data.getInt(data.getColumnIndexOrThrow(USER_ID)));
            user.setUsername(data.getString(data.getColumnIndexOrThrow(USER_NAME)));
            user.setEmail(data.getString(data.getColumnIndexOrThrow(USER_EMAIL)));
            user.setRole(data.getInt(data.getColumnIndexOrThrow(USER_ROLE)));
        }
        data.close();
        db.close();
        return user;
    }

    // ===================== CÀI ĐẶT - CẬP NHẬT THÔNG TIN =====================

    /**
     * Cập nhật email và số điện thoại của user theo userId.
     * @return true nếu cập nhật thành công
     */
    public boolean updateProfile(int userId, String email, String phone) {
        ContentValues values = new ContentValues();
        values.put(USER_EMAIL, email);
        values.put(USER_PHONE, phone);
        values.put(UPDATED_AT, getCurrentDate());
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.update(TABLE_USER, values, USER_ID + " = ?", new String[]{String.valueOf(userId)});
        db.close();
        return rows > 0;
    }

    /**
     * Kiểm tra mật khẩu hiện tại của user có đúng không.
     * @return true nếu mật khẩu khớp
     */
    public boolean checkPassword(int userId, String password) {
        String[] cols = {USER_ID};
        String condition = USER_ID + " =? AND " + USER_PASSWORD + " =? ";
        String[] params = {String.valueOf(userId), password};
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USER, cols, condition, params, null, null, null);
        boolean match = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return match;
    }

    /**
     * Cập nhật mật khẩu mới cho user theo userId.
     * @return true nếu cập nhật thành công
     */
    public boolean updatePassword(int userId, String newPassword) {
        ContentValues values = new ContentValues();
        values.put(USER_PASSWORD, newPassword);
        values.put(UPDATED_AT, getCurrentDate());
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.update(TABLE_USER, values, USER_ID + " = ?", new String[]{String.valueOf(userId)});
        db.close();
        return rows > 0;
    }
}