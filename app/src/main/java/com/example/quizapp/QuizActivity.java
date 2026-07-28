package com.example.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class QuizActivity extends AppCompatActivity {

    private TextView tvPlayerName;
    private TextView tvScore;
    private TextView tvQuestionCounter;
    private ProgressBar progressBar;
    private TextView tvCategory;
    private TextView tvQuestionText;

    private MaterialButton[] btnOptions = new MaterialButton[4];
    private MaterialCardView cardExplanation;
    private TextView tvExplanation;
    private MaterialButton btnNext;

    private List<Question> questionList;
    private int currentQuestionIndex = 0;
    private int score = 0;
    private int selectedOptionIndex = -1;
    private boolean isAnswerSubmitted = false;
    private String playerName = "Player";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        if (getIntent() != null && getIntent().hasExtra("PLAYER_NAME")) {
            playerName = getIntent().getStringExtra("PLAYER_NAME");
        }

        initViews();
        loadQuizData();
    }

    private void initViews() {
        tvPlayerName = findViewById(R.id.tvPlayerName);
        tvScore = findViewById(R.id.tvScore);
        tvQuestionCounter = findViewById(R.id.tvQuestionCounter);
        progressBar = findViewById(R.id.progressBar);
        tvCategory = findViewById(R.id.tvCategory);
        tvQuestionText = findViewById(R.id.tvQuestionText);

        btnOptions[0] = findViewById(R.id.btnOption1);
        btnOptions[1] = findViewById(R.id.btnOption2);
        btnOptions[2] = findViewById(R.id.btnOption3);
        btnOptions[3] = findViewById(R.id.btnOption4);

        cardExplanation = findViewById(R.id.cardExplanation);
        tvExplanation = findViewById(R.id.tvExplanation);
        btnNext = findViewById(R.id.btnNext);

        tvPlayerName.setText("Player: " + playerName);
        tvScore.setText(getString(R.string.score_format, 0));

        for (int i = 0; i < 4; i++) {
            final int optionIndex = i;
            btnOptions[i].setOnClickListener(v -> handleOptionSelection(optionIndex));
        }

        btnNext.setOnClickListener(v -> handleNextButtonClick());
    }

    private void loadQuizData() {
        questionList = QuizRepository.getShuffledQuizSet();
        progressBar.setMax(questionList.size());
        displayCurrentQuestion();
    }

    private void displayCurrentQuestion() {
        if (currentQuestionIndex >= questionList.size()) {
            finishQuiz();
            return;
        }

        Question question = questionList.get(currentQuestionIndex);

        // Update progress indicators
        tvQuestionCounter.setText(getString(R.string.question_counter, currentQuestionIndex + 1, questionList.size()));
        progressBar.setProgress(currentQuestionIndex + 1);
        tvCategory.setText(question.getCategory());
        tvQuestionText.setText(question.getQuestionText());

        // Reset option buttons
        List<String> options = question.getOptions();
        for (int i = 0; i < 4; i++) {
            btnOptions[i].setText(options.get(i));
            btnOptions[i].setBackground(ContextCompat.getDrawable(this, R.drawable.bg_option_default));
            btnOptions[i].setEnabled(true);
        }

        // Reset state
        selectedOptionIndex = -1;
        isAnswerSubmitted = false;
        cardExplanation.setVisibility(View.GONE);
        btnNext.setEnabled(false);

        if (currentQuestionIndex == questionList.size() - 1) {
            btnNext.setText(R.string.submit_quiz);
        } else {
            btnNext.setText(R.string.next_question);
        }
    }

    private void handleOptionSelection(int optionIndex) {
        if (isAnswerSubmitted) {
            return;
        }

        isAnswerSubmitted = true;
        selectedOptionIndex = optionIndex;
        Question question = questionList.get(currentQuestionIndex);
        int correctIndex = question.getCorrectAnswerIndex();

        // Disable options after selection
        for (int i = 0; i < 4; i++) {
            btnOptions[i].setEnabled(false);
        }

        if (optionIndex == correctIndex) {
            score++;
            tvScore.setText(getString(R.string.score_format, score));
            btnOptions[optionIndex].setBackground(ContextCompat.getDrawable(this, R.drawable.bg_option_correct));
        } else {
            btnOptions[optionIndex].setBackground(ContextCompat.getDrawable(this, R.drawable.bg_option_wrong));
            btnOptions[correctIndex].setBackground(ContextCompat.getDrawable(this, R.drawable.bg_option_correct));
        }

        // Show explanation card
        tvExplanation.setText(question.getExplanation());
        cardExplanation.setVisibility(View.VISIBLE);

        // Enable Next button
        btnNext.setEnabled(true);
    }

    private void handleNextButtonClick() {
        if (currentQuestionIndex < questionList.size() - 1) {
            currentQuestionIndex++;
            displayCurrentQuestion();
        } else {
            finishQuiz();
        }
    }

    private void finishQuiz() {
        Intent intent = new Intent(QuizActivity.this, ResultActivity.class);
        intent.putExtra("PLAYER_NAME", playerName);
        intent.putExtra("SCORE", score);
        intent.putExtra("TOTAL_QUESTIONS", questionList.size());
        intent.putExtra("CORRECT_COUNT", score);
        intent.putExtra("INCORRECT_COUNT", questionList.size() - score);
        startActivity(intent);
        finish();
    }
}
