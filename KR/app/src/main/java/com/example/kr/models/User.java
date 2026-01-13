package com.example.kr.models;

public class User {

    public String email;
    public String firstName;
    public String lastName;
    public String photoUri;

    // ✅ ПУСТОЙ КОНСТРУКТОР (ОБЯЗАТЕЛЕН)
    public User() {
    }

    // ✅ КОНСТРУКТОР С ПАРАМЕТРАМИ
    public User(String email, String firstName, String lastName, String photoUri) {
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.photoUri = photoUri;
    }
}
