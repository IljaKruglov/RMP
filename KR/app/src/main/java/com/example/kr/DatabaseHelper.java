package com.example.kr;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.kr.models.User;



public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "kr.db";
    private static final int DB_VERSION = 2;

    public static final String TABLE_USERS = "users";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE =
                "CREATE TABLE users (" +
                        "email TEXT PRIMARY KEY, " +
                        "password TEXT, " +
                        "first_name TEXT, " +
                        "last_name TEXT, " +
                        "photo_uri TEXT" +
                        ")";
        db.execSQL(CREATE_USERS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // ===== РЕГИСТРАЦИЯ =====
    public boolean registerUser(String email, String password, String firstName, String lastName) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("email", email);
        values.put("password", password);
        values.put("first_name", firstName);
        values.put("last_name", lastName);

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    // ===== АВТОРИЗАЦИЯ =====
    public boolean loginUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_USERS + " WHERE email=? AND password=?",
                new String[]{email, password}
        );

        boolean exists = cursor.getCount() > 0;
        cursor.close();

        return exists;
    }

    // Регистрация пользователя


    // Получение пользователя по email
    public User getUserByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT email, first_name, last_name, photo_uri FROM users WHERE email = ?",
                new String[]{email}
        );

        if (cursor.moveToFirst()) {
            User user = new User(
                    cursor.getString(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3)
            );
            cursor.close();
            return user;
        }

        cursor.close();
        return null;
    }

    // Обновление фото пользователя
    public void updateUserPhoto(String email, String photoUri) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("photo_uri", photoUri);

        db.update("users", values, "email = ?", new String[]{email});
    }

    // ===== ОБНОВЛЕНИЕ ПРОФИЛЯ =====
    public void updateUserProfile(String email, String firstName, String lastName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("first_name", firstName);
        values.put("last_name", lastName);
        db.update("users", values, "email = ?", new String[]{email});
    }


}

