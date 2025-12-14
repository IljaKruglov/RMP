package com.example.kr.models;

import java.util.ArrayList;
import java.util.List;

public class Lesson {

    private int id;
    private String title;
    private List<Paragraph> paragraphs;

    // 🔹 Основной конструктор
    public Lesson(int id, String title, List<Paragraph> paragraphs) {
        this.id = id;
        this.title = title;
        this.paragraphs = paragraphs;
    }

    // 🔹 Упрощённый конструктор (БЕЗ параграфов)
    public Lesson(int id, String title) {
        this.id = id;
        this.title = title;
        this.paragraphs = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public List<Paragraph> getParagraphs() {
        return paragraphs;
    }
}
