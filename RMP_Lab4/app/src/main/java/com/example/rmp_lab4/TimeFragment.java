package com.example.rmp_lab4;

import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import android.util.Log;

public class TimeFragment extends Fragment {

    private static final String TAG = "TimeFragment";
    private TextView tvUtcTime, tvOffsetTime;
    private Button btnSettings;
    private Handler timeHandler;
    private Runnable timeRunnable;

    private int offsetHours = 0;
    private int offsetMinutes = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_time, container, false);

        Log.i(TAG, "TimeFragment created");

        tvUtcTime = view.findViewById(R.id.utc_time);
        tvOffsetTime = view.findViewById(R.id.offset_time);
        btnSettings = view.findViewById(R.id.btn_settings);

        // Загрузка сохраненных настроек
        loadSettings();

        btnSettings.setOnClickListener(v -> openSettings());

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        startTimeUpdates();
        loadSettings();
    }

    @Override
    public void onPause() {
        super.onPause();
        stopTimeUpdates();
    }

    private void startTimeUpdates() {
        timeHandler = new Handler();
        timeRunnable = new Runnable() {
            @Override
            public void run() {
                updateTime();
                timeHandler.postDelayed(this, 1000);
            }
        };
        timeHandler.post(timeRunnable);
    }

    private void stopTimeUpdates() {
        if (timeHandler != null && timeRunnable != null) {
            timeHandler.removeCallbacks(timeRunnable);
        }
    }

    private void updateTime() {
        try {
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
            Date now = new Date();

            String utcTime = timeFormat.format(now);
            tvUtcTime.setText(getString(R.string.utc_time, utcTime));

            // Расчет времени со смещением
            long offsetMillis = (offsetHours * 3600L + offsetMinutes * 60L) * 1000;
            Date offsetTime = new Date(now.getTime() + offsetMillis);
            String offsetTimeStr = timeFormat.format(offsetTime);

            String offsetSign = offsetHours >= 0 ? "+" : "";
            String offsetFormat = String.format(Locale.getDefault(), "%s%d:%02d",
                    offsetSign, offsetHours, offsetMinutes);

            String resultText = String.format("%s %s",
                    getString(R.string.offset_time, offsetTimeStr),
                    offsetFormat);
            tvOffsetTime.setText(resultText);
        } catch (Exception e) {
            Log.e(TAG, "Error updating time: " + e.getMessage());
        }
    }

    private void openSettings() {
        try {
            Log.i(TAG, "Opening settings fragment");

            SettingsFragment settingsFragment = new SettingsFragment();
            Bundle args = new Bundle();
            args.putInt("offset_hours", offsetHours);
            args.putInt("offset_minutes", offsetMinutes);
            settingsFragment.setArguments(args);

            // Используем прямой вызов FragmentManager
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, settingsFragment)
                    .addToBackStack("settings")
                    .commit();

            Log.i(TAG, "Settings fragment transaction committed");
        } catch (Exception e) {
            Log.e(TAG, "Error opening settings: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadSettings() {
        try {
            android.content.SharedPreferences prefs =
                    requireActivity().getPreferences(android.content.Context.MODE_PRIVATE);
            offsetHours = prefs.getInt("offset_hours", 0);
            offsetMinutes = prefs.getInt("offset_minutes", 0);

            Log.d(TAG, "Loaded settings: " + offsetHours + "h " + offsetMinutes + "m");
        } catch (Exception e) {
            Log.e(TAG, "Error loading settings: " + e.getMessage());
        }
    }

    public void updateOffset(int hours, int minutes) {
        this.offsetHours = hours;
        this.offsetMinutes = minutes;
        updateTime();
    }
}