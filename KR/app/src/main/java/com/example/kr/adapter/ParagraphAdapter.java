package com.example.kr.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kr.R;
import com.example.kr.models.Paragraph;

import java.util.List;

public class ParagraphAdapter
        extends RecyclerView.Adapter<ParagraphAdapter.ViewHolder> {

    private final List<Paragraph> paragraphs;

    public ParagraphAdapter(List<Paragraph> paragraphs) {
        this.paragraphs = paragraphs;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_paragraph, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder, int position) {

        Paragraph paragraph = paragraphs.get(position);

        holder.title.setText(paragraph.getTitle());
        holder.content.setText(paragraph.getContent());
    }

    @Override
    public int getItemCount() {
        return paragraphs.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView title;
        TextView content;

        ViewHolder(@NonNull View itemView) {
            super(itemView);

            title = itemView.findViewById(R.id.tvParagraphTitle);
            content = itemView.findViewById(R.id.tvParagraphContent);
        }
    }
}
