package com.example.kr.models;

import java.util.List;

public class Lesson {

    public String title;
    public List<Paragraph> paragraphs;

    // 🔹 Пустой конструктор (может быть нужен)
    public Lesson() {
    }

    // 🔥 НУЖНЫЙ КОНСТРУКТОР
    public Lesson(String title, List<Paragraph> paragraphs) {
        this.title = title;
        this.paragraphs = paragraphs;
    }
}
