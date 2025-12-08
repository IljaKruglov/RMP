package com.example.rmp_lab7;

public class Note {
    public long id;
    public String title;
    public String date;
    public String place;
    public String text;
    public String emotion; // Добавлено поле для эмоции

    public Note(long id, String title, String date, String place, String text, String emotion) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.place = place;
        this.text = text;
        this.emotion = emotion;
    }

    public Note(String title, String date, String place, String text, String emotion) {
        this.title = title;
        this.date = date;
        this.place = place;
        this.text = text;
        this.emotion = emotion;
    }
}