package com.example.kr;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kr.models.LessonItem;

import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private String email;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);

        email = getIntent().getStringExtra("email");

        // Личный кабинет - ПЕРЕДАЁМ EMAIL
        Button btnProfile = findViewById(R.id.btnProfile);
        btnProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, PersonalAccountActivity.class);
            intent.putExtra("email", email); // ВАЖНО: передаём email
            startActivity(intent);
        });

        setupAll();
    }

    @Override
    protected void onResume() {
        super.onResume();
        setupAll(); // 🔥 обновляем после возврата
    }

    // 🔥 ЛОВИМ ВОЗВРАТ ИЗ УРОКА
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100 && resultCode == RESULT_OK) {
            setupAll();
        }
    }

    private void setupAll() {
        setup(R.id.rvSection1, getSection1());
        setup(R.id.rvSection2, getSection2());
        setup(R.id.rvSection3, getSection3());
        setup(R.id.rvFinalSection, getFinal());
    }

    private void setup(int rvId, List<LessonItem> items) {
        RecyclerView rv = findViewById(rvId);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(new LessonAdapter(this, items, email));
    }

    // ===== ДАННЫЕ =====

    private List<LessonItem> getSection1() {
        return Arrays.asList(
                new LessonItem(1, "Введение", "lessons/section3/lesson1.json", false),
                new LessonItem(2, "Что такое программирование", "lessons/section3/lesson2.json", false),
                new LessonItem(3, "Структура программы", "lessons/section3/lesson3.json", false),
                new LessonItem(4, "Комментарии", "lessons/section3/lesson4.json", false),
                new LessonItem(5, "Переменные", "lessons/section3/lesson5.json", false),
                new LessonItem(6, "Операторы", "lessons/section3/lesson6.json", false),
                new LessonItem(101, "Тест: Раздел 1", "tests/test1.json", true)
        );
    }

    private List<LessonItem> getSection2() {
        return Arrays.asList(
            new LessonItem(7, "Ветвление", "lessons/section2/lesson1.json", false),
            new LessonItem(8, "Оператор switch", "lessons/section2/lesson2.json", false),
                new LessonItem(9, "Циклы while и for", "lessons/section2/lesson3.json", false),
            new LessonItem(102, "Тест: Раздел 2", "tests/test2.json", true)
        );
    }

    private List<LessonItem> getSection3() {
        return Arrays.asList(
            new LessonItem(10, "Массивы", "lessons/section3/lesson1.json", false),
            new LessonItem(11, "Перебор массива", "lessons/section3/lesson2.json", false),
                new LessonItem(12, "Многомерные массивы", "lessons/section3/lesson3.json", false),
                new LessonItem(13, "Динамическая память", "lessons/section3/lesson4.json", false),
                new LessonItem(14, "Указатели", "lessons/section3/lesson5.json", false),
                new LessonItem(15, "Функции", "lessons/section3/lesson6.json", false),
            new LessonItem(103, "Тест: Раздел 3", "tests/test3.json", true)
        );
    }

    private List<LessonItem> getFinal() {
        return Arrays.asList(
                new LessonItem(200, "Итоговый тест", "tests/final_test.json", true)
        );
    }
}