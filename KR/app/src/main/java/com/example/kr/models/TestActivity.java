package com.example.kr.models;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.kr.MainActivity;
import com.example.kr.R;
import com.example.kr.database.DatabaseHelper;
import com.example.kr.utils.SessionManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TestActivity extends AppCompatActivity {

    // Объявляем переменные для компонентов
    private ImageButton btnBack;
    private TextView tvTestTitle, tvProgress, tvQuestion;
    private Button btnPrevQuestion, btnNextQuestion;
    private Button btnSaveProgress, btnRetryTest, btnBackToMaterials;
    private LinearLayout containerAnswers;
    private CardView cardQuestions, cardResults;

    // Переменные для управления тестом
    private Test currentTest;
    private List<TestQuestion> questions = new ArrayList<>();
    private Map<Integer, Integer> userAnswers = new HashMap<>(); // questionId -> answerId
    private int currentQuestionIndex = 0;
    private int correctAnswersCount = 0;
    private boolean testCompleted = false;

    // Вспомогательные объекты
    private SessionManager sessionManager;
    private DatabaseHelper dbHelper;

    // Тег для логирования
    private static final String TAG = "TestActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test);

        Log.d(TAG, "Создание TestActivity");

        // Получаем данные теста из Intent
        Intent intent = getIntent();
        String testId = intent.getStringExtra("test_id");
        String testTitle = intent.getStringExtra("test_title");

        if (testId == null) {
            Log.e(TAG, "Не получен test_id из Intent");
            finish();
            return;
        }

        Log.d(TAG, "Загрузка теста: " + testId + " - " + testTitle);

        // Инициализируем менеджер сессии
        sessionManager = new SessionManager(this);

        // Инициализируем базу данных
        dbHelper = new DatabaseHelper(this);

        // Инициализируем View элементы
        initViews();

        // Настраиваем слушатели событий
        setupListeners();

        // Загружаем тест из базы данных
        loadTestFromDatabase(testId, testTitle);

        // Отображаем первый вопрос
        showQuestion(currentQuestionIndex);

        // Обновляем прогресс
        updateProgressText();
    }

    /**
     * Инициализация всех View компонентов
     */
    private void initViews() {
        Log.d(TAG, "Инициализация View компонентов");

        // Навигация
        btnBack = findViewById(R.id.btnBack);

        // Элементы для вопросов
        tvTestTitle = findViewById(R.id.tvTestTitle);
        tvProgress = findViewById(R.id.tvProgress);
        tvQuestion = findViewById(R.id.tvQuestion);
        btnPrevQuestion = findViewById(R.id.btnPrevQuestion);
        btnNextQuestion = findViewById(R.id.btnNextQuestion);
        containerAnswers = findViewById(R.id.containerAnswers);
        cardQuestions = findViewById(R.id.cardQuestions);

        // Элементы для результатов
        cardResults = findViewById(R.id.cardResults);
        btnSaveProgress = findViewById(R.id.btnSaveProgress);
        btnRetryTest = findViewById(R.id.btnRetryTest);
        btnBackToMaterials = findViewById(R.id.btnBackToMaterials);
    }

    /**
     * Настройка слушателей событий
     */
    private void setupListeners() {
        Log.d(TAG, "Настройка слушателей событий");

        // Кнопка "Назад"
        btnBack.setOnClickListener(v -> {
            Log.d(TAG, "Нажата кнопка Назад");
            if (testCompleted) {
                // Если тест завершен, возвращаемся на главную
                Intent intent = new Intent(TestActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            } else {
                // Если тест не завершен, спрашиваем подтверждение
                showExitConfirmationDialog();
            }
        });

        // Кнопка "Предыдущий вопрос"
        btnPrevQuestion.setOnClickListener(v -> {
            Log.d(TAG, "Нажата кнопка Предыдущий вопрос");
            if (currentQuestionIndex > 0) {
                // Сохраняем текущий ответ
                saveCurrentAnswer();

                // Переходим к предыдущему вопросу
                currentQuestionIndex--;
                showQuestion(currentQuestionIndex);
                updateProgressText();
            }
        });

        // Кнопка "Следующий вопрос"
        btnNextQuestion.setOnClickListener(v -> {
            Log.d(TAG, "Нажата кнопка Следующий вопрос");

            // Проверяем, выбран ли ответ на текущий вопрос
            if (!isAnswerSelected()) {
                Toast.makeText(this, "Выберите ответ на вопрос", Toast.LENGTH_SHORT).show();
                return;
            }

            // Сохраняем текущий ответ
            saveCurrentAnswer();

            if (currentQuestionIndex < questions.size() - 1) {
                // Переходим к следующему вопросу
                currentQuestionIndex++;
                showQuestion(currentQuestionIndex);
                updateProgressText();
            } else {
                // Это последний вопрос - завершаем тест
                completeTest();
            }
        });

        // Кнопка "Сохранить прогресс"
        btnSaveProgress.setOnClickListener(v -> {
            Log.d(TAG, "Нажата кнопка Сохранить прогресс");
            saveTestProgress();
        });

        // Кнопка "Попробовать снова"
        btnRetryTest.setOnClickListener(v -> {
            Log.d(TAG, "Нажата кнопка Попробовать снова");
            restartTest();
        });

        // Кнопка "К материалам курса"
        btnBackToMaterials.setOnClickListener(v -> {
            Log.d(TAG, "Нажата кнопка К материалам курса");
            Intent intent = new Intent(TestActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }

    /**
     * Загрузка теста из базы данных
     */
    private void loadTestFromDatabase(String testId, String testTitle) {
        Log.d(TAG, "Загрузка теста из базы данных: " + testId);

        // В реальном приложении здесь будет загрузка из базы данных
        // Сейчас создаем тестовые данные

        currentTest = new Test();
        currentTest.setTestId(testId);
        currentTest.setTitle(testTitle != null ? testTitle : "Тест " + testId);
        currentTest.setMinScore(80); // Минимальный проходной балл 80%

        // Устанавливаем заголовок теста
        tvTestTitle.setText(currentTest.getTitle());

        // Создаем тестовые вопросы (в реальном приложении загружаем из базы)
        createTestQuestions();

        Log.d(TAG, "Тест загружен: " + questions.size() + " вопросов");
    }

    /**
     * Создание тестовых вопросов (временная реализация)
     */
    private void createTestQuestions() {
        // Вопрос 1
        TestQuestion question1 = new TestQuestion();
        question1.setId(1);
        question1.setText("Для вывода текста на экран в C++ используется:");
        question1.setCorrectAnswerId(2);
        question1.addAnswer(1, "print");
        question1.addAnswer(2, "cout");
        question1.addAnswer(3, "printf");
        question1.addAnswer(4, "System.out.println");
        questions.add(question1);

        // Вопрос 2
        TestQuestion question2 = new TestQuestion();
        question2.setId(2);
        question2.setText("Какой символ используется для перехода на новую строку?");
        question2.setCorrectAnswerId(3);
        question2.addAnswer(1, "/n");
        question2.addAnswer(2, "<br>");
        question2.addAnswer(3, "\\n");
        question2.addAnswer(4, "newline");
        questions.add(question2);

        // Вопрос 3
        TestQuestion question3 = new TestQuestion();
        question3.setId(3);
        question3.setText("Как правильно записать вывод 'Hello World' в C++?");
        question3.setCorrectAnswerId(4);
        question3.addAnswer(1, "cout >> \"Hello World\"");
        question3.addAnswer(2, "print(\"Hello World\")");
        question3.addAnswer(3, "cout < \"Hello World\"");
        question3.addAnswer(4, "cout << \"Hello World\"");
        questions.add(question3);

        // Можно добавить больше вопросов...
    }

    /**
     * Отображение вопроса по индексу
     */
    private void showQuestion(int index) {
        Log.d(TAG, "Показ вопроса " + (index + 1) + " из " + questions.size());

        if (index < 0 || index >= questions.size()) {
            Log.e(TAG, "Неверный индекс вопроса: " + index);
            return;
        }

        TestQuestion question = questions.get(index);

        // Устанавливаем текст вопроса
        tvQuestion.setText(question.getText());

        // Очищаем контейнер с ответами
        containerAnswers.removeAllViews();

        // Создаем RadioGroup для вариантов ответов
        RadioGroup radioGroup = new RadioGroup(this);
        radioGroup.setOrientation(LinearLayout.VERTICAL);

        // Добавляем варианты ответов
        for (TestQuestion.Answer answer : question.getAnswers()) {
            // Создаем RadioButton для каждого варианта ответа
            RadioButton radioButton = createAnswerRadioButton(answer);
            radioGroup.addView(radioButton);
        }

        // Добавляем RadioGroup в контейнер
        containerAnswers.addView(radioGroup);

        // Восстанавливаем выбранный ответ (если был)
        restoreSelectedAnswer(radioGroup, index);

        // Обновляем состояние кнопок навигации
        updateNavigationButtons();
    }

    /**
     * Создание RadioButton для варианта ответа
     */
    private RadioButton createAnswerRadioButton(TestQuestion.Answer answer) {
        RadioButton radioButton = new RadioButton(this);

        // Устанавливаем параметры layout
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 8, 0, 8);
        radioButton.setLayoutParams(params);

        // Устанавливаем текст ответа
        radioButton.setText(answer.getText());

        // Устанавливаем ID для идентификации
        radioButton.setId(answer.getId());

        // Настраиваем внешний вид
        radioButton.setTextSize(16);
        radioButton.setPadding(16, 16, 16, 16);
        radioButton.setBackgroundResource(R.drawable.radio_button_background);

        return radioButton;
    }

    /**
     * Восстановление выбранного ответа (если пользователь уже отвечал на этот вопрос)
     */
    private void restoreSelectedAnswer(RadioGroup radioGroup, int questionIndex) {
        TestQuestion question = questions.get(questionIndex);
        Integer selectedAnswerId = userAnswers.get(question.getId());

        if (selectedAnswerId != null) {
            // Находим RadioButton с нужным ID и выбираем его
            RadioButton radioButton = radioGroup.findViewById(selectedAnswerId);
            if (radioButton != null) {
                radioButton.setChecked(true);
            }
        }
    }

    /**
     * Сохранение текущего ответа
     */
    private void saveCurrentAnswer() {
        // Находим RadioGroup в контейнере
        if (containerAnswers.getChildAt(0) instanceof RadioGroup) {
            RadioGroup radioGroup = (RadioGroup) containerAnswers.getChildAt(0);
            int selectedId = radioGroup.getCheckedRadioButtonId();

            if (selectedId != -1) {
                TestQuestion currentQuestion = questions.get(currentQuestionIndex);
                userAnswers.put(currentQuestion.getId(), selectedId);

                Log.d(TAG, "Сохранен ответ на вопрос " + currentQuestionIndex +
                        ": ответ ID = " + selectedId);
            }
        }
    }

    /**
     * Проверка, выбран ли ответ на текущий вопрос
     */
    private boolean isAnswerSelected() {
        if (containerAnswers.getChildAt(0) instanceof RadioGroup) {
            RadioGroup radioGroup = (RadioGroup) containerAnswers.getChildAt(0);
            return radioGroup.getCheckedRadioButtonId() != -1;
        }
        return false;
    }

    /**
     * Обновление текста прогресса
     */
    private void updateProgressText() {
        String progressText = (currentQuestionIndex + 1) + "/" + questions.size();
        tvProgress.setText(progressText);
    }

    /**
     * Обновление состояния кнопок навигации
     */
    private void updateNavigationButtons() {
        // Кнопка "Назад" активна, если это не первый вопрос
        btnPrevQuestion.setEnabled(currentQuestionIndex > 0);
        btnPrevQuestion.setAlpha(currentQuestionIndex > 0 ? 1.0f : 0.5f);

        // Текст кнопки "Далее" зависит от того, последний ли это вопрос
        if (currentQuestionIndex < questions.size() - 1) {
            btnNextQuestion.setText("Далее");
        } else {
            btnNextQuestion.setText("Завершить тест");
        }
    }

    /**
     * Завершение теста и подсчет результатов
     */
    private void completeTest() {
        Log.d(TAG, "Завершение теста");

        // Считаем правильные ответы
        correctAnswersCount = 0;

        for (TestQuestion question : questions) {
            Integer userAnswerId = userAnswers.get(question.getId());

            if (userAnswerId != null && userAnswerId == question.getCorrectAnswerId()) {
                correctAnswersCount++;
            }
        }

        // Рассчитываем процент правильных ответов
        int totalQuestions = questions.size();
        int scorePercentage = (int) ((correctAnswersCount * 100.0) / totalQuestions);

        Log.d(TAG, "Результат теста: " + correctAnswersCount + "/" + totalQuestions +
                " (" + scorePercentage + "%)");

        // Проверяем, прошел ли пользователь тест
        boolean isPassed = scorePercentage >= currentTest.getMinScore();

        // Показываем результаты
        showResults(isPassed, correctAnswersCount, totalQuestions, scorePercentage);

        // Помечаем тест как завершенный
        testCompleted = true;
    }

    /**
     * Показ результатов теста
     */
    private void showResults(boolean isPassed, int correct, int total, int percentage) {
        Log.d(TAG, "Показ результатов теста: " + (isPassed ? "ПРОЙДЕН" : "НЕ ПРОЙДЕН"));

        // Скрываем контейнер с вопросами
        cardQuestions.setVisibility(View.GONE);

        // Показываем контейнер с результатами
        cardResults.setVisibility(View.VISIBLE);

        // Устанавливаем иконку результата
        int iconResId = isPassed ? R.drawable.ic_success : R.drawable.ic_failure;
        findViewById(R.id.ivResultIcon).setBackgroundResource(iconResId);

        // Устанавливаем заголовок результата
        TextView tvResultTitle = findViewById(R.id.tvResultTitle);
        tvResultTitle.setText(isPassed ? "Тест пройден!" : "Тест не пройден");
        tvResultTitle.setTextColor(getResources().getColor(
                isPassed ? R.color.success : R.color.danger
        ));

        // Устанавливаем статистику
        TextView tvResultStats = findViewById(R.id.tvResultStats);
        String statsText = String.format("Правильных ответов: %d из %d (%d%%)",
                correct, total, percentage);
        tvResultStats.setText(statsText);

        // Устанавливаем сообщение о результате
        TextView tvResultMessage = findViewById(R.id.tvResultMessage);
        String message;

        if (isPassed) {
            message = "Поздравляем! Вы успешно прошли тест.\n" +
                    "Минимальный проходной балл: " + currentTest.getMinScore() + "%\n" +
                    "Ваш результат: " + percentage + "%";

            // Показываем кнопку сохранения прогресса
            btnSaveProgress.setVisibility(View.VISIBLE);
            btnRetryTest.setVisibility(View.GONE);
        } else {
            message = "К сожалению, вы не прошли тест.\n" +
                    "Минимальный проходной балл: " + currentTest.getMinScore() + "%\n" +
                    "Ваш результат: " + percentage + "%\n" +
                    "Попробуйте еще раз после повторения материала.";

            // Показываем кнопку повторной попытки
            btnSaveProgress.setVisibility(View.GONE);
            btnRetryTest.setVisibility(View.VISIBLE);
        }

        tvResultMessage.setText(message);
    }

    /**
     * Сохранение прогресса теста
     */
    private void saveTestProgress() {
        Log.d(TAG, "Сохранение прогресса теста");

        // В реальном приложении здесь будет:
        // 1. Сохранение в локальную базу данных
        // 2. Отправка на сервер
        // 3. Разблокировка следующего урока

        // Показываем сообщение об успехе
        Toast.makeText(this, "Прогресс сохранен!", Toast.LENGTH_SHORT).show();

        // Обновляем кнопку
        btnSaveProgress.setText("✓ Прогресс сохранен");
        btnSaveProgress.setEnabled(false);
        btnSaveProgress.setBackgroundTintList(getResources().getColorStateList(R.color.success));

        // Здесь можно добавить логику разблокировки следующего урока
        // Например: unlockNextLesson(currentTest.getTestId());
    }

    /**
     * Перезапуск теста
     */
    private void restartTest() {
        Log.d(TAG, "Перезапуск теста");

        // Сбрасываем все данные
        userAnswers.clear();
        currentQuestionIndex = 0;
        correctAnswersCount = 0;
        testCompleted = false;

        // Показываем контейнер с вопросами
        cardQuestions.setVisibility(View.VISIBLE);
        cardResults.setVisibility(View.GONE);

        // Сбрасываем состояние кнопки сохранения прогресса
        btnSaveProgress.setText("Сохранить прогресс");
        btnSaveProgress.setEnabled(true);
        btnSaveProgress.setBackgroundTintList(getResources().getColorStateList(R.color.success));

        // Показываем первый вопрос
        showQuestion(currentQuestionIndex);
        updateProgressText();
    }

    /**
     * Показ диалога подтверждения выхода
     */
    private void showExitConfirmationDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Выход из теста");
        builder.setMessage("Вы уверены, что хотите выйти? Прогресс не будет сохранен.");

        builder.setPositiveButton("Выйти", (dialog, which) -> {
            Log.d(TAG, "Пользователь подтвердил выход из теста");
            finish();
        });

        builder.setNegativeButton("Остаться", (dialog, which) -> {
            Log.d(TAG, "Пользователь отменил выход из теста");
            dialog.dismiss();
        });

        android.app.AlertDialog dialog = builder.create();
        dialog.show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "TestActivity уничтожена");

        // Закрываем соединение с базой данных
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}

/**
 * Модель данных для теста
 */
class Test {
    private String testId;
    private String title;
    private List<TestQuestion> questions;
    private int minScore;

    // Конструкторы
    public Test() {
        questions = new ArrayList<>();
    }

    // Getters and setters
    public String getTestId() { return testId; }
    public void setTestId(String testId) { this.testId = testId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public List<TestQuestion> getQuestions() { return questions; }
    public void setQuestions(List<TestQuestion> questions) { this.questions = questions; }

    public int getMinScore() { return minScore; }
    public void setMinScore(int minScore) { this.minScore = minScore; }
}

/**
 * Модель данных для вопроса теста
 */
class TestQuestion {
    private int id;
    private String text;
    private List<Answer> answers;
    private int correctAnswerId;

    // Вложенный класс для ответа
    public static class Answer {
        private int id;
        private String text;

        public Answer(int id, String text) {
            this.id = id;
            this.text = text;
        }

        public int getId() { return id; }
        public String getText() { return text; }
    }

    // Конструкторы
    public TestQuestion() {
        answers = new ArrayList<>();
    }

    // Методы для работы с ответами
    public void addAnswer(int id, String text) {
        answers.add(new Answer(id, text));
    }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public List<Answer> getAnswers() { return answers; }
    public void setAnswers(List<Answer> answers) { this.answers = answers; }

    public int getCorrectAnswerId() { return correctAnswerId; }
    public void setCorrectAnswerId(int correctAnswerId) { this.correctAnswerId = correctAnswerId; }
}
