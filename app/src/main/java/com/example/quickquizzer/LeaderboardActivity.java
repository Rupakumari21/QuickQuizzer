package com.example.quickquizzer;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class LeaderboardActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private TextView titleText;
    private ImageView backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        // Initialize views
        recyclerView = findViewById(R.id.leaderboardRecyclerView);
        titleText = findViewById(R.id.leaderboardTitle);
        backButton = findViewById(R.id.backButton);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Load leaderboard data
        loadLeaderboardData();

        // Setup back button
        backButton.setOnClickListener(v -> finish());
    }

    private void loadLeaderboardData() {
        DBHelper dbHelper = new DBHelper(this);
        List<LeaderboardItem> leaderboardItems = dbHelper.getLeaderboard();

        LeaderboardAdapter adapter = new LeaderboardAdapter(leaderboardItems);
        recyclerView.setAdapter(adapter);
    }
}