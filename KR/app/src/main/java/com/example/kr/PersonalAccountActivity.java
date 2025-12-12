package com.example.kr;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.kr.models.User;
import com.example.kr.utils.SessionManager;

public class PersonalAccountActivity extends AppCompatActivity {
    private TextView tvName, tvEmail;
    private Button btnLogout;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_personal_account);

        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        btnLogout = findViewById(R.id.btnLogout);
        sessionManager = new SessionManager(this);

        User user = sessionManager.getUser();
        if (user != null) {
            tvName.setText((user.getFirstName()!=null?user.getFirstName():"") + " " + (user.getLastName()!=null?user.getLastName():""));
            tvEmail.setText(user.getEmail());
        }

        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            startActivity(new Intent(PersonalAccountActivity.this, LoginActivity.class));
            finish();
        });
    }
}
