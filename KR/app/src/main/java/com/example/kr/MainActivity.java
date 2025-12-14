package com.example.kr;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kr.models.Lesson;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvSection1, rvSection2, rvSection3, rvFinal;
    private Button btnProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnProfile = findViewById(R.id.btnProfile);

        rvSection1 = findViewById(R.id.rvSection1);
        rvSection2 = findViewById(R.id.rvSection2);
        rvSection3 = findViewById(R.id.rvSection3);
        rvFinal   = findViewById(R.id.rvFinalSection);

        setupRecycler(rvSection1, getSection1());
        setupRecycler(rvSection2, getSection2());
        setupRecycler(rvSection3, getSection3());
        setupRecycler(rvFinal,   getFinalSection());

        btnProfile.setOnClickListener(v ->
                startActivity(new Intent(this, PersonalAccountActivity.class))
        );
    }

    private void setupRecycler(RecyclerView rv, List<Lesson> lessons) {
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(new LessonAdapter(this, lessons));
        rv.setNestedScrollingEnabled(false);
    }

    // ====== ЛОКАЛЬНЫЕ ДАННЫЕ ======

    private List<Lesson> getSection1() {
        List<Lesson> list = new ArrayList<>();
        list.add(new Lesson(1, "Что такое программирование"));
        list.add(new Lesson(2, "Первая программа"));
        return list;
    }

    private List<Lesson> getSection2() {
        List<Lesson> list = new ArrayList<>();
        list.add(new Lesson(3, "Переменные"));
        list.add(new Lesson(4, "Типы данных"));
        return list;
    }

    private List<Lesson> getSection3() {
        List<Lesson> list = new ArrayList<>();
        list.add(new Lesson(5, "Условия"));
        list.add(new Lesson(6, "Циклы"));
        return list;
    }

    private List<Lesson> getFinalSection() {
        List<Lesson> list = new ArrayList<>();
        list.add(new Lesson(7, "Итоговый тест"));
        return list;
    }
}
