package com.example.quickquizzer;



import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;


public class SelectSubjectActivity extends AppCompatActivity {
    private ImageView backButton;
    CardView soft_eng,os,dbms,clang,cn,android,ds;
    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_subject);

        // Initialize back button
        backButton = findViewById(R.id.backButton);

        // Set click listener for back button
        backButton.setOnClickListener(
                v -> finish()
        );
        // Set click listeners for each card
        soft_eng=findViewById(R.id.soft_eng);
        os=findViewById(R.id.os);
        dbms=findViewById(R.id.dbms);
        clang=findViewById(R.id.clang);
        cn=findViewById(R.id.cn);
        android=findViewById(R.id.android);
        ds=findViewById(R.id.ds);
        soft_eng.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                QuizActivity.subject=0;
                startActivity(new Intent(SelectSubjectActivity.this,QuizActivity.class));
            }
        });
        os.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                QuizActivity.subject=1;
                startActivity(new Intent(SelectSubjectActivity.this,QuizActivity.class));
            }
        });
        dbms.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                QuizActivity.subject=2;
                startActivity(new Intent(SelectSubjectActivity.this,QuizActivity.class));
            }
        });
        clang.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                QuizActivity.subject=3;
                startActivity(new Intent(SelectSubjectActivity.this,QuizActivity.class));
            }
        });
        cn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                QuizActivity.subject=4;
                startActivity(new Intent(SelectSubjectActivity.this,QuizActivity.class));
            }
        });
        android.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                QuizActivity.subject=5;
                startActivity(new Intent(SelectSubjectActivity.this,QuizActivity.class));
            }
        });
        //soft_eng.setOnClickListener(v -> startActivity(new Intent(SelectSubjectActivity.this, QuizActivity.class)));
        ds.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                QuizActivity.subject=6;
                startActivity(new Intent(SelectSubjectActivity.this,QuizActivity.class));
            }
        });

    }
}