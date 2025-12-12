package com.example.kr;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.kr.models.User;
import com.example.kr.network.ApiClient;
import com.example.kr.network.ApiService;
import com.example.kr.network.responses.LoginResponse;
import com.example.kr.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {
    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegister, tvError;
    private ProgressBar progressBar;
    private SessionManager sessionManager;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        sessionManager = new SessionManager(this);
        apiService = ApiClient.getClient().create(ApiService.class);

        if (sessionManager.isLoggedIn()) {
            navigateToMainActivity();
            return;
        }

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        tvError = findViewById(R.id.tvError);
        progressBar = findViewById(R.id.progressBar);

        btnLogin.setOnClickListener(v -> attemptLogin());
        tvRegister.setOnClickListener(v -> startActivity(new Intent(LoginActivity.this, RegistrationActivity.class)));
    }

    private void attemptLogin() {
        tvError.setVisibility(View.GONE);
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (TextUtils.isEmpty(email)) { showError("Введите email"); return; }
        if (TextUtils.isEmpty(password)) { showError("Введите пароль"); return; }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) { showError("Введите корректный email"); return; }

        showProgress(true);

        Map<String,String> body = new HashMap<>();
        body.put("email", email);
        body.put("password", password);

        apiService.login(body).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                showProgress(false);
                if (!response.isSuccessful() || response.body() == null) {
                    showError("Ошибка сервера");
                    return;
                }
                LoginResponse res = response.body();
                if (res.status) {
                    User user = res.user;
                    sessionManager.createLoginSession(user, res.token);
                    sessionManager.saveUserCredentials(email, password);
                    Toast.makeText(LoginActivity.this, "Добро пожаловать, " + (user.getFirstName()!=null?user.getFirstName():""), Toast.LENGTH_SHORT).show();
                    navigateToMainActivity();
                } else {
                    showError(res.message != null ? res.message : "Неверный email или пароль");
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                showProgress(false);
                String savedEmail = sessionManager.getSavedEmail();
                String savedPassword = sessionManager.getSavedPassword();
                if (savedEmail != null && savedEmail.equals(email) && savedPassword != null && savedPassword.equals(password)) {
                    User user = new User();
                    user.setId(1);
                    user.setFirstName("Тестовый");
                    user.setLastName("Пользователь");
                    user.setEmail(email);
                    sessionManager.createLoginSession(user, null);
                    Toast.makeText(LoginActivity.this, "Вход (локально) успешен", Toast.LENGTH_SHORT).show();
                    navigateToMainActivity();
                    return;
                }
                showError("Ошибка сети: " + t.getMessage());
            }
        });
    }

    private void showProgress(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!show);
        btnLogin.setAlpha(show ? 0.5f : 1f);
        tvRegister.setEnabled(!show);
        tvRegister.setAlpha(show ? 0.5f : 1f);
    }

    private void showError(String text) {
        tvError.setText(text);
        tvError.setVisibility(View.VISIBLE);
    }

    private void navigateToMainActivity() {
        Intent i = new Intent(LoginActivity.this, MainActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(i);
        finish();
    }
}
