package com.example.kr;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.kr.api.ApiClient;
import com.example.kr.api.ApiService;
import com.example.kr.models.UpdateProfileRequest;
import com.example.kr.models.UpdateProfileResponse;
import com.example.kr.utils.SessionManager;
import com.squareup.picasso.Picasso;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import de.hdodenhof.circleimageview.CircleImageView;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.example.kr.models.User;

public class PersonalAccountActivity extends AppCompatActivity {

    // Объявляем переменные для компонентов
    private CircleImageView ivAvatar;
    private ImageButton btnBack, btnChangeAvatar;
    private Button btnEdit, btnSave, btnCancel, btnLogout;
    private EditText etFirstName, etLastName, etEmail;
    private ProgressBar progressBar;
    private TextView tvError, tvAvatarHint;

    // Переменные для управления состоянием
    private SessionManager sessionManager;
    private boolean isEditMode = false;
    private String originalFirstName, originalLastName, originalEmail;
    private Bitmap selectedAvatar = null;

    // Константы для выбора изображения
    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int MAX_IMAGE_SIZE = 20 * 1024 * 1024; // 20MB
    private static final String TAG = "PersonalAccountActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_personal_account);

        Log.d(TAG, "Создание PersonalAccountActivity");

        // Инициализируем менеджер сессии
        sessionManager = new SessionManager(this);

        // Проверяем авторизацию
        if (!sessionManager.isLoggedIn()) {
            Log.w(TAG, "Пользователь не авторизован, перенаправляем на LoginActivity");
            redirectToLogin();
            return;
        }

        // Инициализируем все View элементы
        initViews();

        // Настраиваем слушатели событий
        setupListeners();

        // Загружаем данные пользователя
        loadUserData();
    }

    private void loadUserData() {
        Log.d(TAG, "Загрузка данных пользователя");

        // Получаем объект User из SessionManager
        User user = sessionManager.getUserDetails();

        if (user == null) {
            Log.e(TAG, "Данные пользователя не найдены");
            return;
        }

        // Сохраняем оригинальные значения для возможности отмены изменений
        originalFirstName = user.getFirstName();
        originalLastName = user.getLastName();
        originalEmail = user.getEmail();

        // Устанавливаем значения в поля формы
        etFirstName.setText(user.getFirstName());
        etLastName.setText(user.getLastName() != null ? user.getLastName() : "");
        etEmail.setText(user.getEmail());

        // Загружаем аватар
        loadUserAvatar(user.getAvatar());

        Log.d(TAG, "Данные пользователя загружены: " + user.getFirstName() + " " + user.getLastName() + " (" + user.getEmail() + ")");
    }

    /**
     * Инициализация всех View компонентов
     */
    private void initViews() {
        Log.d(TAG, "Инициализация View компонентов");

        // Навигационные кнопки
        btnBack = findViewById(R.id.btnBack);

        // Аватар и управление им
        ivAvatar = findViewById(R.id.ivAvatar);
        btnChangeAvatar = findViewById(R.id.btnChangeAvatar);
        tvAvatarHint = findViewById(R.id.tvAvatarHint);

        // Поля формы
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etEmail = findViewById(R.id.etEmail);

        // Кнопки действий
        btnEdit = findViewById(R.id.btnEdit);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        btnLogout = findViewById(R.id.btnLogout);

        // Индикаторы состояния
        progressBar = findViewById(R.id.progressBar);
        tvError = findViewById(R.id.tvError);

        // Изначально скрываем кнопки сохранения и отмены
        btnSave.setVisibility(View.GONE);
        btnCancel.setVisibility(View.GONE);
    }

    /**
     * Настройка слушателей событий
     */
    private void setupListeners() {
        Log.d(TAG, "Настройка слушателей событий");

        // Кнопка "Назад" - возврат на главную страницу
        btnBack.setOnClickListener(v -> {
            Log.d(TAG, "Нажата кнопка Назад");
            finish();
        });

        // Кнопка "Редактировать профиль"
        btnEdit.setOnClickListener(v -> {
            Log.d(TAG, "Нажата кнопка Редактировать профиль");
            enableEditMode();
        });

        // Кнопка "Сохранить изменения"
        btnSave.setOnClickListener(v -> {
            Log.d(TAG, "Нажата кнопка Сохранить изменения");
            saveProfileChanges();
        });

        // Кнопка "Отмена"
        btnCancel.setOnClickListener(v -> {
            Log.d(TAG, "Нажата кнопка Отмена");
            cancelEditMode();
        });

        // Кнопка "Выйти из аккаунта"
        btnLogout.setOnClickListener(v -> {
            Log.d(TAG, "Нажата кнопка Выйти из аккаунта");
            showLogoutConfirmationDialog();
        });

        // Кнопка изменения аватара
        btnChangeAvatar.setOnClickListener(v -> {
            Log.d(TAG, "Нажата кнопка Изменить аватар");
            if (isEditMode) {
                openImagePicker();
            } else {
                Toast.makeText(this, "Сначала войдите в режим редактирования", Toast.LENGTH_SHORT).show();
            }
        });

        // Клик по самому аватару
        ivAvatar.setOnClickListener(v -> {
            Log.d(TAG, "Нажатие на аватар");
            if (isEditMode) {
                openImagePicker();
            } else {
                Toast.makeText(this, "Сначала войдите в режим редактирования", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Загрузка данных пользователя из SessionManager
     */
    private void loadUserAvatar(String avatarUrl) {
        Log.d(TAG, "Загрузка аватара пользователя: " + avatarUrl);

        if (avatarUrl != null && !avatarUrl.isEmpty()) {
            try {
                // Если есть URL аватара, загружаем его
                // Picasso.get().load(avatarUrl).placeholder(R.drawable.ic_person).into(ivAvatar);

                // Временно используем заглушку
                // TODO: В реальном приложении замените на загрузку через Picasso
                ivAvatar.setImageResource(R.drawable.ic_person_placeholder);
                tvAvatarHint.setVisibility(View.GONE);
            } catch (Exception e) {
                Log.e(TAG, "Ошибка загрузки аватара", e);
                tvAvatarHint.setVisibility(View.VISIBLE);
            }
        } else {
            // Если аватара нет, используем стандартную иконку
            ivAvatar.setImageResource(R.drawable.ic_person_placeholder);
            tvAvatarHint.setVisibility(View.VISIBLE);
            tvAvatarHint.setText("Нажмите для загрузки фото");
        }
    }

    /**
     * Включение режима редактирования
     */
    private void enableEditMode() {
        Log.d(TAG, "Включение режима редактирования");

        isEditMode = true;

        // Активируем поля для редактирования
        etFirstName.setEnabled(true);
        etLastName.setEnabled(true);
        etEmail.setEnabled(true);

        // Показываем кнопки сохранения и отмены
        btnEdit.setVisibility(View.GONE);
        btnSave.setVisibility(View.VISIBLE);
        btnCancel.setVisibility(View.VISIBLE);

        // Показываем подсказку для аватара
        tvAvatarHint.setVisibility(View.VISIBLE);
        tvAvatarHint.setText("Нажмите для загрузки нового фото");

        // Меняем цвет границы аватара для индикации режима редактирования
        ivAvatar.setBorderColor(getResources().getColor(R.color.success));

        Log.d(TAG, "Режим редактирования включен");
    }

    /**
     * Отключение режима редактирования
     */
    private void disableEditMode() {
        Log.d(TAG, "Отключение режима редактирования");

        isEditMode = false;

        // Деактивируем поля
        etFirstName.setEnabled(false);
        etLastName.setEnabled(false);
        etEmail.setEnabled(false);

        // Показываем кнопку редактирования, скрываем сохранение и отмену
        btnEdit.setVisibility(View.VISIBLE);
        btnSave.setVisibility(View.GONE);
        btnCancel.setVisibility(View.GONE);

        // Возвращаем стандартную подсказку для аватара
        tvAvatarHint.setVisibility(View.VISIBLE);
        tvAvatarHint.setText("Нажмите для загрузки");

        // Возвращаем стандартный цвет границы аватара
        ivAvatar.setBorderColor(getResources().getColor(R.color.primary));

        Log.d(TAG, "Режим редактирования отключен");
    }

    /**
     * Отмена изменений и выход из режима редактирования
     */
    private void cancelEditMode() {
        Log.d(TAG, "Отмена изменений");

        // Восстанавливаем оригинальные значения
        etFirstName.setText(originalFirstName);
        etLastName.setText(originalLastName);
        etEmail.setText(originalEmail);

        // Сбрасываем выбранный аватар
        selectedAvatar = null;

        // Загружаем оригинальный аватар из SessionManager
        User user = sessionManager.getUserDetails();
        if (user != null) {
            loadUserAvatar(user.getAvatar()); // Передаем параметр
        } else {
            loadUserAvatar(""); // Пустая строка, если пользователь не найден
        }

        // Отключаем режим редактирования
        disableEditMode();

        // Скрываем сообщение об ошибке
        tvError.setVisibility(View.GONE);

        Log.d(TAG, "Изменения отменены, восстановлены оригинальные значения");
    }

    /**
     * Сохранение изменений профиля
     */
    private void saveProfileChanges() {
        Log.d(TAG, "Сохранение изменений профиля");

        // Получаем новые значения из полей формы
        String newFirstName = etFirstName.getText().toString().trim();
        String newLastName = etLastName.getText().toString().trim();
        String newEmail = etEmail.getText().toString().trim();

        // Валидация данных
        if (newFirstName.isEmpty()) {
            showError("Имя не может быть пустым");
            return;
        }

        if (newEmail.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(newEmail).matches()) {
            showError("Введите корректный email");
            return;
        }

        // Показываем индикатор загрузки
        showLoading(true);

        // Создаем объект User с обновленными данными
        User updatedUser = new User();
        updatedUser.setId(sessionManager.getUserId());
        updatedUser.setFirstName(newFirstName);
        updatedUser.setLastName(newLastName);
        updatedUser.setEmail(newEmail);

        // Сохраняем текущий аватар
        User currentUser = sessionManager.getUserDetails();
        if (currentUser != null && currentUser.getAvatar() != null) {
            updatedUser.setAvatar(currentUser.getAvatar());
        }

        // Обновляем данные в SessionManager
        sessionManager.updateUserData(updatedUser); // Используйте этот метод вместо createLoginSession

        // Обновляем оригинальные значения
        originalFirstName = newFirstName;
        originalLastName = newLastName;
        originalEmail = newEmail;

        // Отправляем данные на сервер
        updateProfileOnServer(newFirstName, newLastName, newEmail);

        // Если выбран новый аватар, загружаем его
        if (selectedAvatar != null) {
            uploadAvatarToServer(selectedAvatar);
        }

        Log.d(TAG, "Данные профиля подготовлены для сохранения");
    }

    /**
     * Обновление профиля на сервере
     */
    private void updateProfileOnServer(String firstName, String lastName, String email) {
        Log.d(TAG, "Отправка обновлений профиля на сервер");

        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        UpdateProfileRequest request = new UpdateProfileRequest(
                sessionManager.getUserId(),
                firstName,
                lastName,
                email
        );

        apiService.updateProfile(request).enqueue(new Callback<UpdateProfileResponse>() {
            @Override
            public void onResponse(Call<UpdateProfileResponse> call, Response<UpdateProfileResponse> response) {
                showLoading(false);

                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isSuccess()) {
                        Log.d(TAG, "Профиль успешно обновлен на сервере");

                        // Отключаем режим редактирования
                        disableEditMode();

                        // Показываем сообщение об успехе
                        Toast.makeText(PersonalAccountActivity.this,
                                "Профиль успешно обновлен", Toast.LENGTH_SHORT).show();
                    } else {
                        showError(response.body().getMessage());
                        Log.e(TAG, "Ошибка при обновлении профиля: " + response.body().getMessage());
                    }
                } else {
                    showError("Ошибка сервера");
                    Log.e(TAG, "Ошибка сервера при обновлении профиля");
                }
            }

            @Override
            public void onFailure(Call<UpdateProfileResponse> call, Throwable t) {
                showLoading(false);
                showError("Проверьте подключение к интернету");
                Log.e(TAG, "Ошибка сети при обновлении профиля", t);
            }
        });
    }

    /**
     * Загрузка аватара на сервер
     */
    private void uploadAvatarToServer(Bitmap avatarBitmap) {
        Log.d(TAG, "Загрузка аватара на сервер");

        // Конвертируем Bitmap в byte array
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        avatarBitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream);
        byte[] imageBytes = byteArrayOutputStream.toByteArray();

        // Создаем RequestBody для изображения
        RequestBody requestFile = RequestBody.create(MediaType.parse("image/jpeg"), imageBytes);
        MultipartBody.Part imagePart = MultipartBody.Part.createFormData(
                "avatar",
                "avatar.jpg",
                requestFile
        );

        // RequestBody для user_id
        RequestBody userIdBody = RequestBody.create(
                MediaType.parse("text/plain"),
                String.valueOf(sessionManager.getUserId())
        );

        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        apiService.uploadAvatar(userIdBody, imagePart).enqueue(new Callback<UpdateProfileResponse>() {
            @Override
            public void onResponse(Call<UpdateProfileResponse> call, Response<UpdateProfileResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Log.d(TAG, "Аватар успешно загружен на сервер");
                    Toast.makeText(PersonalAccountActivity.this,
                            "Аватар обновлен", Toast.LENGTH_SHORT).show();
                } else {
                    Log.e(TAG, "Ошибка при загрузке аватара");
                }
            }

            @Override
            public void onFailure(Call<UpdateProfileResponse> call, Throwable t) {
                Log.e(TAG, "Ошибка сети при загрузке аватара", t);
            }
        });
    }

    /**
     * Открытие диалога выбора изображения
     */
    private void openImagePicker() {
        Log.d(TAG, "Открытие диалога выбора изображения");

        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Выберите изображение"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Log.d(TAG, "Изображение выбрано пользователем");

            Uri imageUri = data.getData();

            try {
                // Получаем Bitmap из Uri
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);

                // Проверяем размер изображения
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream);
                byte[] byteArray = stream.toByteArray();

                if (byteArray.length > MAX_IMAGE_SIZE) {
                    Toast.makeText(this, "Изображение слишком большое (макс. 20MB)", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Сохраняем выбранное изображение
                selectedAvatar = bitmap;

                // Устанавливаем аватар в ImageView
                ivAvatar.setImageBitmap(bitmap);

                // Скрываем подсказку
                tvAvatarHint.setVisibility(View.GONE);

                Log.d(TAG, "Изображение установлено как аватар, размер: " + byteArray.length + " байт");

            } catch (IOException e) {
                Log.e(TAG, "Ошибка при загрузке изображения", e);
                Toast.makeText(this, "Ошибка при загрузке изображения", Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * Показ диалога подтверждения выхода
     */
    private void showLogoutConfirmationDialog() {
        Log.d(TAG, "Показ диалога подтверждения выхода");

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Выход из аккаунта");
        builder.setMessage("Вы уверены, что хотите выйти из аккаунта?");

        builder.setPositiveButton("Выйти", (dialog, which) -> {
            Log.d(TAG, "Пользователь подтвердил выход из аккаунта");
            logoutUser();
        });

        builder.setNegativeButton("Отмена", (dialog, which) -> {
            Log.d(TAG, "Пользователь отменил выход из аккаунта");
            dialog.dismiss();
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    /**
     * Выход пользователя из системы
     */
    private void logoutUser() {
        Log.d(TAG, "Выход пользователя из системы");

        // Очищаем сессию
        sessionManager.logoutUser(); // Изменено: logoutUser() вместо logout()

        // Перенаправляем на экран входа
        redirectToLogin();
    }

    /**
     * Перенаправление на экран входа
     */
    private void redirectToLogin() {
        Log.d(TAG, "Перенаправление на LoginActivity");

        Intent intent = new Intent(PersonalAccountActivity.this, LoginActivity.class);

        // Очищаем стек активностей, чтобы нельзя было вернуться назад
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);

        startActivity(intent);
        finish();
    }

    /**
     * Показать/скрыть индикатор загрузки
     */
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnSave.setEnabled(!show);
        btnCancel.setEnabled(!show);
        btnLogout.setEnabled(!show);

        if (show) {
            btnSave.setText("");
        } else {
            btnSave.setText("Сохранить изменения");
        }
    }

    /**
     * Показать сообщение об ошибке
     */
    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "PersonalAccountActivity уничтожена");
    }
}
