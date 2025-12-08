package com.example.rmp_lab7;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "notes.db";
    private static final int DB_VERSION = 2; // Увеличиваем версию БД

    private static final String TABLE_NOTES = "notes";
    private static final String COL_ID = "_id";
    private static final String COL_TITLE = "title";
    private static final String COL_DATE = "date";
    private static final String COL_PLACE = "place";
    private static final String COL_TEXT = "text";
    private static final String COL_EMOTION = "emotion"; // Добавляем колонку для эмоций

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_NOTES + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TITLE + " TEXT, " +
                COL_DATE + " TEXT, " +
                COL_PLACE + " TEXT, " +
                COL_TEXT + " TEXT, " +
                COL_EMOTION + " TEXT)"; // Добавляем колонку эмоций
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Добавляем колонку emotion если обновляем с версии 1
            db.execSQL("ALTER TABLE " + TABLE_NOTES + " ADD COLUMN " + COL_EMOTION + " TEXT");
        }
    }

    // Добавить заметку
    public long addNote(String title, String date, String place, String text, String emotion) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, title);
        values.put(COL_DATE, date);
        values.put(COL_PLACE, place);
        values.put(COL_TEXT, text);
        values.put(COL_EMOTION, emotion);
        return db.insert(TABLE_NOTES, null, values);
    }

    // Обновить заметку
    public void updateNote(long id, String title, String date, String place, String text, String emotion) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, title);
        values.put(COL_DATE, date);
        values.put(COL_PLACE, place);
        values.put(COL_TEXT, text);
        values.put(COL_EMOTION, emotion);
        db.update(TABLE_NOTES, values, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    // Получить все заметки
    public ArrayList<Note> getAllNotes() {
        ArrayList<Note> notes = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NOTES, null);

        if (cursor.moveToFirst()) {
            do {
                Note note = new Note(
                        cursor.getLong(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5) // Получаем эмоцию
                );
                notes.add(note);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return notes;
    }

    // Удалить заметку
    public void deleteNote(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NOTES, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }
}