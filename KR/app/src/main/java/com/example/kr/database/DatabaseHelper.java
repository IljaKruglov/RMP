package com.example.kr.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";

    // Название базы данных
    private static final String DATABASE_NAME = "codecraft.db";

    // Версия базы данных
    private static final int DATABASE_VERSION = 1;

    // Таблица пользователей
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_UNLOCKED = "unlocked";

    public static final String COLUMN_USER_ID = "user_id";
    public static final String COLUMN_FIRST_NAME = "first_name";
    public static final String COLUMN_LAST_NAME = "last_name";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_AVATAR = "avatar";
    public static final String COLUMN_LAST_LOGIN = "last_login";

    // Таблица уроков
    public static final String TABLE_LESSONS = "lessons";
    public static final String COLUMN_LESSON_ID = "lesson_id";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_CONTENT = "content";
    public static final String COLUMN_SECTION = "section";
    public static final String COLUMN_ORDER = "lesson_order";
    public static final String COLUMN_IS_COMPLETED = "is_completed";


    // Таблица прогресса тестов
    public static final String TABLE_TEST_PROGRESS = "test_progress";
    public static final String COLUMN_PROGRESS_ID = "progress_id";
    public static final String COLUMN_TEST_ID = "test_id";
    public static final String COLUMN_SCORE = "score";
    public static final String COLUMN_TOTAL_QUESTIONS = "total_questions";
    public static final String COLUMN_ANSWERS = "answers";
    public static final String COLUMN_COMPLETED_AT = "completed_at";

    // SQL для создания таблицы пользователей
    private static final String CREATE_TABLE_USERS =
            "CREATE TABLE " + TABLE_USERS + "(" +
                    COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COLUMN_FIRST_NAME + " TEXT," +
                    COLUMN_LAST_NAME + " TEXT," +
                    COLUMN_EMAIL + " TEXT UNIQUE," +
                    COLUMN_AVATAR + " TEXT," +
                    COLUMN_LAST_LOGIN + " DATETIME DEFAULT CURRENT_TIMESTAMP" +
                    ");";

    // SQL для создания таблицы уроков
    private static final String CREATE_TABLE_LESSONS =
            "CREATE TABLE " + TABLE_LESSONS + "(" +
                    COLUMN_LESSON_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COLUMN_TITLE + " TEXT NOT NULL," +
                    COLUMN_DESCRIPTION + " TEXT," +
                    COLUMN_CONTENT + " TEXT," +
                    COLUMN_SECTION + " INTEGER DEFAULT 1," +
                    COLUMN_ORDER + " INTEGER DEFAULT 0," +
                    COLUMN_IS_COMPLETED + " INTEGER DEFAULT 0" +
                    ");";

    // SQL для создания таблицы прогресса тестов
    private static final String CREATE_TABLE_TEST_PROGRESS =
            "CREATE TABLE " + TABLE_TEST_PROGRESS + "(" +
                    COLUMN_PROGRESS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COLUMN_USER_ID + " INTEGER," +
                    COLUMN_TEST_ID + " INTEGER," +
                    COLUMN_SCORE + " INTEGER DEFAULT 0," +
                    COLUMN_TOTAL_QUESTIONS + " INTEGER DEFAULT 0," +
                    COLUMN_ANSWERS + " TEXT," +
                    COLUMN_COMPLETED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY(" + COLUMN_USER_ID + ") REFERENCES " +
                    TABLE_USERS + "(" + COLUMN_USER_ID + ")" +
                    ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.d(TAG, "Создание базы данных");

        // Создаем таблицы
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_LESSONS);
        db.execSQL(CREATE_TABLE_TEST_PROGRESS);

        Log.d(TAG, "База данных создана успешно");

        // Добавляем начальные данные (опционально)
        insertInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.d(TAG, "Обновление базы данных с версии " + oldVersion + " на " + newVersion);

        // Удаляем старые таблицы
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TEST_PROGRESS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LESSONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);

        // Создаем заново
        onCreate(db);
    }

    /**
     * Вставка начальных данных
     */
    private void insertInitialData(SQLiteDatabase db) {
        Log.d(TAG, "Вставка начальных данных");

        try {
            // Пример начальных уроков
            String[] lessons = {
                    "INSERT INTO " + TABLE_LESSONS + " (" +
                            COLUMN_TITLE + ", " + COLUMN_DESCRIPTION + ", " + COLUMN_SECTION + ", " + COLUMN_ORDER + ") VALUES " +
                            "('Введение в программирование', 'Основные понятия и принципы программирования', 1, 1)",

                    "INSERT INTO " + TABLE_LESSONS + " (" +
                            COLUMN_TITLE + ", " + COLUMN_DESCRIPTION + ", " + COLUMN_SECTION + ", " + COLUMN_ORDER + ") VALUES " +
                            "('Переменные и типы данных', 'Работа с переменными и основными типами данных', 1, 2)",

                    "INSERT INTO " + TABLE_LESSONS + " (" +
                            COLUMN_TITLE + ", " + COLUMN_DESCRIPTION + ", " + COLUMN_SECTION + ", " + COLUMN_ORDER + ") VALUES " +
                            "('Условные операторы', 'Использование if, else, switch', 2, 1)",

                    "INSERT INTO " + TABLE_LESSONS + " (" +
                            COLUMN_TITLE + ", " + COLUMN_DESCRIPTION + ", " + COLUMN_SECTION + ", " + COLUMN_ORDER + ") VALUES " +
                            "('Циклы', 'Работа с циклами for, while, do-while', 2, 2)",

                    "INSERT INTO " + TABLE_LESSONS + " (" +
                            COLUMN_TITLE + ", " + COLUMN_DESCRIPTION + ", " + COLUMN_SECTION + ", " + COLUMN_ORDER + ") VALUES " +
                            "('Функции и методы', 'Создание и использование функций', 3, 1)",

                    "INSERT INTO " + TABLE_LESSONS + " (" +
                            COLUMN_TITLE + ", " + COLUMN_DESCRIPTION + ", " + COLUMN_SECTION + ", " + COLUMN_ORDER + ") VALUES " +
                            "('Финальный проект', 'Создание собственного проекта', 4, 1)"
            };

            for (String sql : lessons) {
                db.execSQL(sql);
            }

            Log.d(TAG, "Начальные данные добавлены успешно");

        } catch (Exception e) {
            Log.e(TAG, "Ошибка при добавлении начальных данных: " + e.getMessage());
        }
    }

    /**
     * Очистка базы данных (для тестов)
     */
    public void clearDatabase() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_TEST_PROGRESS);
        db.execSQL("DELETE FROM " + TABLE_LESSONS);
        db.execSQL("DELETE FROM " + TABLE_USERS);
        db.close();
    }
}