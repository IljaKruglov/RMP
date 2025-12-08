package com.example.kr;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.kr.database.DatabaseHelper;
import com.example.kr.models.Lesson;
import com.example.kr.utils.SessionManager;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // Объявляем переменные для компонентов
    private RecyclerView rvSection1, rvSection2, rvSection3, rvFinalSection;
    private Button btnProfile;
    private SessionManager sessionManager;
    private DatabaseHelper dbHelper;

    // Списки для уроков разных разделов
    private List<Lesson> section1Lessons = new ArrayList<>();
    private List<Lesson> section2Lessons = new ArrayList<>();
    private List<Lesson> section3Lessons = new ArrayList<>();
    private List<Lesson> finalSectionLessons = new ArrayList<>();

    // Теги для логирования
    private static final String TAG = "MainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Инициализируем менеджер сессии
        sessionManager = new SessionManager(this);

        // Проверяем, авторизован ли пользователь
        if (!sessionManager.isLoggedIn()) {
            // Если не авторизован, возвращаем на экран входа
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        // Инициализируем базу данных
        dbHelper = new DatabaseHelper(this);

        // Инициализируем все View элементы
        initViews();

        // Настраиваем слушатели событий
        setupListeners();

        // Загружаем уроки из базы данных
        loadLessonsFromDatabase();

        // Настраиваем адаптеры для RecyclerView
        setupRecyclerViews();
    }

    /**
     * Инициализация всех View компонентов
     */
    private void initViews() {
        Log.d(TAG, "Инициализация View компонентов");

        rvSection1 = findViewById(R.id.rvSection1);
        rvSection2 = findViewById(R.id.rvSection2);
        rvSection3 = findViewById(R.id.rvSection3);
        rvFinalSection = findViewById(R.id.rvFinalSection);
        btnProfile = findViewById(R.id.btnProfile);

        // Устанавливаем LayoutManager для RecyclerView
        rvSection1.setLayoutManager(new LinearLayoutManager(this));
        rvSection2.setLayoutManager(new LinearLayoutManager(this));
        rvSection3.setLayoutManager(new LinearLayoutManager(this));
        rvFinalSection.setLayoutManager(new LinearLayoutManager(this));

        // Отключаем анимацию прокрутки для лучшей производительности
        rvSection1.setItemAnimator(null);
        rvSection2.setItemAnimator(null);
        rvSection3.setItemAnimator(null);
        rvFinalSection.setItemAnimator(null);
    }

    /**
     * Настройка слушателей событий
     */
    private void setupListeners() {
        Log.d(TAG, "Настройка слушателей событий");

        // Обработчик нажатия на кнопку "Личный кабинет"
        btnProfile.setOnClickListener(v -> {
            Log.d(TAG, "Нажата кнопка Личный кабинет");
            Intent intent = new Intent(MainActivity.this, PersonalAccountActivity.class);
            startActivity(intent);
        });
    }

    /**
     * Загрузка уроков из локальной базы данных SQLite
     */
    private void loadLessonsFromDatabase() {
        Log.d(TAG, "Загрузка уроков из базы данных");

        // Получаем объект для чтения базы данных
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Загружаем уроки для раздела 1
        section1Lessons = getLessonsBySection(db, 1);
        Log.d(TAG, "Загружено уроков раздела 1: " + section1Lessons.size());

        // Загружаем уроки для раздела 2
        section2Lessons = getLessonsBySection(db, 2);
        Log.d(TAG, "Загружено уроков раздела 2: " + section2Lessons.size());

        // Загружаем уроки для раздела 3
        section3Lessons = getLessonsBySection(db, 3);
        Log.d(TAG, "Загружено уроков раздела 3: " + section3Lessons.size());

        // Загружаем финальный раздел
        finalSectionLessons = getLessonsBySection(db, 4);
        Log.d(TAG, "Загружено уроков финального раздела: " + finalSectionLessons.size());

        // Закрываем соединение с базой данных
        db.close();
    }

    /**
     * Получение уроков по номеру раздела из базы данных
     * @param db Объект базы данных
     * @param section Номер раздела
     * @return Список уроков в разделе
     */
    private List<Lesson> getLessonsBySection(SQLiteDatabase db, int section) {
        List<Lesson> lessons = new ArrayList<>();

        // SQL запрос для получения уроков определенного раздела
        String query = "SELECT * FROM " + DatabaseHelper.TABLE_LESSONS +
                " WHERE " + DatabaseHelper.COLUMN_SECTION + " = ?" +
                " ORDER BY " + DatabaseHelper.COLUMN_ORDER;

        // Выполняем запрос
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(section)});

        // Обрабатываем результаты запроса
        if (cursor.moveToFirst()) {
            do {
                // Создаем объект Lesson из данных курсора
                Lesson lesson = new Lesson();

                // Устанавливаем только id (без lessonId)
                lesson.setId(cursor.getInt(cursor.getColumnIndex(DatabaseHelper.COLUMN_LESSON_ID)));
                lesson.setTitle(cursor.getString(cursor.getColumnIndex(DatabaseHelper.COLUMN_TITLE)));
                lesson.setContent(cursor.getString(cursor.getColumnIndex(DatabaseHelper.COLUMN_CONTENT)));
                lesson.setSection(cursor.getInt(cursor.getColumnIndex(DatabaseHelper.COLUMN_SECTION)));

                // Проверяем наличие колонки order
                try {
                    lesson.setOrderNum(cursor.getInt(cursor.getColumnIndex(DatabaseHelper.COLUMN_ORDER)));
                } catch (Exception e) {
                    lesson.setOrderNum(0); // Значение по умолчанию
                }

                // Проверяем наличие колонки unlocked
                try {
                    int unlockedValue = cursor.getInt(cursor.getColumnIndex(DatabaseHelper.COLUMN_UNLOCKED));
                    // Если unlocked=1, то урок не заблокирован
                    lesson.setLocked(unlockedValue != 1);
                } catch (Exception e) {
                    lesson.setLocked(false); // По умолчанию не заблокирован
                }

                // Проверяем наличие колонки is_completed
                try {
                    int completedValue = cursor.getInt(cursor.getColumnIndex(DatabaseHelper.COLUMN_IS_COMPLETED));
                    lesson.setCompleted(completedValue == 1);
                } catch (Exception e) {
                    lesson.setCompleted(false); // По умолчанию не завершен
                }

                // Добавляем урок в список
                lessons.add(lesson);

            } while (cursor.moveToNext());
        }

        // Закрываем курсор
        cursor.close();

        return lessons;
    }

    /**
     * Настройка адаптеров для всех RecyclerView
     */
    private void setupRecyclerViews() {
        Log.d(TAG, "Настройка RecyclerView адаптеров");

        // Создаем адаптеры для каждого раздела
        LessonAdapter adapter1 = new LessonAdapter(section1Lessons);
        LessonAdapter adapter2 = new LessonAdapter(section2Lessons);
        LessonAdapter adapter3 = new LessonAdapter(section3Lessons);
        LessonAdapter adapterFinal = new LessonAdapter(finalSectionLessons);

        // Устанавливаем адаптеры
        rvSection1.setAdapter(adapter1);
        rvSection2.setAdapter(adapter2);
        rvSection3.setAdapter(adapter3);
        rvFinalSection.setAdapter(adapterFinal);

        // Настраиваем обработчик кликов для адаптеров
        setupAdapterClickListeners(adapter1);
        setupAdapterClickListeners(adapter2);
        setupAdapterClickListeners(adapter3);
        setupAdapterClickListeners(adapterFinal);
    }

    /**
     * Настройка обработчиков кликов для адаптера
     * @param adapter Адаптер уроков
     */
    private void setupAdapterClickListeners(LessonAdapter adapter) {
        adapter.setOnLessonClickListener(lesson -> {
            // Проверяем, открыт ли урок для изучения
            if (lesson.isUnlocked()) {
                Log.d(TAG, "Открываем урок: " + lesson.getTitle());

                // Запускаем активность урока
                Intent intent = new Intent(MainActivity.this, LessonActivity.class);
                // Используем id как строку, так как в базе lesson_id это INTEGER
                intent.putExtra("lesson_id", String.valueOf(lesson.getId()));
                intent.putExtra("lesson_title", lesson.getTitle());
                startActivity(intent);
            } else {
                Log.d(TAG, "Урок заблокирован: " + lesson.getTitle());
                // Можно показать сообщение пользователю
                // Toast.makeText(this, "Сначала завершите предыдущие уроки", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "MainActivity onResume");

        // При возвращении на главную страницу обновляем данные
        // Например, если пользователь завершил урок
        loadLessonsFromDatabase();
        setupRecyclerViews();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "MainActivity onDestroy");

        // Закрываем соединение с базой данных при уничтожении активности
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}

