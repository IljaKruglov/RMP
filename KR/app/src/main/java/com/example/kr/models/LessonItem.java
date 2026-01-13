package com.example.kr.models;

public class LessonItem {

    public int id;
    public String title;
    public String file;
    public boolean isTest;

    public LessonItem(int id, String title, String file, boolean isTest) {
        this.id = id;
        this.title = title;
        this.file = file;
        this.isTest = isTest;
    }
}
