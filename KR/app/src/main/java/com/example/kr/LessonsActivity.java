package com.example.kr;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kr.models.LessonItem;
import android.util.Log;
import java.util.ArrayList;
import java.util.List;

public class LessonsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle b) {
        Log.e("LESSONS_ACTIVITY", "LessonsActivity started");

        super.onCreate(b);
        setContentView(R.layout.activity_lessons);

        RecyclerView rv = findViewById(R.id.recyclerLessons);
        rv.setLayoutManager(new LinearLayoutManager(this));

        List<LessonItem> list = new ArrayList<>();

        // 🔥 ВАЖНО: ПОЛНЫЙ ПУТЬ
        list.add(new LessonItem(
                1,
                "Введение",
                "lessons/lesson1.json"
        ));

        rv.setAdapter(new LessonAdapter(this, list));
    }
}
