package com.example.kr;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ImageButton;
import androidx.appcompat.app.AppCompatActivity;
import com.example.kr.models.Lesson;
import com.example.kr.models.Paragraph;
import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;
import java.util.List;

public class LessonActivity extends AppCompatActivity {
    public static final String EXTRA_LESSON = "extra_lesson";

    private TextView tvLessonTitle;
    private LinearLayout containerParagraphs;
    private MaterialButton btnPrev, btnNext, btnToMaterials;
    private ImageButton btnBack;
    private Lesson lesson;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lesson);
        initViews();
        loadLesson();
        setLessonContent();
        setupClickListeners();
    }

    private void initViews() {
        tvLessonTitle = findViewById(R.id.tvLessonTitle);
        containerParagraphs = findViewById(R.id.containerParagraphs);
        btnPrev = findViewById(R.id.btnPrev);
        btnNext = findViewById(R.id.btnNext);
        btnToMaterials = findViewById(R.id.btnToMaterials);
        btnBack = findViewById(R.id.btnBack);
    }

    private void loadLesson() {
        lesson = (Lesson) getIntent().getSerializableExtra(EXTRA_LESSON);
        if (lesson == null) {
            String json = getIntent().getStringExtra(EXTRA_LESSON);
            if (json != null) {
                lesson = new Gson().fromJson(json, Lesson.class);
            }
        }
    }

    private void setLessonContent() {
        if (lesson == null) return;
        tvLessonTitle.setText(lesson.getTitle());
        List<Paragraph> paragraphs = lesson.getParagraphs();
        if (paragraphs == null || paragraphs.isEmpty()) {
            if (lesson.getContent() != null) {
                Paragraph p = new Paragraph("", lesson.getContent());
                paragraphs = java.util.Arrays.asList(p);
            } else return;
        }
        LayoutInflater inflater = LayoutInflater.from(this);
        for (Paragraph p : paragraphs) {
            LinearLayout itemView = (LinearLayout) inflater.inflate(R.layout.item_paragraph, containerParagraphs, false);
            TextView tvPTitle = itemView.findViewById(R.id.tvParagraphTitle);
            TextView tvPContent = itemView.findViewById(R.id.tvParagraphContent);
            tvPTitle.setText(p.getTitle());
            tvPContent.setText(p.getText());
            containerParagraphs.addView(itemView);
        }
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnPrev.setOnClickListener(v -> { /* TODO */ });
        btnNext.setOnClickListener(v -> { /* TODO */ });
        btnToMaterials.setOnClickListener(v -> finish());
    }
}
