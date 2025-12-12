package com.example.kr.models;

import com.google.gson.annotations.SerializedName;

public class Paragraph {
    @SerializedName("title")
    private String title;
    @SerializedName("text")
    private String text;
    public Paragraph() {}
    public Paragraph(String title, String text) { this.title = title; this.text = text; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
}
