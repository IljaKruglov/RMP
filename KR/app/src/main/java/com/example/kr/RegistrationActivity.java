package com.example.kr;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.kr.models.User;
import com.example.kr.network.ApiClient;
import com.example.kr.network.ApiService;
import com.example.kr.network.responses.RegisterResponse;
import com.example.kr.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.HashMap;
import java.util.Map;

public class RegistrationActivity extends AppCompatActivity {

    private EditText etFirstName, etLastName, etEmail, etPassword, etPasswordRepeat;
    private Button btnRegister;
    private TextView tvLogin, tvError;
    private ProgressBar progressBar;
    private ApiService apiService;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        apiService = ApiClient.getClient().create(ApiService.class);
        sessionManager = new SessionManager(this);

        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etPasswordRepeat = findViewById(R.id.etPasswordRepeat);

        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);
        tvError = findViewById(R.id.tvError);
        progressBar = findViewById(R.id.progressBar);

        btnRegister.setOnClickListener(v -> attemptRegistration());
        tvLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegistrationActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void attemptRegistration() {
        tvError.setVisibility(TextUtils.isEmpty(tvError.getText()) ? TextView.GONE : TextView.GONE);

        String firstName = etFirstName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString();
        String passRepeat = etPasswordRepeat.getText().toString();

        if (TextUtils.isEmpty(firstName)) { showError("Введите имя"); return; }
        if (TextUtils.isEmpty(lastName)) { showError("Введите фамилию"); return; }
        if (TextUtils.isEmpty(email)) { showError("Введите email"); return; }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) { showError("Введите корректный email"); return; }
        if (pass.length() < 6) { showError("Пароль должен быть минимум 6 символов"); return; }
        if (!pass.equals(passRepeat)) { showError("Пароли не совпадают"); return; }

        showProgress(true);

        Map<String,String> body = new HashMap<>();
        body.put("first_name", firstName);
        body.put("last_name", lastName);
        body.put("email", email);
        body.put("password", pass);

        apiService.register(body).enqueue(new Callback<RegisterResponse>() {
            @Override
            public void onResponse(Call<RegisterResponse> call, Response<RegisterResponse> response) {
                showProgress(false);
                if (!response.isSuccessful() || response.body() == null) {
                    showError("Ошибка сервера при регистрации");
                    return;
                }
                RegisterResponse res = response.body();
                if (res.status) {
                    User user = res.user;
                    sessionManager.createLoginSession(user, res.token);
                    sessionManager.saveUserCredentials(email, pass);
                    Toast.makeText(RegistrationActivity.this, "Регистрация успешна", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(RegistrationActivity.this, MainActivity.class));
                    finish();
                } else {
                    showError(res.message != null ? res.message : "Ошибка регистрации");
                }
            }

            @Override
            public void onFailure(Call<RegisterResponse> call, Throwable t) {
                showProgress(false);
                sessionManager.saveUserCredentials(email, pass);
                User user = new User();
                user.setId(1);
                user.setFirstName(firstName);
                user.setLastName(lastName);
                user.setEmail(email);
                sessionManager.createLoginSession(user, null);
                Toast.makeText(RegistrationActivity.this, "Регистрация (локально) сохранена", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(RegistrationActivity.this, MainActivity.class));
                finish();
            }
        });
    }

    private void showProgress(boolean show) {
        progressBar.setVisibility(show ? ProgressBar.VISIBLE : ProgressBar.GONE);
        btnRegister.setEnabled(!show);
        btnRegister.setAlpha(show ? 0.5f : 1f);
        tvLogin.setEnabled(!show);
        tvLogin.setAlpha(show ? 0.5f : 1f);
    }

    private void showError(String text) {
        tvError.setText(text);
        tvError.setVisibility(TextView.VISIBLE);
    }
}
