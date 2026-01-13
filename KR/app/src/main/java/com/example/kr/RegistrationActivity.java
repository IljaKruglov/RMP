package com.example.kr;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.example.kr.DatabaseHelper;

import androidx.appcompat.app.AppCompatActivity;

public class RegistrationActivity extends AppCompatActivity {

    EditText email, password, firstName, lastName;
    Button btnRegister;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        db = new DatabaseHelper(this);

        email = findViewById(R.id.etEmail);
        password = findViewById(R.id.etPassword);
        firstName = findViewById(R.id.etFirstName);
        lastName = findViewById(R.id.etLastName);
        btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> {
            String emailText = email.getText().toString().trim();
            String passwordText = password.getText().toString().trim();
            String firstNameText = firstName.getText().toString().trim();
            String lastNameText = lastName.getText().toString().trim();

            if (emailText.isEmpty() || passwordText.isEmpty()
                    || firstNameText.isEmpty() || lastNameText.isEmpty()) {
                Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = db.registerUser(
                    emailText,
                    passwordText,
                    firstNameText,
                    lastNameText
            );

            if (success) {
                Toast.makeText(this, "Регистрация успешна", Toast.LENGTH_SHORT).show();
                finish(); // возврат на LoginActivity
            } else {
                Toast.makeText(this, "Пользователь уже существует", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
