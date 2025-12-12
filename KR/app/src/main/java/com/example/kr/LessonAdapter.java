package com.example.kr;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kr.models.Lesson;
import com.google.gson.Gson;

import java.util.List;

public class LessonAdapter extends RecyclerView.Adapter<LessonAdapter.LessonViewHolder> {

    private final Context context;
    private final List<Lesson> lessonList;

    public LessonAdapter(Context context, List<Lesson> lessonList) {
        this.context = context;
        this.lessonList = lessonList;
    }

    @NonNull
    @Override
    public LessonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_lesson, parent, false);
        return new LessonViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LessonViewHolder holder, int position) {
        Lesson lesson = lessonList.get(position);
        holder.tvTitle.setText(lesson.getTitle());
        holder.tvSection.setText(lesson.getSection());
        holder.lessonContainer.setOnClickListener(v -> {
            Intent intent = new Intent(context, LessonActivity.class);
            String json = new Gson().toJson(lesson);
            intent.putExtra(LessonActivity.EXTRA_LESSON, json);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return lessonList.size();
    }

    public static class LessonViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSection;
        LinearLayout lessonContainer;
        public LessonViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvLessonTitle);
            tvSection = itemView.findViewById(R.id.tvLessonSection);
            lessonContainer = itemView.findViewById(R.id.lessonContainer);
        }
    }
}
