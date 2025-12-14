package com.example.kr;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {

    private String userEmail; // ← поле класса

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // ПОЛУЧАЕМ EMAIL
        userEmail = getIntent().getStringExtra("email");

        if (userEmail == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        MaterialButton btnProfile = findViewById(R.id.btnProfile);

        btnProfile.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, PersonalAccountActivity.class);
            intent.putExtra("email", userEmail);
            startActivity(intent);
        });
    }
}
