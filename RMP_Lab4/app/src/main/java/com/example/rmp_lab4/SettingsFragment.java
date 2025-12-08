package com.example.rmp_lab4;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.NumberPicker;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.util.Log;

public class SettingsFragment extends Fragment {

    private static final String TAG = "SettingsFragment";
    private NumberPicker npHours, npMinutes;
    private RadioGroup rgSign;
    private Button btnSave, btnCancel;
    private TextView tvOffsetPreview;

    private int currentHours = 0;
    private int currentMinutes = 0;
    private boolean isPositive = true;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        Log.i(TAG, "SettingsFragment created");

        npHours = view.findViewById(R.id.np_hours);
        npMinutes = view.findViewById(R.id.np_minutes);
        rgSign = view.findViewById(R.id.rg_sign);
        btnSave = view.findViewById(R.id.btn_save);
        btnCancel = view.findViewById(R.id.btn_cancel);
        tvOffsetPreview = view.findViewById(R.id.offset_preview);

        setupNumberPickers();
        loadCurrentSettings();
        setupButtonListeners();
        setupSignListener();

        return view;
    }

    private void setupNumberPickers() {
        // Часы: от 0 до 14 (только положительные значения)
        npHours.setMinValue(0);
        npHours.setMaxValue(14);
        npHours.setFormatter(value -> String.valueOf(value));

        // Минуты: от 0 до 59
        npMinutes.setMinValue(0);
        npMinutes.setMaxValue(59);
        npMinutes.setFormatter(value -> String.format("%02d", value));

        // Слушатели изменений
        NumberPicker.OnValueChangeListener valueChangeListener = (picker, oldVal, newVal) -> {
            updateOffsetPreview();
        };

        npHours.setOnValueChangedListener(valueChangeListener);
        npMinutes.setOnValueChangedListener(valueChangeListener);
    }

    private void setupSignListener() {
        rgSign.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb_plus) {
                isPositive = true;
            } else if (checkedId == R.id.rb_minus) {
                isPositive = false;
            }
            updateOffsetPreview();
        });
    }

    private void updateOffsetPreview() {
        int hours = npHours.getValue();
        int minutes = npMinutes.getValue();
        String sign = isPositive ? "+" : "-";

        String preview = String.format("Смещение: %s%d:%02d", sign, hours, minutes);
        tvOffsetPreview.setText(preview);
    }

    private void loadCurrentSettings() {
        try {
            if (getArguments() != null) {
                currentHours = getArguments().getInt("offset_hours", 0);
                currentMinutes = getArguments().getInt("offset_minutes", 0);
            }

            // Определяем знак и абсолютное значение
            if (currentHours < 0) {
                isPositive = false;
                currentHours = Math.abs(currentHours);
            } else {
                isPositive = true;
            }

            npHours.setValue(currentHours);
            npMinutes.setValue(currentMinutes);

            // Устанавливаем правильную радиокнопку
            if (isPositive) {
                rgSign.check(R.id.rb_plus);
            } else {
                rgSign.check(R.id.rb_minus);
            }

            updateOffsetPreview();

            Log.d(TAG, "Current settings loaded: " + (isPositive ? "+" : "-") + currentHours + "h " + currentMinutes + "m");
        } catch (Exception e) {
            Log.e(TAG, "Error loading current settings: " + e.getMessage());
        }
    }

    private void setupButtonListeners() {
        btnSave.setOnClickListener(v -> saveSettings());
        btnCancel.setOnClickListener(v -> cancelSettings());
    }

    private void saveSettings() {
        try {
            int hours = npHours.getValue();
            int minutes = npMinutes.getValue();

            // Применяем знак к часам
            int finalHours = isPositive ? hours : -hours;

            // Сохранение в SharedPreferences
            android.content.SharedPreferences prefs =
                    requireActivity().getPreferences(android.content.Context.MODE_PRIVATE);
            android.content.SharedPreferences.Editor editor = prefs.edit();
            editor.putInt("offset_hours", finalHours);
            editor.putInt("offset_minutes", minutes);
            editor.apply();

            Log.i(TAG, "Settings saved: " + (isPositive ? "+" : "-") + hours + "h " + minutes + "m");

            // Возврат к предыдущему фрагменту
            requireActivity().getSupportFragmentManager().popBackStack();
        } catch (Exception e) {
            Log.e(TAG, "Error saving settings: " + e.getMessage());
        }
    }

    private void cancelSettings() {
        Log.i(TAG, "Settings changes cancelled");
        requireActivity().getSupportFragmentManager().popBackStack();
    }
}