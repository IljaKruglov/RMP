package com.example.kr;

import android.os.Bundle;
import android.webkit.WebView;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class LessonActivity extends AppCompatActivity {

    private WebView webView;
    private Button btnPrev, btnNext;
    public static final String EXTRA_LESSON = "extra_lesson";


    private int currentPage = 1;
    private final int TOTAL_PAGES = 5;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lesson);

        webView = findViewById(R.id.webView);
        btnPrev = findViewById(R.id.btnPrev);
        btnNext = findViewById(R.id.btnNext);

        webView.getSettings().setJavaScriptEnabled(false);

        loadPage();

        btnPrev.setOnClickListener(v -> {
            if (currentPage > 1) {
                currentPage--;
                loadPage();
            }
        });

        btnNext.setOnClickListener(v -> {
            if (currentPage < TOTAL_PAGES) {
                currentPage++;
                loadPage();
            }
        });
    }

    private void loadPage() {
        String path = "file:///android_asset/lessons/lesson_1_1/" + currentPage + ".html";
        webView.loadUrl(path);
    }
}
