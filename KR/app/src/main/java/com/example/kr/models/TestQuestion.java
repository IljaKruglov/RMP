package com.example.kr.models;

import java.util.List;

public class TestQuestion {
    public String question;
    public List<String> answers;
    public String correct;

    public TestQuestion(String question, List<String> answers, String correct) {
        this.question = question;
        this.answers = answers;
        this.correct = correct;
    }
}
