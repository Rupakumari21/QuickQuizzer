package com.example.quickquizzer;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.google.firebase.firestore.auth.User;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "QuickQuizzer.db";
    private static final int DATABASE_VERSION = 1;

    // Table names
    private static final String TABLE_USERS = "users";
    private static final String TABLE_QUIZ_HISTORY = "quiz_history";

    // Common column names
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_PASSWORD = "password";

    // Quiz History table columns
    private static final String COLUMN_USER_ID = "user_id";
    private static final String COLUMN_QUIZ_TITLE = "quiz_title";
    private static final String COLUMN_TOTAL_QUESTIONS = "total_questions";
    private static final String COLUMN_CORRECT_ANSWERS = "correct_answers";
    private static final String COLUMN_SCORE = "score";
    private static final String COLUMN_DATE_TIME = "date_time";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create users table
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_EMAIL + " TEXT UNIQUE,"
                + COLUMN_NAME + " TEXT,"
                + COLUMN_PASSWORD + " TEXT"
                + ")";
        db.execSQL(CREATE_USERS_TABLE);

        // Create Quiz History table
        String CREATE_QUIZ_HISTORY_TABLE = "CREATE TABLE " + TABLE_QUIZ_HISTORY + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USER_ID + " TEXT,"
                + COLUMN_QUIZ_TITLE + " TEXT,"
                + COLUMN_TOTAL_QUESTIONS + " INTEGER,"
                + COLUMN_CORRECT_ANSWERS + " INTEGER,"
                + COLUMN_SCORE + " INTEGER,"
                + COLUMN_DATE_TIME + " TEXT"
                + ")";
        db.execSQL(CREATE_QUIZ_HISTORY_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop older tables if existed
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_QUIZ_HISTORY);
        // Create tables again
        onCreate(db);
    }

    // Method to add quiz attempt to history
    public long addQuizHistory(QuizHistory history) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_USER_ID, history.getUserId());
        values.put(COLUMN_QUIZ_TITLE, history.getQuizTitle());
        values.put(COLUMN_TOTAL_QUESTIONS, history.getTotalQuestions());
        values.put(COLUMN_CORRECT_ANSWERS, history.getCorrectAnswers());
        values.put(COLUMN_SCORE, history.getScore());
        values.put(COLUMN_DATE_TIME, history.getDateTime());

        long id = db.insert(TABLE_QUIZ_HISTORY, null, values);
        db.close();
        return id;
    }

    // Method to get quiz history for a specific user
    public List<QuizHistory> getUserQuizHistory(String userId) {
        List<QuizHistory> historyList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_QUIZ_HISTORY +
                " WHERE " + COLUMN_USER_ID + " = ?" +
                " ORDER BY " + COLUMN_DATE_TIME + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, new String[]{userId});

        if (cursor.moveToFirst()) {
            do {
                QuizHistory history = new QuizHistory();
                history.setId(cursor.getInt(cursor.getColumnIndex(COLUMN_ID)));
                history.setUserId(cursor.getString(cursor.getColumnIndex(COLUMN_USER_ID)));
                history.setQuizTitle(cursor.getString(cursor.getColumnIndex(COLUMN_QUIZ_TITLE)));
                history.setTotalQuestions(cursor.getInt(cursor.getColumnIndex(COLUMN_TOTAL_QUESTIONS)));
                history.setCorrectAnswers(cursor.getInt(cursor.getColumnIndex(COLUMN_CORRECT_ANSWERS)));
                history.setScore(cursor.getInt(cursor.getColumnIndex(COLUMN_SCORE)));
                history.setDateTime(cursor.getString(cursor.getColumnIndex(COLUMN_DATE_TIME)));
                historyList.add(history);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return historyList;
    }

    // Method to get user's total score
    public int getUserTotalScore(String userId) {
        int totalScore = 0;
        String selectQuery = "SELECT SUM(" + COLUMN_SCORE + ") as total_score FROM " + TABLE_QUIZ_HISTORY +
                " WHERE " + COLUMN_USER_ID + " = ?";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, new String[]{userId});

        if (cursor.moveToFirst()) {
            totalScore = cursor.getInt(cursor.getColumnIndex("total_score"));
        }
        cursor.close();
        db.close();
        return totalScore;
    }

    public List<LeaderboardItem> getLeaderboard() {
        List<LeaderboardItem> leaderboardItems = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        try {
            String query =
                    "SELECT user_id, SUM(score) as total_score " +
                            "FROM " + TABLE_QUIZ_HISTORY + " " +
                            "GROUP BY user_id " +
                            "ORDER BY total_score DESC";

            Cursor cursor = db.rawQuery(query, null);

            int rank = 1;
            if (cursor.moveToFirst()) {
                do {
                    String userId = cursor.getString(cursor.getColumnIndex("user_id"));
                    int totalScore = cursor.getInt(cursor.getColumnIndex("total_score"));

                    LeaderboardItem item = new LeaderboardItem(
                            userId,  // userId
                            userId,  // using userId as username
                            totalScore,
                            rank++
                    );
                    leaderboardItems.add(item);
                } while (cursor.moveToNext());
            }
            cursor.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            db.close();
        }

        return leaderboardItems;
    }

    @SuppressLint("RestrictedApi")
    public User getUser(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        @SuppressLint("RestrictedApi") User user = null;

        try {
            Cursor cursor = db.query(
                    TABLE_USERS,
                    new String[]{COLUMN_EMAIL, COLUMN_NAME, COLUMN_PASSWORD},
                    COLUMN_EMAIL + "=?",
                    new String[]{email},
                    null, null, null
            );

            if (cursor != null && cursor.moveToFirst()) {
                user = new User(
                        cursor.getString(cursor.getColumnIndex(COLUMN_EMAIL))
                );
                cursor.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            db.close();
        }

        return user;
    }
}
