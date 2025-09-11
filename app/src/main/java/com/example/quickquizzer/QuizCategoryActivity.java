package com.example.quickquizzer;

// QuizCategoryActivity.java

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

//import com.android.car.ui.toolbar.MenuItem;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;


public class QuizCategoryActivity extends AppCompatActivity {
    ImageView mul_choice,true_false,scored_quiz,trivia_quiz,timer_quiz,assessment_quiz;
    CardView mul_choice_button,true_false_button,scored_quiz_button,trivia_quiz_button,timer_quiz_button,assessment_quiz_button;
    //private ListView categoryListView;
    //private String[] categories = {"Science", "History", "General Knowledge", "Mathematics", "Literature"};

    private ImageView backButton;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_category);

        // Initialize back button
        backButton = findViewById(R.id.backButton);

        // Set click listener for back button
        backButton.setOnClickListener(
                v -> finish()
        );


        mul_choice=findViewById(R.id.mul_choice);
        mul_choice.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);
        true_false=findViewById(R.id.true_false);
        true_false.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);
        scored_quiz=findViewById(R.id.scored_quiz);
        scored_quiz.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);
        trivia_quiz=findViewById(R.id.trivia_quiz);
        trivia_quiz.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);
        timer_quiz=findViewById(R.id.timer_quiz);
        timer_quiz.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);
        assessment_quiz=findViewById(R.id.assessment_quiz);
        assessment_quiz.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);

        mul_choice_button=findViewById(R.id.mul_choice_button);
        mul_choice_button.setOnClickListener(v -> startActivity(new Intent(QuizCategoryActivity.this, SelectSubjectActivity.class)));
        mul_choice_button.setOnClickListener(v -> showmulchoice());
        true_false_button=findViewById(R.id.true_false_button);
        //true_false_button.setOnClickListener(v -> startActivity(new Intent(QuizCategoryActivity.this, SelectSubjectActivity.class)));
        true_false_button.setOnClickListener(v -> showtruefalse());
        scored_quiz_button=findViewById(R.id.scored_quiz_button);
        scored_quiz_button.setOnClickListener(v -> showscoredquiz());
        trivia_quiz_button=findViewById(R.id.trivia_quiz_button);
        trivia_quiz_button.setOnClickListener(v -> showtriviaquiz());
        timer_quiz_button=findViewById(R.id.timer_quiz_button);
        //timer_quiz_button.setOnClickListener(v -> startActivity(new Intent(QuizCategoryActivity.this, SelectSubjectActivity.class)));
        timer_quiz_button.setOnClickListener(v -> showtimerquiz());
        assessment_quiz_button=findViewById(R.id.assessment_quiz_button);
        assessment_quiz_button.setOnClickListener(v -> showassessmentquiz());


        // categoryListView = findViewById(R.id.categoryListView);
        //  ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, categories);
        //  categoryListView.setAdapter(adapter);

     /*   categoryListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String selectedCategory = categories[position];
                Intent intent = new Intent(QuizCategoryActivity.this, QuizActivity.class);
                intent.putExtra("CATEGORY", selectedCategory); // Pass the selected category to QuizActivity
                startActivity(intent);
            }
        });

      */
    }

    private void showtimerquiz() {
        QuizActivity.category=5;
        startActivity(new Intent(QuizCategoryActivity.this, SelectSubjectActivity.class));
    }

    private void showmulchoice() {
        QuizActivity.category=1;
        startActivity(new Intent(QuizCategoryActivity.this, SelectSubjectActivity.class));
    }

    private void showtruefalse() {
        QuizActivity.category=2;
        startActivity(new Intent(QuizCategoryActivity.this, SelectSubjectActivity.class));
    }

    private void showscoredquiz() {
        QuizActivity.category=3;
        startActivity(new Intent(QuizCategoryActivity.this, SelectSubjectActivity.class));
    }
    private void showtriviaquiz() {
        QuizActivity.category=4;
        startActivity(new Intent(QuizCategoryActivity.this, SelectSubjectActivity.class));
    }
    private void showassessmentquiz() {
        QuizActivity.category=6;
        startActivity(new Intent(QuizCategoryActivity.this, SelectSubjectActivity.class));
    }
}