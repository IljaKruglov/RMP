package com.example.kr;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.kr.models.User;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "kr.db";
    private static final int DB_VERSION = 3;

    public static final String TABLE_USERS = "users";
    public static final String TABLE_PROGRESS = "lesson_progress";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // ---------- USERS ----------
        db.execSQL(
                "CREATE TABLE users (" +
                        "email TEXT PRIMARY KEY," +
                        "password TEXT," +
                        "first_name TEXT," +
                        "last_name TEXT," +
                        "photo_uri TEXT" +
                        ")"
        );

        // ---------- LESSON PROGRESS ----------
        db.execSQL(
                "CREATE TABLE lesson_progress (" +
                        "email TEXT," +
                        "lesson_id INTEGER," +
                        "PRIMARY KEY(email, lesson_id)" +
                        ")"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PROGRESS);
        onCreate(db);
    }

    // ================= AUTH =================

    public boolean registerUser(String email, String password, String firstName, String lastName) {
        SQLiteDatabase db = getWritableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT email FROM users WHERE email = ?",
                new String[]{email}
        );

        if (cursor.moveToFirst()) {
            cursor.close();
            return false;
        }
        cursor.close();

        ContentValues values = new ContentValues();
        values.put("email", email);
        values.put("password", password);
        values.put("first_name", firstName);
        values.put("last_name", lastName);
        values.put("photo_uri", (String) null);

        db.insert(TABLE_USERS, null, values);
        return true;
    }

    public boolean loginUser(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT email FROM users WHERE email=? AND password=?",
                new String[]{email, password}
        );

        boolean ok = cursor.moveToFirst();
        cursor.close();
        return ok;
    }

    // ================= USER =================

    public User getUserByEmail(String email) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT email, first_name, last_name, photo_uri FROM users WHERE email=?",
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

    public void updateUserProfile(String email, String firstName, String lastName) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("first_name", firstName);
        values.put("last_name", lastName);

        db.update(TABLE_USERS, values, "email=?", new String[]{email});
    }

    // 🔥 ВОТ ОН — МЕТОД ДЛЯ АВАТАРКИ
    public void updateUserPhoto(String email, String photoUri) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("photo_uri", photoUri);

        db.update(TABLE_USERS, values, "email=?", new String[]{email});
    }

    // ================= LESSONS =================

    public void completeLesson(String email, int lessonId) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("email", email);
        values.put("lesson_id", lessonId);

        db.insertWithOnConflict(
                TABLE_PROGRESS,
                null,
                values,
                SQLiteDatabase.CONFLICT_IGNORE
        );
    }

    public boolean isLessonAvailable(String email, int lessonId) {
        if (lessonId == 1) return true;

        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT lesson_id FROM lesson_progress WHERE email=? AND lesson_id=?",
                new String[]{email, String.valueOf(lessonId - 1)}
        );

        boolean available = cursor.moveToFirst();
        cursor.close();
        return available;
    }
}
