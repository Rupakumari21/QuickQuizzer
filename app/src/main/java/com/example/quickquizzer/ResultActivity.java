package com.example.quickquizzer;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quickquizzer.ReviewActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;


public class ResultActivity extends AppCompatActivity {
    private ImageView backButton;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        // Initialize back button
        backButton = findViewById(R.id.backButton);

        // Set click listener for back button
        backButton.setOnClickListener(
                v -> finish()
        );

        // Get the data passed from QuizActivity
        String[] questions = getIntent().getStringArrayExtra("questions");
        String[] selectedAnswers = getIntent().getStringArrayExtra("selectedAnswers");
        String[] selectedAnswers2 = getIntent().getStringArrayExtra("selectedAnswers2");
        String[] correctAnswers = getIntent().getStringArrayExtra("correctAnswers");
        String[] correctAnswers2 = getIntent().getStringArrayExtra("correctAnswers2");

        // Check for null values
        if (questions == null || selectedAnswers == null || correctAnswers == null) {
            Toast.makeText(this, "Error: No data received", Toast.LENGTH_SHORT).show();
            finish(); // Close the activity if data is null
            return;
        }

        LinearLayout resultContainer = findViewById(R.id.resultContainer);
        int score = 0;
        int totalQuestions = questions.length; // Total number of questions
        int totalAttempted = 0; // Total questions attempted

        // Display each question and the selected answer
        for (int i = 0; i < questions.length; i++) {
            TextView questionTextView = new TextView(this);
            questionTextView.setText(questions[i]);
            questionTextView.setTextSize(18);
            //resultContainer.addView(questionTextView);

            TextView answerTextView = new TextView(this);
            String selectedAnswer = selectedAnswers[i];
            String correctAnswer = correctAnswers[i];

            // Check if the selected answer is correct
            if (selectedAnswer.equals(correctAnswer)) {
                answerTextView.setText("Your answer: " + selectedAnswer);
                answerTextView.setTextColor(Color.GREEN);
                score++; // Increment score for correct answer
            } else {
                answerTextView.setText("Your answer: " + selectedAnswer + " (Correct: " + correctAnswer + ")");
                answerTextView.setTextColor(Color.RED);
            }
            //  resultContainer.addView(answerTextView);

            // Count attempted questions
            if (!selectedAnswer.isEmpty()) {
                totalAttempted++;
            }
        }

        // Display the score and statistics
        TextView scoreTextView = new TextView(this);
        scoreTextView.setText("Your score: " + score + "/" + totalQuestions);
        scoreTextView.setTextSize(20);
        scoreTextView.setTextColor(Color.WHITE);
        resultContainer.addView(scoreTextView);


        // Retrieve data from SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        SharedPreferences sharedPreferences2 = getSharedPreferences("SubPrefs", MODE_PRIVATE);
// Get the stored username and email
        String storedUsername = sharedPreferences.getString("username", "defaultUsername");
        String storedEmail = sharedPreferences.getString("email", "defaultEmail");
        String storedSubject = sharedPreferences2.getString("subject", "defaultSubject");

        @SuppressLint({"MissingInflatedId", "LocalSuppress"}) TextView profileusername=findViewById(R.id.profileusername);
        @SuppressLint({"MissingInflatedId", "LocalSuppress"}) TextView profileemail=findViewById(R.id.profileemail);
        @SuppressLint({"MissingInflatedId", "LocalSuppress"}) TextView profilesub=findViewById(R.id.profilesub);

        profileusername.setText(storedUsername.toString());
        profileemail.setText(storedEmail.toString());
        profilesub.setText(storedSubject.toString());
// Use the retrieved data
        //       System.out.println("Username: " + storedUsername);
        //       System.out.println("Email: " + storedEmail);

        TextView statsTextView = new TextView(this);
        statsTextView.setText("Total Questions: " + totalQuestions + "\n" +
                "Total Attempted: " + totalAttempted + "\n" +
                "Total Correct: " + score);
        statsTextView.setTextSize(18);
        statsTextView.setTextColor(Color.WHITE);
        resultContainer.addView(statsTextView);


        // After quiz completion
        QuizHistory history = new QuizHistory(
                storedEmail,  // Get this from your login session
                storedSubject,
                totalQuestions,
                score,
                score,
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date())
        );

        DBHelper dbHelper = new DBHelper(this);
        dbHelper.addQuizHistory(history);

        // Add a review button
        Button reviewButton = new Button(this);
        reviewButton.setText("Review Answers");
        Button historyButton = new Button(this);
        historyButton.setText("Quiz History");
        Button leaderboardButton = new Button(this);
        leaderboardButton.setText("Leaderboard");
        reviewButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start a new activity to review answers
                Intent reviewIntent = new Intent(ResultActivity.this, ReviewActivity.class);
                reviewIntent.putExtra("questions", questions);
                reviewIntent.putExtra("selectedAnswers", selectedAnswers);
                reviewIntent.putExtra("selectedAnswers2", selectedAnswers2);
                reviewIntent.putExtra("correctAnswers", correctAnswers);
                reviewIntent.putExtra("correctAnswers2", correctAnswers2);
                startActivity(reviewIntent);
            }
        });
        resultContainer.addView(reviewButton);

        historyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start a new activity to history
                startActivity(new Intent(ResultActivity.this, QuizHistoryActivity.class));
            }
        });
        resultContainer.addView(historyButton);

        leaderboardButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start a new activity to history
                startActivity(new Intent(ResultActivity.this, LeaderboardActivity.class));
            }
        });
        resultContainer.addView(leaderboardButton);
    }
}