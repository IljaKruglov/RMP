package com.example.kr;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.kr.models.User;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class PersonalAccountActivity extends AppCompatActivity {

    private TextInputEditText etFirstName, etLastName, etEmail;
    private MaterialButton btnEdit, btnSave, btnCancel, btnLogout;
    private ImageView ivAvatar;

    private DatabaseHelper db;
    private String userEmail;

    // ⚠️ ВАЖНО: String[]
    private ActivityResultLauncher<String[]> imagePicker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_personal_account);

        // ---------- INIT UI ----------
        etFirstName = findViewById(R.id.etFirstName);
        etLastName  = findViewById(R.id.etLastName);
        etEmail     = findViewById(R.id.etEmail);

        btnEdit   = findViewById(R.id.btnEdit);
        btnSave   = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        btnLogout = findViewById(R.id.btnLogout);

        ivAvatar = findViewById(R.id.ivAvatar);

        db = new DatabaseHelper(this);

        // ---------- EMAIL ----------
        userEmail = getIntent().getStringExtra("email");
        if (userEmail == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // ---------- LOAD DATA ----------
        loadUser();
        setEditMode(false);

        // ---------- AVATAR PICKER ----------
        imagePicker = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {
                    if (uri != null) {
                        try {
                            // 🔐 сохраняем разрешение НАВСЕГДА
                            getContentResolver().takePersistableUriPermission(
                                    uri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                            );

                            ivAvatar.setImageURI(uri);
                            db.updateUserPhoto(userEmail, uri.toString());

                        } catch (SecurityException e) {
                            Toast.makeText(this, "Нет доступа к файлу", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        ivAvatar.setOnClickListener(v ->
                imagePicker.launch(new String[]{"image/*"})
        );

        // ---------- BUTTONS ----------
        btnEdit.setOnClickListener(v -> setEditMode(true));

        btnCancel.setOnClickListener(v -> {
            loadUser();
            setEditMode(false);
        });

        btnSave.setOnClickListener(v -> {
            db.updateUserProfile(
                    userEmail,
                    etFirstName.getText().toString().trim(),
                    etLastName.getText().toString().trim()
            );
            setEditMode(false);
            Toast.makeText(this, "Профиль обновлён", Toast.LENGTH_SHORT).show();
        });

        btnLogout.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    // ---------- LOAD USER ----------
    private void loadUser() {
        User user = db.getUserByEmail(userEmail);
        if (user == null) return;

        etFirstName.setText(user.firstName);
        etLastName.setText(user.lastName);
        etEmail.setText(user.email);

        if (user.photoUri != null) {
            try {
                ivAvatar.setImageURI(Uri.parse(user.photoUri));
            } catch (Exception e) {
                ivAvatar.setImageResource(R.drawable.ic_avatar_placeholder);
            }
        } else {
            ivAvatar.setImageResource(R.drawable.ic_avatar_placeholder);
        }
    }

    // ---------- EDIT MODE ----------
    private void setEditMode(boolean edit) {
        etFirstName.setEnabled(edit);
        etLastName.setEnabled(edit);

        btnEdit.setVisibility(edit ? View.GONE : View.VISIBLE);
        btnSave.setVisibility(edit ? View.VISIBLE : View.GONE);
        btnCancel.setVisibility(edit ? View.VISIBLE : View.GONE);
    }
}
