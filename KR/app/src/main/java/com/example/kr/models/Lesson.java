package com.example.kr.models;

import java.util.List;

public class Lesson {
    public String title;
    public List<Paragraph> paragraphs;

    public Lesson(String title, List<Paragraph> paragraphs) {
        this.title = title;
        this.paragraphs = paragraphs;
    }
}
