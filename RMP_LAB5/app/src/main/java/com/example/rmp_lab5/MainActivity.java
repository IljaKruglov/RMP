package com.example.insertionsort;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    static {
        System.loadLibrary("insertionsort");
    }

    // Объявление нативных методов
    public native int[] generateNativeArray(int n);
    public native int[] sortNativeArray(int[] array, int n);

    private EditText editTextN;
    private Button buttonSort;
    private TextView textViewOriginal;
    private TextView textViewSorted;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupButtonListener();
    }

    private void initViews() {
        editTextN = findViewById(R.id.editTextN);
        buttonSort = findViewById(R.id.buttonSort);
        textViewOriginal = findViewById(R.id.textViewOriginal);
        textViewSorted = findViewById(R.id.textViewSorted);
    }

    private void setupButtonListener() {
        buttonSort.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleSortButtonClick();
            }
        });
    }

    private void handleSortButtonClick() {
        String input = editTextN.getText().toString().trim();

        if (input.isEmpty()) {
            showToast("Пожалуйста, введите число N");
            return;
        }

        try {
            int n = Integer.parseInt(input);

            if (n <= 0) {
                showToast("Число N должно быть положительным");
                return;
            }

            if (n > 1000) {
                showToast("Число N не должно превышать 1000");
                return;
            }

            processArraySorting(n);

        } catch (NumberFormatException e) {
            showToast("Некорректный формат числа");
        } catch (Exception e) {
            showToast("Ошибка: " + e.getMessage());
        }
    }

    private void processArraySorting(int n) {
        // Генерация массива
        int[] originalArray = generateNativeArray(n);

        // Отображение исходного массива
        displayArray(textViewOriginal, originalArray, getString(R.string.original_array));

        // Сортировка массива
        int[] sortedArray = sortNativeArray(originalArray, n);

        // Отображение отсортированного массива
        displayArray(textViewSorted, sortedArray, getString(R.string.sorted_array));
    }

    private void displayArray(TextView textView, int[] array, String title) {
        StringBuilder sb = new StringBuilder();
        sb.append(title).append("\n");

        int displayLimit = Math.min(array.length, 50);
        for (int i = 0; i < displayLimit; i++) {
            sb.append(array[i]);
            if (i < displayLimit - 1) {
                sb.append(", ");
            }
            if ((i + 1) % 10 == 0) {
                sb.append("\n");
            }
        }

        if (array.length > displayLimit) {
            sb.append("\n... и еще ").append(array.length - displayLimit).append(" элементов");
        }

        textView.setText(sb.toString());
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}