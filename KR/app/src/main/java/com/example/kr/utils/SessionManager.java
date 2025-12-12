package com.example.kr.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.kr.models.User;
import com.google.gson.Gson;

public class SessionManager {
    private static final String PREF_NAME = "app_session";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER = "user";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_EMAIL = "USER_EMAIL";
    private static final String KEY_PASSWORD = "USER_PASSWORD";

    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private Gson gson = new Gson();

    public SessionManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void createLoginSession(User user, String token) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_USER, gson.toJson(user));
        if (token != null) editor.putString(KEY_TOKEN, token);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public User getUser() {
        String json = pref.getString(KEY_USER, null);
        if (json == null) return null;
        return gson.fromJson(json, User.class);
    }

    public String getToken() { return pref.getString(KEY_TOKEN, null); }

    public void logout() { editor.clear(); editor.apply(); }

    public void saveUserCredentials(String email, String password) {
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_PASSWORD, password);
        editor.apply();
    }

    public String getSavedEmail() { return pref.getString(KEY_EMAIL, null); }
    public String getSavedPassword() { return pref.getString(KEY_PASSWORD, null); }
}
