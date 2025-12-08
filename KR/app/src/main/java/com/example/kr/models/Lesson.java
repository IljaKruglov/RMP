package com.example.kr.models;

public class Lesson {
    private int id;
    private String title;
    private String description;
    private String content;
    private int section;
    private int order;
    private boolean isCompleted;
    private boolean isLocked;

    // Конструкторы
    public Lesson() {
    }

    public Lesson(int id, String title, String description, int section, int order, boolean isCompleted) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.section = section;
        this.order = order;
        this.isCompleted = isCompleted;
        this.isLocked = false;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public int getSection() {
        return section;
    }

    public void setSection(int section) {
        this.section = section;
    }

    public int getOrder() {
        return order;
    }

    public void setOrder(int order) {
        this.order = order;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }

    public boolean isLocked() {
        return isLocked;
    }

    public void setLocked(boolean locked) {
        isLocked = locked;
    }

    // Метод для проверки, разблокирован ли урок
    public boolean isUnlocked() {
        return !isLocked;
    }

    // Метод для получения order как orderNum (если используется в адаптере)
    public int getOrderNum() {
        return order;
    }

    public void setOrderNum(int orderNum) {
        this.order = orderNum;
    }
}