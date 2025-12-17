package com.example.kr;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import com.example.kr.models.LessonItem;

import java.util.List;

public class LessonAdapter extends RecyclerView.Adapter<LessonAdapter.Holder> {

    private final Context context;
    private final List<LessonItem> lessons;

    public LessonAdapter(Context context, List<LessonItem> lessons) {
        this.context = context;
        this.lessons = lessons;
        Log.e("LESSON_ADAPTER", "Adapter created, size=" + lessons.size());
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(android.R.layout.simple_list_item_1, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int pos) {
        LessonItem lesson = lessons.get(pos);
        h.text.setText(lesson.title);

        h.itemView.setOnClickListener(v -> {
            Intent i = new Intent(context, LessonActivity.class);
            i.putExtra("lesson_file", lesson.file);

            // 🔥 ЛОГ ДЛЯ КОНТРОЛЯ
            android.util.Log.e("LESSON_PATH", "Send path = [" + lesson.file + "]");

            context.startActivity(i);
        });
    }

    @Override
    public int getItemCount() {
        return lessons.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView text;

        Holder(View v) {
            super(v);
            text = v.findViewById(android.R.id.text1);
        }
    }
}
