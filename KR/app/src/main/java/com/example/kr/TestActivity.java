package com.example.kr;

import android.os.Bundle;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import com.example.kr.models.TestQuestion;
import androidx.appcompat.app.AppCompatActivity;

import com.example.kr.data.TestLoader;
import com.example.kr.models.Test;
import com.google.android.material.button.MaterialButton;

public class TestActivity extends AppCompatActivity {

    private Test test;
    private int index = 0;
    private int correct = 0;

    private TextView tvQuestion;
    private RadioGroup group;
    private MaterialButton btnNext;

    private int testId;
    private String email;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_test);

        tvQuestion = findViewById(R.id.tvQuestion);
        group = findViewById(R.id.rgAnswers);
        btnNext = findViewById(R.id.btnNext);

        testId = getIntent().getIntExtra("lessonId", 0);
        email = getIntent().getStringExtra("email");

        test = TestLoader.load(this, getIntent().getStringExtra("file"));

        showQuestion();

        btnNext.setOnClickListener(v -> checkAnswer());
    }

    private void showQuestion() {
        TestQuestion q = test.questions.get(index);
        tvQuestion.setText(q.question);

        group.removeAllViews();
        for (String a : q.answers) {
            RadioButton rb = new RadioButton(this);
            rb.setText(a);
            group.addView(rb);
        }

        btnNext.setText(index == test.questions.size() - 1 ? "Завершить" : "Далее");
    }

    private void checkAnswer() {
        int checked = group.getCheckedRadioButtonId();
        if (checked == -1) {
            Toast.makeText(this, "Выберите ответ", Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton rb = findViewById(checked);
        if (rb.getText().toString().equals(test.questions.get(index).correct)) {
            correct++;
        }

        if (index < test.questions.size() - 1) {
            index++;
            showQuestion();
        } else {
            finishTest();
        }
    }

    private void finishTest() {
        int percent = (correct * 100) / test.questions.size();

        // Сохраняем результат теста в базу данных
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        dbHelper.saveTestResult(email, testId, percent);

        // Проверяем, пройден ли тест
        if (percent >= 70) {
            // Тест пройден - следующий урок будет разблокирован
            Toast.makeText(
                    this,
                    "Тест пройден! (" + percent + "%) Следующий урок разблокирован.",
                    Toast.LENGTH_LONG
            ).show();
        } else {
            // Тест не пройден
            Toast.makeText(
                    this,
                    "Тест не пройден (" + percent + "%). Попробуйте ещё раз.",
                    Toast.LENGTH_LONG
            ).show();
        }

        finish();
    }
}
