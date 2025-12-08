package com.example.kr;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Log;
import android.widget.Toast;

public class NetworkChangeReceiver extends BroadcastReceiver {

    private static final String TAG = "NetworkChangeReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        ConnectivityManager connectivityManager = (ConnectivityManager)
                context.getSystemService(Context.CONNECTIVITY_SERVICE);

        NetworkInfo activeNetwork = connectivityManager.getActiveNetworkInfo();
        boolean isConnected = activeNetwork != null && activeNetwork.isConnectedOrConnecting();

        Log.d(TAG, "Состояние сети изменилось: " + (isConnected ? "Подключено" : "Отключено"));

        // Можно показать уведомление или обновить UI
        if (!isConnected) {
            Log.w(TAG, "Интернет соединение потеряно");
            // Toast.makeText(context, "Интернет соединение потеряно", Toast.LENGTH_SHORT).show();
        } else {
            Log.i(TAG, "Интернет соединение восстановлено");
            // Можно запустить синхронизацию данных
            // startSyncService(context);
        }
    }

    /**
     * Запуск сервиса синхронизации
     */
    private void startSyncService(Context context) {
        // Intent syncIntent = new Intent(context, SyncService.class);
        // context.startService(syncIntent);
    }
}
