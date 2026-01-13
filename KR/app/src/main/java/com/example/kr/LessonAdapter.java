package com.example.kr;

import android.content.Context;
import android.content.Intent;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kr.models.LessonItem;

import java.util.List;

public class LessonAdapter extends RecyclerView.Adapter<LessonAdapter.Holder> {

    private final Context context;
    private final List<LessonItem> items;
    private final String email;
    private final DatabaseHelper db;

    public LessonAdapter(Context context, List<LessonItem> items, String email) {
        this.context = context;
        this.items = items;
        this.email = email;
        this.db = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_lesson, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int pos) {
        LessonItem item = items.get(pos);
        h.title.setText(item.title);

        boolean available;

        if (!item.isTest) {
            // Для урока проверяем доступность
            available = db.isLessonAvailable(email, item.id);
        } else {
            // Для теста проверяем доступность
            available = db.isTestAvailable(email, item.id);
        }

        if (!available) {
            h.lock.setVisibility(View.VISIBLE);
            h.itemView.setAlpha(0.4f);
            h.itemView.setOnClickListener(v ->
                    Toast.makeText(context, "Контент заблокирован", Toast.LENGTH_SHORT).show()
            );
        } else {
            h.lock.setVisibility(View.GONE);
            h.itemView.setAlpha(1f);
            h.itemView.setOnClickListener(v -> {
                Intent i = item.isTest
                        ? new Intent(context, TestActivity.class)
                        : new Intent(context, LessonActivity.class);

                i.putExtra("file", item.file);
                i.putExtra("lessonId", item.id);
                i.putExtra("email", email);
                context.startActivity(i);
            });
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView title;
        ImageView lock;

        Holder(View v) {
            super(v);
            title = v.findViewById(R.id.tvTitle);
            lock = v.findViewById(R.id.ivLock);
        }
    }
}