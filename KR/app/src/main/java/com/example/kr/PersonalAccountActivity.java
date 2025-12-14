package com.example.kr;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

public class PersonalAccountActivity extends AppCompatActivity {

    private TextInputEditText etFirstName, etLastName, etEmail;
    private MaterialButton btnEdit, btnSave, btnCancel, btnLogout;
    private ProgressBar progressBar;
    private TextView tvError;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_personal_account);

        etFirstName = findViewById(R.id.etFirstName);
        etLastName  = findViewById(R.id.etLastName);
        etEmail     = findViewById(R.id.etEmail);

        btnEdit   = findViewById(R.id.btnEdit);
        btnSave   = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        btnLogout = findViewById(R.id.btnLogout);

        progressBar = findViewById(R.id.progressBar);
        tvError     = findViewById(R.id.tvError);

        // ВРЕМЕННО: тестовые данные
        etFirstName.setText("Иван");
        etLastName.setText("Иванов");
        etEmail.setText("ivan@example.com");

        btnEdit.setOnClickListener(v -> setEditMode(true));
        btnCancel.setOnClickListener(v -> setEditMode(false));
        btnSave.setOnClickListener(v -> {
            setEditMode(false);
            Toast.makeText(this, "Изменения сохранены", Toast.LENGTH_SHORT).show();
        });

        btnLogout.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void setEditMode(boolean edit) {
        etFirstName.setEnabled(edit);
        etLastName.setEnabled(edit);
        etEmail.setEnabled(edit);

        btnEdit.setVisibility(edit ? View.GONE : View.VISIBLE);
        btnSave.setVisibility(edit ? View.VISIBLE : View.GONE);
        btnCancel.setVisibility(edit ? View.VISIBLE : View.GONE);
    }
}
