package com.example.kr;

import android.app.Application;
import android.content.Context;
import android.util.Log;
import com.example.kr.database.DatabaseHelper;
import com.example.kr.utils.SessionManager;

public class CodeCraftApplication extends Application {

    private static final String TAG = "CodeCraftApplication";
    private static CodeCraftApplication instance;
    private DatabaseHelper databaseHelper;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;

        Log.d(TAG, "Приложение CodeCraft запущено");

        // Инициализируем базу данных
        initDatabase();

        // Инициализируем другие компоненты
        initComponents();
    }

    /**
     * Инициализация базы данных
     */
    private void initDatabase() {
        databaseHelper = new DatabaseHelper(this);
        Log.d(TAG, "База данных инициализирована");
    }

    /**
     * Инициализация других компонентов приложения
     */
    private void initComponents() {
        // Можно инициализировать здесь:
        // - Кэш изображений
        // - Аналитику
        // - Настройки по умолчанию
        // и т.д.
    }

    /**
     * Получение экземпляра приложения
     */
    public static CodeCraftApplication getInstance() {
        return instance;
    }

    /**
     * Получение контекста приложения
     */
    public static Context getAppContext() {
        return instance.getApplicationContext();
    }

    /**
     * Получение помощника базы данных
     */
    public DatabaseHelper getDatabaseHelper() {
        return databaseHelper;
    }

    @Override
    public void onTerminate() {
        super.onTerminate();
        Log.d(TAG, "Приложение CodeCraft завершено");

        // Закрываем соединение с базой данных
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
