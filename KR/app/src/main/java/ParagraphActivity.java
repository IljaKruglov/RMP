package com.example.kr;

import android.os.Bundle;
import android.webkit.WebView;

import androidx.appcompat.app.AppCompatActivity;

public class ParagraphActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_paragraph);

        WebView webView = findViewById(R.id.webView);

        String filePath = getIntent().getStringExtra("file");

        webView.getSettings().setJavaScriptEnabled(false);
        webView.loadUrl("file:///android_asset/" + filePath);
    }
}
