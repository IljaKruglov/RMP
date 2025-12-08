package com.example.kr;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.kr.models.User;
import com.example.kr.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {

    // Объявляем переменные для компонентов
    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegister, tvError;
    private ProgressBar progressBar;
    private SessionManager sessionManager;

    // Тег для логирования
    private static final String TAG = "LoginActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Проверяем, авторизован ли пользователь
        sessionManager = new SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            // Если уже авторизован, переходим на главную страницу
            navigateToMainActivity();
            return;
        }

        // Инициализируем View элементы
        initViews();

        // Настраиваем слушатели событий
        setupListeners();
    }

    /**
     * Инициализация всех View компонентов
     */
    private void initViews() {
        Log.d(TAG, "Инициализация View компонентов");

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        tvError = findViewById(R.id.tvError);
        progressBar = findViewById(R.id.progressBar);
    }

    /**
     * Настройка слушателей событий
     */
    private void setupListeners() {
        Log.d(TAG, "Настройка слушателей событий");

        // Обработчик нажатия на кнопку "Войти"
        btnLogin.setOnClickListener(v -> {
            Log.d(TAG, "Нажата кнопка Войти");
            attemptLogin();
        });

        // Обработчик нажатия на ссылку "Зарегистрироваться"
        tvRegister.setOnClickListener(v -> {
            Log.d(TAG, "Нажата ссылка Зарегистрироваться");
            // Пока просто переходим на главную страницу
            // В будущем можно добавить RegistrationActivity
            navigateToMainActivity();
        });
    }

    /**
     * Попытка входа в систему
     */
    private void attemptLogin() {
        Log.d(TAG, "Попытка входа в систему");

        // Сбрасываем ошибки
        tvError.setVisibility(View.GONE);

        // Получаем данные из полей ввода
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Проверяем валидность данных
        if (TextUtils.isEmpty(email)) {
            showError("Введите email");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            showError("Введите пароль");
            return;
        }

        if (!isEmailValid(email)) {
            showError("Введите корректный email");
            return;
        }

        if (password.length() < 6) {
            showError("Пароль должен содержать минимум 6 символов");
            return;
        }

        // Показываем индикатор загрузки
        showProgress(true);

        // Имитация асинхронного запроса к серверу
        // В реальном приложении здесь был бы API вызов
        simulateLoginRequest(email, password);
    }

    /**
     * Проверка валидности email
     */
    private boolean isEmailValid(String email) {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    /**
     * Имитация запроса на сервер для входа
     */
    private void simulateLoginRequest(final String email, final String password) {
        Log.d(TAG, "Имитация запроса на вход для email: " + email);

        // Имитируем задержку сети
        etEmail.postDelayed(() -> {
            // Тестовые данные для входа
            if (email.equals("test@example.com") && password.equals("123456")) {
                // Успешный вход
                handleLoginSuccess(email);
            } else {
                // Неправильные данные
                handleLoginFailure("Неверный email или пароль");
            }
        }, 1500);
    }

    /**
     * Обработка успешного входа
     */
    private void handleLoginSuccess(String email) {
        Log.d(TAG, "Успешный вход для email: " + email);

        // Скрываем индикатор загрузки
        showProgress(false);

        // Создаем тестового пользователя
        User user = new User();
        user.setId(1);
        user.setFirstName("Тестовый");
        user.setLastName("Пользователь");
        user.setEmail(email);
        user.setAvatar(null);

        // Сохраняем сессию
        sessionManager.createLoginSession(user);

        // Показываем сообщение об успехе
        Toast.makeText(this, "Добро пожаловать!", Toast.LENGTH_SHORT).show();

        // Переходим на главную страницу
        navigateToMainActivity();
    }

    /**
     * Обработка неудачного входа
     */
    private void handleLoginFailure(String errorMessage) {
        Log.d(TAG, "Ошибка входа: " + errorMessage);

        // Скрываем индикатор загрузки
        showProgress(false);

        // Показываем ошибку
        showError(errorMessage);
    }

    /**
     * Показать/скрыть индикатор загрузки
     */
    private void showProgress(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!show);
        btnLogin.setAlpha(show ? 0.5f : 1.0f);
        tvRegister.setEnabled(!show);
        tvRegister.setAlpha(show ? 0.5f : 1.0f);
    }

    /**
     * Показать сообщение об ошибке
     */
    private void showError(String errorMessage) {
        tvError.setText(errorMessage);
        tvError.setVisibility(View.VISIBLE);
    }

    /**
     * Переход на главную страницу
     */
    private void navigateToMainActivity() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "LoginActivity onDestroy");
    }
}