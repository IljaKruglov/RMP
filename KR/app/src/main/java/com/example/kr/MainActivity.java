package com.example.kr;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);

        Button btn = findViewById(R.id.btnLesson);
        btn.setOnClickListener(v -> {
            Intent i = new Intent(this, LessonActivity.class);
            i.putExtra("lesson_file", "lessons/lesson1.json");
            startActivity(i);
        });
    }
}
