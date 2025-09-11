package com.example.quickquizzer;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class QuizHistoryActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private TextView totalScoreText;
    private ImageView backButton;
    private String currentUserId; // Get this from your login session

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_history);

        // Retrieve data from SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        //SharedPreferences sharedPreferences2 = getSharedPreferences("SubPrefs", MODE_PRIVATE);
// Get the stored username and email
        //String storedUsername = sharedPreferences.getString("username", "defaultUsername");
        //String storedEmail = sharedPreferences.getString("email", "defaultEmail");
        currentUserId = sharedPreferences.getString("email", "defaultEmail");
       // String storedSubject = sharedPreferences2.getString("subject", "defaultSubject");


        // Initialize views
        recyclerView = findViewById(R.id.historyRecyclerView);
        totalScoreText = findViewById(R.id.totalScoreText);
        backButton = findViewById(R.id.backButton);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Load and display history
        loadQuizHistory();

        // Setup back button
        backButton.setOnClickListener(v -> finish());
    }

    private void loadQuizHistory() {
        DBHelper dbHelper = new DBHelper(this);
        List<QuizHistory> historyList = dbHelper.getUserQuizHistory(currentUserId);
        int totalScore = dbHelper.getUserTotalScore(currentUserId);

        // Set total score
        totalScoreText.setText("Total Score: " + totalScore);

        // Set adapter
        QuizHistoryAdapter adapter = new QuizHistoryAdapter(historyList);
        recyclerView.setAdapter(adapter);
    }
}
