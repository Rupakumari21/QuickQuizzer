package com.example.quickquizzer;

// ReviewActivity.java


import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;


public class ReviewActivity extends AppCompatActivity {
    private ImageView backButton;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_review);

        // Initialize back button
        backButton = findViewById(R.id.backButton);

        // Set click listener for back button
        backButton.setOnClickListener(
                v -> finish()
        );

        // Get the data passed from ResultActivity
        String[] questions = getIntent().getStringArrayExtra("questions");
        String[] selectedAnswers = getIntent().getStringArrayExtra("selectedAnswers");
        String[] selectedAnswers2 = getIntent().getStringArrayExtra("selectedAnswers2");
        String[] correctAnswers = getIntent().getStringArrayExtra("correctAnswers");
        String[] correctAnswers2 = getIntent().getStringArrayExtra("correctAnswers2");

        @SuppressLint({"MissingInflatedId", "LocalSuppress"}) LinearLayout reviewContainer = findViewById(R.id.reviewContainer);

        // Display each question and the selected answer
        for (int i = 0; i < questions.length; i++) {
            TextView questionTextView = new TextView(this);
            questionTextView.setText((i+1) +". "+ questions[i]);
            questionTextView.setTextSize(18);
            questionTextView.setTextColor(Color.WHITE);
            reviewContainer.addView(questionTextView);

            TextView answerTextView = new TextView(this);
            String selectedAnswer = selectedAnswers[i];
            String selectedAnswer2 = selectedAnswers2[i];
            String correctAnswer = correctAnswers[i];
            String correctAnswer2 = correctAnswers2[i];

            // Display the selected answer and correct answer
            if (selectedAnswer.equals(correctAnswer)) {
                answerTextView.setText("Your answer: " + selectedAnswer2);
                answerTextView.setTextColor(Color.GREEN);
            } else {
                answerTextView.setText("Your answer: " + selectedAnswer2 + " (Correct: " + correctAnswer2 + ")");
                answerTextView.setTextColor(Color.RED);
            }
            reviewContainer.addView(answerTextView);
        }
    }
}