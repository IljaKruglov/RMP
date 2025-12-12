package com.example.kr;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.kr.models.Lesson;
import com.example.kr.network.ApiClient;
import com.example.kr.network.ApiService;
import com.example.kr.network.responses.LessonsResponse;
import com.example.kr.utils.SessionManager;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvLessons;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private LessonAdapter adapter;
    private List<Lesson> lessonList = new ArrayList<>();
    private ApiService apiService;
    private SessionManager sessionManager;
    private Button btnProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        apiService = ApiClient.getClient().create(ApiService.class);
        sessionManager = new SessionManager(this);

        rvLessons = findViewById(R.id.rvLessons);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);
        btnProfile = findViewById(R.id.btnProfile);

        rvLessons.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LessonAdapter(this, lessonList);
        rvLessons.setAdapter(adapter);

        btnProfile.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, PersonalAccountActivity.class)));

        loadLessons();
    }

    private void loadLessons() {
        showLoading(true);
        apiService.getLessons().enqueue(new Callback<LessonsResponse>() {
            @Override
            public void onResponse(Call<LessonsResponse> call, Response<LessonsResponse> response) {
                showLoading(false);
                if (!response.isSuccessful() || response.body() == null) {
                    showError("Ошибка получения уроков");
                    return;
                }
                LessonsResponse res = response.body();
                if (res.status && res.lessons != null && !res.lessons.isEmpty()) {
                    lessonList.clear();
                    lessonList.addAll(res.lessons);
                    adapter.notifyDataSetChanged();
                    showList();
                } else {
                    showEmpty("Уроки не найдены");
            }
            }

            @Override
            public void onFailure(Call<LessonsResponse> call, Throwable t) {
                showLoading(false);
                showError("Ошибка сети: " + t.getMessage());
                showEmpty("Не удалось загрузить уроки");
            }
        });
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void showList() {
        rvLessons.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);
    }

    private void showEmpty(String text) {
        rvLessons.setVisibility(View.GONE);
        tvEmpty.setVisibility(View.VISIBLE);
        tvEmpty.setText(text);
    }

    private void showError(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }
}
