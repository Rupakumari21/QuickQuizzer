package com.example.quickquizzer;

public class LeaderboardItem {
    private String userId;
    private String username;
    private int totalScore;
    private int rank;

    public LeaderboardItem(String userId, String username, int totalScore, int rank) {
        this.userId = userId;
        this.username = username;
        this.totalScore = totalScore;
        this.rank = rank;
    }

    // Getters
    public String getUserId() { return userId; }
    public String getUsername() { return username; }
    public int getTotalScore() { return totalScore; }
    public int getRank() { return rank; }
}