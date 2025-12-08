package com.example.kr;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.kr.database.DatabaseHelper;
import com.example.kr.utils.SessionManager;
import java.util.ArrayList;
import java.util.List;

public class LessonActivity extends AppCompatActivity {

    // Объявляем переменные для компонентов
    private TextView tvLessonTitle;
    private ImageButton btnBack;
    private Button btnPrev, btnNext, btnToMaterials;
    private LinearLayout containerParagraphs;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    // Переменные для текущего урока
    private String lessonId;
    private String lessonTitle;
    private List<String> paragraphs = new ArrayList<>();
    private int currentPage = 0;

    // Тег для логирования
    private static final String TAG = "LessonActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lesson);

        // Получаем данные из Intent
        Intent intent = getIntent();
        lessonId = intent.getStringExtra("lesson_id");
        lessonTitle = intent.getStringExtra("lesson_title");

        // Проверяем, получены ли данные
        if (lessonId == null || lessonTitle == null) {
            Log.e(TAG, "Не получены данные урока");
            finish();
            return;
        }

        Log.d(TAG, "Открываем урок: " + lessonTitle + " (ID: " + lessonId + ")");

        // Инициализируем менеджер сессии
        sessionManager = new SessionManager(this);

        // Инициализируем базу данных
        dbHelper = new DatabaseHelper(this);

        // Инициализируем View элементы
        initViews();

        // Настраиваем слушатели событий
        setupListeners();

        // Загружаем контент урока
        loadLessonContent();

        // Отображаем первый параграф
        showPage(0);
    }

    /**
     * Инициализация всех View компонентов
     */
    private void initViews() {
        Log.d(TAG, "Инициализация View компонентов");

        tvLessonTitle = findViewById(R.id.tvLessonTitle);
        btnBack = findViewById(R.id.btnBack);
        btnPrev = findViewById(R.id.btnPrev);
        btnNext = findViewById(R.id.btnNext);
        btnToMaterials = findViewById(R.id.btnToMaterials);
        containerParagraphs = findViewById(R.id.containerParagraphs);

        // Устанавливаем заголовок урока
        tvLessonTitle.setText(lessonTitle);
    }

    /**
     * Настройка слушателей событий
     */
    private void setupListeners() {
        Log.d(TAG, "Настройка слушателей событий");

        // Кнопка "Назад" в AppBar
        btnBack.setOnClickListener(v -> {
            Log.d(TAG, "Нажата кнопка Назад");
            finish();
        });

        // Кнопка "Назад" для навигации по параграфам
        btnPrev.setOnClickListener(v -> {
            Log.d(TAG, "Нажата кнопка Предыдущий параграф");
            if (currentPage > 0) {
                currentPage--;
                showPage(currentPage);
            }
        });

        // Кнопка "Далее" для навигации по параграфам
        btnNext.setOnClickListener(v -> {
            Log.d(TAG, "Нажата кнопка Следующий параграф");
            if (currentPage < paragraphs.size() - 1) {
                currentPage++;
                showPage(currentPage);
            } else {
                // Если это последний параграф, завершаем урок
                completeLesson();
            }
        });

        // Кнопка "К материалам курса"
        btnToMaterials.setOnClickListener(v -> {
            Log.d(TAG, "Нажата кнопка К материалам курса");

            // Создаем Intent для возврата на главную страницу
            Intent intent = new Intent(LessonActivity.this, MainActivity.class);

            // Очищаем стек активностей, чтобы нельзя было вернуться назад
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);

            // Запускаем главную активность
            startActivity(intent);

            // Завершаем текущую активность
            finish();
        });
    }

    /**
     * Загрузка контента урока из базы данных
     */
    private void loadLessonContent() {
        Log.d(TAG, "Загрузка контента урока из базы данных");

        // Получаем объект для чтения базы данных
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // SQL запрос для получения контента урока
        String query = "SELECT " + DatabaseHelper.COLUMN_CONTENT +
                " FROM " + DatabaseHelper.TABLE_LESSONS +
                " WHERE " + DatabaseHelper.COLUMN_LESSON_ID + " = ?";

        // Выполняем запрос
        Cursor cursor = db.rawQuery(query, new String[]{lessonId});

        // Обрабатываем результат запроса
        if (cursor.moveToFirst()) {
            String content = cursor.getString(cursor.getColumnIndex(DatabaseHelper.COLUMN_CONTENT));

            // Разбиваем контент на параграфы
            paragraphs = splitContentIntoParagraphs(content);

            Log.d(TAG, "Загружено параграфов: " + paragraphs.size());
        } else {
            Log.e(TAG, "Урок не найден в базе данных: " + lessonId);
        }

        // Закрываем курсор и соединение с базой данных
        cursor.close();
        db.close();
    }

    /**
     * Разбивает контент урока на параграфы
     * @param content Полный контент урока
     * @return Список параграфов
     */
    private List<String> splitContentIntoParagraphs(String content) {
        List<String> result = new ArrayList<>();

        if (content == null || content.isEmpty()) {
            return result;
        }

        // Разделяем контент по двойным переносам строк (форматирование из HTML)
        String[] parts = content.split("\\\\n\\\\n");

        for (String part : parts) {
            // Убираем лишние пробелы и добавляем в список
            String trimmedPart = part.trim();
            if (!trimmedPart.isEmpty()) {
                result.add(trimmedPart);
            }
        }

        // Если не нашли разделителей, используем одиночные переносы строк
        if (result.isEmpty()) {
            String[] singleParts = content.split("\\\\n");
            for (String part : singleParts) {
                String trimmedPart = part.trim();
                if (!trimmedPart.isEmpty()) {
                    result.add(trimmedPart);
                }
            }
        }

        return result;
    }

    /**
     * Отображение конкретной страницы (параграфа) урока
     * @param page Номер страницы (параграфа)
     */
    private void showPage(int page) {
        Log.d(TAG, "Показ страницы " + page + " из " + paragraphs.size());

        // Проверяем валидность номера страницы
        if (page < 0 || page >= paragraphs.size()) {
            Log.e(TAG, "Неверный номер страницы: " + page);
            return;
        }

        // Очищаем контейнер перед добавлением нового контента
        containerParagraphs.removeAllViews();

        // Получаем текущий параграф
        String paragraph = paragraphs.get(page);

        // Создаем и добавляем View для параграфа
        View paragraphView = createParagraphView(paragraph);
        containerParagraphs.addView(paragraphView);

        // Обновляем состояние кнопок навигации
        updateNavigationButtons();

        // Прокручиваем к началу контента
        containerParagraphs.post(() -> {
            // Находим родительский NestedScrollView
            if (containerParagraphs.getParent() instanceof android.widget.ScrollView) {
                ((android.widget.ScrollView) containerParagraphs.getParent()).smoothScrollTo(0, 0);
            } else if (containerParagraphs.getParent() instanceof androidx.core.widget.NestedScrollView) {
                ((androidx.core.widget.NestedScrollView) containerParagraphs.getParent()).smoothScrollTo(0, 0);
            }
        });
    }

    /**
     * Создает View для отображения параграфа
     * @param text Текст параграфа
     * @return View с отформатированным текстом
     */
    private View createParagraphView(String text) {
        // Загружаем layout для параграфа
        LayoutInflater inflater = LayoutInflater.from(this);
        View view = inflater.inflate(R.layout.item_paragraph, containerParagraphs, false);

        // Получаем TextView для текста
        TextView tvParagraph = view.findViewById(R.id.tvParagraph);

        // Обрабатываем HTML теги и форматирование
        String formattedText = formatLessonText(text);

        // Устанавливаем текст (поддерживаем HTML разметку)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            tvParagraph.setText(Html.fromHtml(formattedText, Html.FROM_HTML_MODE_COMPACT));
        } else {
            tvParagraph.setText(Html.fromHtml(formattedText));
        }

        return view;
    }

    /**
     * Форматирует текст урока для отображения
     * @param text Исходный текст
     * @return Отформатированный текст с HTML разметкой
     */
    private String formatLessonText(String text) {
        // Заменяем специальные последовательности на HTML теги
        String formatted = text;

        // Заменяем переносы строк на HTML теги
        formatted = formatted.replace("\\n", "<br>");

        // Выделяем код (между кавычками)
        formatted = formatted.replace("\"", "<font color='#e6db74'>\"");
        // Здесь можно добавить больше правил форматирования

        // Оборачиваем в общий контейнер
        formatted = "<div style='font-size:16px; line-height:1.6; color:#333;'>" +
                formatted + "</div>";

        return formatted;
    }

    /**
     * Обновляет состояние кнопок навигации
     */
    private void updateNavigationButtons() {
        // Кнопка "Назад" активна, только если есть предыдущая страница
        btnPrev.setEnabled(currentPage > 0);
        btnPrev.setAlpha(currentPage > 0 ? 1.0f : 0.5f);

        // Текст кнопки "Далее" зависит от того, последняя ли это страница
        if (currentPage < paragraphs.size() - 1) {
            btnNext.setText("Далее");
            // Удалите строки с setIconResource, если btnNext - обычный Button
            // btnNext.setIconResource(R.drawable.ic_arrow_right);
        } else {
            btnNext.setText("Завершить урок");
            // Удалите строки с setIconResource, если btnNext - обычный Button
            // btnNext.setIconResource(R.drawable.ic_check);
        }

        Log.d(TAG, "Навигация: страница " + (currentPage + 1) + " из " + paragraphs.size());
    }

    /**
     * Завершение урока и обновление прогресса
     */
    private void completeLesson() {
        Log.d(TAG, "Завершение урока: " + lessonId);

        // Получаем объект для записи в базу данных
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // Обновляем статус урока в базе данных
        // ИСПРАВЛЕНО: используем правильное имя колонки
        String updateQuery = "UPDATE " + DatabaseHelper.TABLE_LESSONS +
                " SET " + DatabaseHelper.COLUMN_IS_COMPLETED + " = 1" +  // ИСПРАВЛЕНО
                " WHERE " + DatabaseHelper.COLUMN_LESSON_ID + " = ?";

        db.execSQL(updateQuery, new String[]{lessonId});

        // Также обновляем таблицу прогресса
        updateUserProgress();

        // Закрываем соединение с базой данных
        db.close();

        // Показываем сообщение об успешном завершении
        // Можно использовать Snackbar или Toast
        // Toast.makeText(this, "Урок завершен!", Toast.LENGTH_SHORT).show();

        // Возвращаемся на главную страницу
        Intent intent = new Intent(LessonActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
    /**
     * Обновление прогресса пользователя в базе данных
     */
    private void updateUserProgress() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // Сначала проверим, есть ли таблица прогресса пользователей
        // Если нет, создадим временную логику

        try {
            // Проверяем, есть ли таблица user_progress
            Cursor cursor = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='user_progress'", null);
            boolean tableExists = cursor.moveToFirst();
            cursor.close();

            if (!tableExists) {
                Log.d(TAG, "Таблица user_progress не найдена, создаем...");
                // Создаем таблицу прогресса пользователей
                String createTableSQL = "CREATE TABLE user_progress (" +
                        "progress_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "user_id INTEGER," +
                        "lesson_id TEXT," +
                        "completed INTEGER DEFAULT 0," +
                        "unlocked INTEGER DEFAULT 0," +
                        "completed_at DATETIME DEFAULT CURRENT_TIMESTAMP)";
                db.execSQL(createTableSQL);
            }

            // Проверяем, есть ли уже запись о прогрессе для этого урока
            String checkQuery = "SELECT COUNT(*) FROM user_progress" +
                    " WHERE user_id = ?" +
                    " AND lesson_id = ?";

            cursor = db.rawQuery(checkQuery,
                    new String[]{String.valueOf(sessionManager.getUserId()), lessonId});

            cursor.moveToFirst();
            int count = cursor.getInt(0);
            cursor.close();

            if (count > 0) {
                // Обновляем существующую запись
                String updateQuery = "UPDATE user_progress" +
                        " SET completed = 1" +
                        " WHERE user_id = ?" +
                        " AND lesson_id = ?";

                db.execSQL(updateQuery,
                        new String[]{String.valueOf(sessionManager.getUserId()), lessonId});
            } else {
                // Создаем новую запись
                String insertQuery = "INSERT INTO user_progress" +
                        " (user_id, lesson_id, unlocked, completed) VALUES (?, ?, 1, 1)";

                db.execSQL(insertQuery,
                        new String[]{String.valueOf(sessionManager.getUserId()), lessonId});
            }

        } catch (Exception e) {
            Log.e(TAG, "Ошибка при обновлении прогресса: " + e.getMessage());
        }
    }

    /**
     * Разблокировка следующего урока
     */
    private void unlockNextLesson() {
        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();

            // Определяем следующий урок на основе текущего lessonId
            if (lessonId.startsWith("tema_")) {
                String[] parts = lessonId.split("_");
                if (parts.length == 3) {
                    int section = Integer.parseInt(parts[1]);
                    int lessonNum = Integer.parseInt(parts[2]);

                    // Формируем ID следующего урока
                    String nextLessonId = "tema_" + section + "_" + (lessonNum + 1);

                    // Разблокируем следующий урок - используем прямое имя колонки
                    String unlockQuery = "UPDATE " + DatabaseHelper.TABLE_LESSONS +
                            " SET is_unlocked = 1" +
                            " WHERE " + DatabaseHelper.COLUMN_LESSON_ID + " = ?";

                    db.execSQL(unlockQuery, new String[]{nextLessonId});

                    Log.d(TAG, "Разблокирован следующий урок: " + nextLessonId);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Ошибка при разблокировке следующего урока: " + e.getMessage());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "LessonActivity onDestroy");

        // Закрываем соединение с базой данных при уничтожении активности
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}