package com.example.quizapp;

import java.util.List;

public class Question {
    private int id;
    private String questionText;
    private List<String> options;
    private int correctAnswerIndex;
    private String category;
    private String explanation;

    public Question(int id, String questionText, List<String> options, int correctAnswerIndex, String category, String explanation) {
        this.id = id;
        this.questionText = questionText;
        this.options = options;
        this.correctAnswerIndex = correctAnswerIndex;
        this.category = category;
        this.explanation = explanation;
    }

    public int getId() {
        return id;
    }

    public String getQuestionText() {
        return questionText;
    }

    public List<String> getOptions() {
        return options;
    }

    public int getCorrectAnswerIndex() {
        return correctAnswerIndex;
    }

    public String getCategory() {
        return category;
    }

    public String getExplanation() {
        return explanation;
    }
}
