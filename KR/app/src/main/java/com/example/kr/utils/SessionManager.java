package com.example.kr.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.kr.models.User;

public class SessionManager {

    // Имя файла SharedPreferences
    private static final String PREF_NAME = "CodeCraftPref";

    // Ключи для хранения данных
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_FIRST_NAME = "firstName";
    private static final String KEY_LAST_NAME = "lastName";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_AVATAR = "avatar";

    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private Context context;

    public SessionManager(Context context) {
        this.context = context;
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    /**
     * Создание сессии пользователя
     */
    public void createLoginSession(User user) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putInt(KEY_USER_ID, user.getId());
        editor.putString(KEY_FIRST_NAME, user.getFirstName());
        editor.putString(KEY_LAST_NAME, user.getLastName());
        editor.putString(KEY_EMAIL, user.getEmail());
        editor.putString(KEY_AVATAR, user.getAvatar());
        editor.apply();
    }

    /**
     * Проверка, авторизован ли пользователь
     */
    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    /**
     * Получение данных пользователя
     */
    public User getUserDetails() {
        if (!isLoggedIn()) {
            return null;
        }

        User user = new User();
        user.setId(pref.getInt(KEY_USER_ID, -1));
        user.setFirstName(pref.getString(KEY_FIRST_NAME, ""));
        user.setLastName(pref.getString(KEY_LAST_NAME, ""));
        user.setEmail(pref.getString(KEY_EMAIL, ""));
        user.setAvatar(pref.getString(KEY_AVATAR, ""));

        return user;
    }

    /**
     * Получение ID пользователя
     */
    public int getUserId() {
        return pref.getInt(KEY_USER_ID, -1);
    }

    /**
     * Получение email пользователя
     */
    public String getUserEmail() {
        return pref.getString(KEY_EMAIL, "");
    }

    /**
     * Получение имени пользователя
     */
    public String getUserName() {
        String firstName = pref.getString(KEY_FIRST_NAME, "");
        String lastName = pref.getString(KEY_LAST_NAME, "");

        if (firstName.isEmpty() && lastName.isEmpty()) {
            return "";
        }
        return firstName + " " + lastName;
    }

    /**
     * Обновление данных пользователя
     */
    public void updateUserData(User user) {
        editor.putString(KEY_FIRST_NAME, user.getFirstName());
        editor.putString(KEY_LAST_NAME, user.getLastName());
        editor.putString(KEY_EMAIL, user.getEmail());
        editor.putString(KEY_AVATAR, user.getAvatar());
        editor.apply();
    }

    /**
     * Обновление аватара
     */
    public void updateAvatar(String avatarUrl) {
        editor.putString(KEY_AVATAR, avatarUrl);
        editor.apply();
    }

    /**
     * Выход пользователя (очистка сессии)
     */
    public void logoutUser() {
        editor.clear();
        editor.apply();
    }

    /**
     * Проверка, первый ли это запуск приложения
     */
    public boolean isFirstLaunch() {
        return pref.getBoolean("first_launch", true);
    }

    /**
     * Установка флага первого запуска
     */
    public void setFirstLaunch(boolean isFirst) {
        editor.putBoolean("first_launch", isFirst);
        editor.apply();
    }
}