package com.example.kr.models;

public class Paragraph {

    private String title;
    private String content;

    public Paragraph(String title, String content) {
        this.title = title;
        this.content = content;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }
}
