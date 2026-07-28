package com.example.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class ResultActivity extends AppCompatActivity {

    private TextView tvCongratulations;
    private TextView tvScorePercentage;
    private TextView tvFinalScore;
    private TextView tvPerformanceRank;
    private TextView tvCorrectCount;
    private TextView tvIncorrectCount;
    private MaterialButton btnRestart;
    private MaterialButton btnHome;

    private String playerName = "Player";
    private int score = 0;
    private int totalQuestions = 10;
    private int correctCount = 0;
    private int incorrectCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        if (getIntent() != null) {
            playerName = getIntent().getStringExtra("PLAYER_NAME");
            score = getIntent().getIntExtra("SCORE", 0);
            totalQuestions = getIntent().getIntExtra("TOTAL_QUESTIONS", 10);
            correctCount = getIntent().getIntExtra("CORRECT_COUNT", score);
            incorrectCount = getIntent().getIntExtra("INCORRECT_COUNT", totalQuestions - score);
        }

        initViews();
        displayResults();
    }

    private void initViews() {
        tvCongratulations = findViewById(R.id.tvCongratulations);
        tvScorePercentage = findViewById(R.id.tvScorePercentage);
        tvFinalScore = findViewById(R.id.tvFinalScore);
        tvPerformanceRank = findViewById(R.id.tvPerformanceRank);
        tvCorrectCount = findViewById(R.id.tvCorrectCount);
        tvIncorrectCount = findViewById(R.id.tvIncorrectCount);
        btnRestart = findViewById(R.id.btnRestart);
        btnHome = findViewById(R.id.btnHome);

        btnRestart.setOnClickListener(v -> {
            Intent intent = new Intent(ResultActivity.this, QuizActivity.class);
            intent.putExtra("PLAYER_NAME", playerName);
            startActivity(intent);
            finish();
        });

        btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(ResultActivity.this, WelcomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void displayResults() {
        tvCongratulations.setText(getString(R.string.congratulations, playerName));

        int percentage = totalQuestions > 0 ? (score * 100) / totalQuestions : 0;
        tvScorePercentage.setText(percentage + "%");
        tvFinalScore.setText(getString(R.string.final_score, score, totalQuestions));

        tvCorrectCount.setText(String.valueOf(correctCount));
        tvIncorrectCount.setText(String.valueOf(incorrectCount));

        if (percentage == 100) {
            tvPerformanceRank.setText("🏆 Perfect Score! Trivia Legend!");
        } else if (percentage >= 80) {
            tvPerformanceRank.setText("🌟 Master Quizzer! Fantastic Job!");
        } else if (percentage >= 60) {
            tvPerformanceRank.setText("👍 Good Effort! Keep it up!");
        } else {
            tvPerformanceRank.setText("📚 Keep Learning! Practice Makes Perfect!");
        }
    }
}
