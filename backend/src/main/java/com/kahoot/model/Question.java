package com.kahoot.model;

import java.util.List;
import java.util.UUID;

public class Question {

    private String id;
    private String text;
    private List<String> options;
    private int correctAnswer;

    public Question() {
        this.id = UUID.randomUUID().toString();
    }

    public Question(String text, List<String> options, int correctAnswer) {
        this.id = UUID.randomUUID().toString();
        this.text = text;
        this.options = options;
        this.correctAnswer = correctAnswer;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public List<String> getOptions() { return options; }
    public void setOptions(List<String> options) { this.options = options; }

    public int getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(int correctAnswer) { this.correctAnswer = correctAnswer; }
}
