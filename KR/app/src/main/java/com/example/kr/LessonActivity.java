package com.example.kr;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kr.data.LessonLoader;
import com.example.kr.models.Lesson;
import com.example.kr.models.Paragraph;

public class LessonActivity extends AppCompatActivity {

    TextView tvTitle, tvText;
    Button btnNext, btnPrev;

    Lesson lesson;
    int index = 0;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_lesson);

        tvTitle = findViewById(R.id.tvTitle);
        tvText = findViewById(R.id.tvText);
        btnNext = findViewById(R.id.btnNext);
        btnPrev = findViewById(R.id.btnPrev);

        String file = getIntent().getStringExtra("lesson_file");
        Log.e("LESSON_PATH", "Received path = [" + file + "]");
        lesson = LessonLoader.load(this, file);

        if (lesson == null) {
            Toast.makeText(this, "Урок не загружен", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        if (lesson.paragraphs == null || lesson.paragraphs.isEmpty()) {
            Toast.makeText(this, "Урок пустой", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        index = 0;
        show();


        btnNext.setOnClickListener(v -> {
            if (index < lesson.paragraphs.size() - 1) {
                index++;
                show();
            }
        });

        btnPrev.setOnClickListener(v -> {
            if (index > 0) {
                index--;
                show();
            }
        });
    }

    void show() {
        Paragraph p = lesson.paragraphs.get(index);
        tvTitle.setText(p.title);
        tvText.setText(p.text);

        btnPrev.setEnabled(index > 0);
        btnNext.setEnabled(index < lesson.paragraphs.size() - 1);
    }
}
