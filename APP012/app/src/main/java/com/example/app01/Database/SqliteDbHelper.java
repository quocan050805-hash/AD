package com.example.app01.Database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class SqliteDbHelper extends SQLiteOpenHelper {


    private static final String DB_NAME = "study_ai";
    private static final int DB_VERSION = 2;
    protected static String TABLE_USER = "users";
    protected static final String USER_ID = "id";
    protected static final String USER_NAME = "username";
    protected static final String USER_PASSWORD = "password";
    protected static final String USER_EMAIL = "email";
    protected static final String USER_PHONE = "phone";
    protected static final String USER_ROLE = "role";
    protected static final String TABLE_CATEGORY = "categories";
    protected static final String CATEGORY_ID = "id";
    protected static final String CATEGORY_NAME = "name";
    protected static final String CATEGORY_DESC = "description";
    protected static final String CREATED_AT = "created_at";
    protected static final String UPDATED_AT = "update_at";

    public SqliteDbHelper(@Nullable Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String userTable = " CREATE TABLE " + TABLE_USER + " ( "
                         + USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                         + USER_NAME + " VARCHAR(30) NOT NULL, "
                         + USER_PASSWORD + " VARCHAR(200) NOT NULL, "
                         + USER_EMAIL + " VARCHAR(60) NOT NULL, "
                         + USER_PHONE + " VARCHAR(20), "
                         + USER_ROLE + " TINYINT DEFAULT(1), "
                         + CREATED_AT+ " DATETIME, "
                         + UPDATED_AT + " DATETIME ) ";
        db.execSQL(userTable);

        String categoryTable = "CREATE TABLE " + TABLE_CATEGORY + " ("
                + CATEGORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + CATEGORY_NAME + " VARCHAR(100) NOT NULL, "
                + CATEGORY_DESC + " VARCHAR(255), "
                + CREATED_AT + " DATETIME, "
                + UPDATED_AT + " DATETIME)";

        db.execSQL(categoryTable);

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion != newVersion){
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
            onCreate(db);
        }

    }
}
