package com.example.kr;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.kr.models.User;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "kr.db";
    private static final int DB_VERSION = 4;

    // ---------- TABLES ----------
    private static final String TABLE_USERS = "users";
    private static final String TABLE_PROGRESS = "progress";
    private static final String TABLE_TESTS = "tests";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // ---------- CREATE ----------
    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL(
                "CREATE TABLE users (" +
                        "email TEXT PRIMARY KEY," +
                        "password TEXT," +
                        "first_name TEXT," +
                        "last_name TEXT," +
                        "photo_uri TEXT" +
                        ")"
        );

        db.execSQL(
                "CREATE TABLE progress (" +
                        "email TEXT," +
                        "lesson_id INTEGER," +
                        "PRIMARY KEY(email, lesson_id)" +
                        ")"
        );

        db.execSQL(
                "CREATE TABLE tests (" +
                        "email TEXT," +
                        "test_id INTEGER," +
                        "percent INTEGER," +
                        "PRIMARY KEY(email, test_id)" +
                        ")"
        );
    }

    // ---------- UPGRADE ----------
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS progress");
        db.execSQL("DROP TABLE IF EXISTS tests");
        onCreate(db);
    }

    // =====================================================
    // ================= AUTH ===============================
    // =====================================================

    public boolean registerUser(
            String email,
            String password,
            String firstName,
            String lastName
    ) {
        SQLiteDatabase db = getWritableDatabase();

        Cursor c = db.rawQuery(
                "SELECT email FROM users WHERE email=?",
                new String[]{email}
        );

        if (c.moveToFirst()) {
            c.close();
            return false;
        }
        c.close();

        ContentValues v = new ContentValues();
        v.put("email", email);
        v.put("password", password);
        v.put("first_name", firstName);
        v.put("last_name", lastName);
        v.put("photo_uri", (String) null);

        db.insert(TABLE_USERS, null, v);
        return true;
    }

    public boolean loginUser(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor c = db.rawQuery(
                "SELECT email FROM users WHERE email=? AND password=?",
                new String[]{email, password}
        );

        boolean ok = c.moveToFirst();
        c.close();
        return ok;
    }

    // =====================================================
    // ================= USER ===============================
    // =====================================================

    public User getUserByEmail(String email) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor c = db.rawQuery(
                "SELECT email, first_name, last_name, photo_uri FROM users WHERE email=?",
                new String[]{email}
        );

        if (!c.moveToFirst()) {
            c.close();
            return null;
        }

        User user = new User(
                c.getString(0),
                c.getString(1),
                c.getString(2),
                c.getString(3)
        );

        c.close();
        return user;
    }

    public void updateUserProfile(String email, String firstName, String lastName) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues v = new ContentValues();
        v.put("first_name", firstName);
        v.put("last_name", lastName);

        db.update(TABLE_USERS, v, "email=?", new String[]{email});
    }

    public void updateUserPhoto(String email, String uri) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues v = new ContentValues();
        v.put("photo_uri", uri);

        db.update(TABLE_USERS, v, "email=?", new String[]{email});
    }

    // =====================================================
    // ================= LESSONS ============================
    // =====================================================

    public void completeLesson(String email, int lessonId) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues v = new ContentValues();
        v.put("email", email);
        v.put("lesson_id", lessonId);

        db.insertWithOnConflict(
                TABLE_PROGRESS,
                null,
                v,
                SQLiteDatabase.CONFLICT_IGNORE
        );
    }

    public boolean isLessonAvailable(String email, int lessonId) {
        // Если это первый урок - всегда доступен
        if (lessonId == 1) return true;

        // Если это урок после теста (например, урок 3 после теста 101)
        if (lessonId == 7) {
            // Проверяем, пройден ли тест 101 (после уроков 1-2)
            return isTestPassed(email, 101);
        }
        if (lessonId == 10) {
            // Проверяем, пройден ли тест 102 (после уроков 3-4)
            return isTestPassed(email, 102);
        }
        if (lessonId == 16) {
            // Проверяем, пройден ли тест 103 (после уроков 5-6)
            return isTestPassed(email, 103);
        }

        // Для обычных уроков проверяем предыдущий урок
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT 1 FROM progress WHERE email=? AND lesson_id=?",
                new String[]{email, String.valueOf(lessonId - 1)}
        );

        boolean ok = c.moveToFirst();
        c.close();
        return ok;
    }

    // =====================================================
    // ================= TESTS ==============================
    // =====================================================

    public void saveTestResult(String email, int testId, int percent) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues v = new ContentValues();
        v.put("email", email);
        v.put("test_id", testId);
        v.put("percent", percent);

        db.insertWithOnConflict(
                TABLE_TESTS,
                null,
                v,
                SQLiteDatabase.CONFLICT_REPLACE
        );
    }

    public boolean isTestPassed(String email, int testId) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor c = db.rawQuery(
                "SELECT percent FROM tests WHERE email=? AND test_id=?",
                new String[]{email, String.valueOf(testId)}
        );

        boolean ok = false;
        if (c.moveToFirst()) {
            ok = c.getInt(0) >= 70;
        }

        c.close();
        return ok;
    }

    // =====================================================
    // ================= TEST AVAILABILITY =================
    // =====================================================

    public boolean isTestAvailable(String email, int testId) {
        // Проверяем, пройден ли последний урок перед тестом
        int requiredLesson = 0;

        if (testId == 101) requiredLesson = 6;    // Тест 1 после урока 2
        else if (testId == 102) requiredLesson = 9; // Тест 2 после урока 4
        else if (testId == 103) requiredLesson = 15; // Тест 3 после урока 6
        else if (testId == 200) requiredLesson = 15;
        if (requiredLesson == 0) return false;

        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT 1 FROM progress WHERE email=? AND lesson_id=?",
                new String[]{email, String.valueOf(requiredLesson)}
        );

        boolean available = c.moveToFirst();
        c.close();
        return available;
    }
}