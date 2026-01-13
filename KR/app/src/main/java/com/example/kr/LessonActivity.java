package com.example.kr;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kr.models.Lesson;
import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;
import com.example.kr.models.Paragraph;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class LessonActivity extends AppCompatActivity {

    private int index = 0;
    private Lesson lesson;

    private TextView tvTitle, tvText;
    private MaterialButton btnNext, btnBack;

    private int lessonId;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lesson);

        tvTitle = findViewById(R.id.tvTitle);
        tvText  = findViewById(R.id.tvText);
        btnNext = findViewById(R.id.btnNext);
        btnBack = findViewById(R.id.btnBack);

        lessonId = getIntent().getIntExtra("lessonId", 0);
        email = getIntent().getStringExtra("email");

        lesson = loadLesson(getIntent().getStringExtra("file"));
        show();

        // 👉 КНОПКА "ДАЛЕЕ"
        btnNext.setOnClickListener(v -> {
            if (index < lesson.paragraphs.size() - 1) {
                index++;
                show();
            } else {
                new DatabaseHelper(this).completeLesson(email, lessonId);
                setResult(RESULT_OK);
                finish();
            }
        });

        // 👉 КНОПКА "НАЗАД"
        btnBack.setOnClickListener(v -> {
            if (index > 0) {
                index--;
                show();
            } else {
                finish();
            }
        });
    }

    private void show() {
        Paragraph p = lesson.paragraphs.get(index);
        tvTitle.setText(p.title);
        tvText.setText(p.text);

        btnNext.setText(
                index == lesson.paragraphs.size() - 1
                        ? "Завершить"
                        : "Далее"
        );
    }

    private Lesson loadLesson(String path) {
        try {
            InputStream is = getAssets().open(path);
            byte[] buffer = new byte[is.available()];
            is.read(buffer);
            is.close();
            return new Gson().fromJson(
                    new String(buffer, StandardCharsets.UTF_8),
                    Lesson.class
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
