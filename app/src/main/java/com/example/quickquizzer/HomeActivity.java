package com.example.quickquizzer;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;



public class HomeActivity extends AppCompatActivity {
    private TextView welcomeText;
    private TextView userEmailText;
    private CardView categoryCard;
    private CardView historyCard;
    private CardView leaderboardCard;
    private Button logoutButton;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Get user email from intent
        userEmail = getIntent().getStringExtra("USER_EMAIL");

        // Initialize views
        initializeViews();
        
        // Load user data
        loadUserData();

        // Set click listeners
        setupClickListeners();
    }

    private void initializeViews() {
        welcomeText = findViewById(R.id.welcomeText);
        userEmailText = findViewById(R.id.userEmailText);
        categoryCard = findViewById(R.id.categoryCard);
        historyCard = findViewById(R.id.historyCard);
        leaderboardCard = findViewById(R.id.leaderboardCard);
        logoutButton = findViewById(R.id.logoutButton);
    }

    private void loadUserData() {
        if (userEmail != null && !userEmail.isEmpty()) {
           // DBHelper dbHelper = new DBHelper(this);
           // User user = dbHelper.getUser(userEmail);

            //if (user != null) {
            //    welcomeText.setText("Welcome, " + user.getName() + "!");
            //    userEmailText.setText("Email: " + user.getEmail());
            //} else {
                // Handle case where user data couldn't be retrieved
                welcomeText.setText("Welcome!");
                userEmailText.setText("Email: " + userEmail);
            //}
        } else {
            // Handle case where email is not passed properly
            welcomeText.setText("Welcome!");
            userEmailText.setText("No email available");
        }
    }

    private void setupClickListeners() {
        // Quiz Categories
        categoryCard.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, QuizCategoryActivity.class);
            startActivity(intent);
        });

        // Quiz History
        historyCard.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, QuizHistoryActivity.class);
            intent.putExtra("USER_EMAIL", userEmail);
            startActivity(intent);
        });

        // Leaderboard
        leaderboardCard.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, LeaderboardActivity.class);
            startActivity(intent);
        });

        // Logout
        logoutButton.setOnClickListener(v -> {
            // Clear any saved user data if needed
            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
