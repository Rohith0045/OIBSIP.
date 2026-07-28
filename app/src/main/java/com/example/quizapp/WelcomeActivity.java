package com.example.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class WelcomeActivity extends AppCompatActivity {

    private TextInputEditText etPlayerName;
    private MaterialButton btnStartQuiz;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        etPlayerName = findViewById(R.id.etPlayerName);
        btnStartQuiz = findViewById(R.id.btnStartQuiz);

        btnStartQuiz.setOnClickListener(v -> {
            String playerName = etPlayerName.getText() != null ? etPlayerName.getText().toString().trim() : "";
            
            if (playerName.isEmpty()) {
                playerName = "Player";
            }

            Intent intent = new Intent(WelcomeActivity.this, QuizActivity.class);
            intent.putExtra("PLAYER_NAME", playerName);
            startActivity(intent);
        });
    }
}
