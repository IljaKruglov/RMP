package com.example.kr;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.kr.models.Lesson;
import java.util.List;

public class LessonAdapter extends RecyclerView.Adapter<LessonAdapter.LessonViewHolder> {
    private List<Lesson> lessons;
    private OnLessonClickListener listener;

    // Интерфейс для обработки кликов
    public interface OnLessonClickListener {
        void onLessonClick(Lesson lesson);
    }

    /**
     * Конструктор адаптера
     *
     * @param lessons Список уроков для отображения
     */
    public LessonAdapter(List<Lesson> lessons) {
        this.lessons = lessons;
    }

    /**
     * Установка обработчика кликов
     */
    public void setOnLessonClickListener(OnLessonClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public LessonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Создаем View для каждого элемента списка
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_lesson, parent, false);
        return new LessonViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LessonViewHolder holder, int position) {
        // Получаем урок для текущей позиции
        Lesson lesson = lessons.get(position);

        // Устанавливаем данные в View
        holder.bind(lesson);

        // Настраиваем обработчик клика
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onLessonClick(lesson);
            }
        });

        // Изменяем внешний вид в зависимости от состояния урока
        if (lesson.isLocked()) {
            holder.itemView.setAlpha(0.6f); // Затемняем заблокированные уроки
            holder.itemView.setOnClickListener(null); // Отключаем клик
        } else {
            holder.itemView.setAlpha(1.0f);
        }
    }

    @Override
    public int getItemCount() {
        return lessons != null ? lessons.size() : 0;
    }

    /**
     * ViewHolder для урока
     */
    static class LessonViewHolder extends RecyclerView.ViewHolder {

        private ImageView ivLessonIcon;
        private TextView tvLessonTitle;
        private TextView tvLessonStatus;
        private ImageView ivArrow;

        public LessonViewHolder(@NonNull View itemView) {
            super(itemView);

            // Инициализируем View элементы
            ivLessonIcon = itemView.findViewById(R.id.ivLessonIcon);
            tvLessonTitle = itemView.findViewById(R.id.tvLessonTitle);
            tvLessonStatus = itemView.findViewById(R.id.tvLessonStatus);
            ivArrow = itemView.findViewById(R.id.ivArrow);
        }

        /**
         * Привязка данных урока к View
         */
        public void bind(Lesson lesson) {
            tvLessonTitle.setText(lesson.getTitle());

            // Устанавливаем статус урока
            if (lesson.isCompleted()) {
                tvLessonStatus.setText("✓ Завершено");
                tvLessonStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.success));
            } else if (lesson.isLocked()) {
                tvLessonStatus.setText("✗ Заблокировано");
                tvLessonStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.danger));
                ivArrow.setVisibility(View.GONE); // Скрываем стрелку для заблокированных
            } else {
                tvLessonStatus.setText("• Доступно");
                tvLessonStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.primary));
                ivArrow.setVisibility(View.VISIBLE); // Показываем стрелку для доступных
            }
        }
    }
}