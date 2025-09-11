package com.example.quickquizzer;


import android.animation.ObjectAnimator;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

public class LoginActivity extends AppCompatActivity {
    private EditText emailEditText, passwordEditText;
    private FirebaseAuthService authService;
    private Handler handler = new Handler();
    private Runnable rippleRunnable;
    Button loginButton,signupButton,guestButton;
    private ImageView lightBeam,lightBeam2,lightBeam3;
    String userEmail="guest";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        emailEditText = findViewById(R.id.email);
        passwordEditText = findViewById(R.id.password);
        loginButton = findViewById(R.id.loginButton);
        signupButton = findViewById(R.id.signupButton); // Button to navigate to SignupActivity
        guestButton = findViewById(R.id.guestButton);
        authService = new FirebaseAuthService();

        lightBeam = findViewById(R.id.lightBeam);
        lightBeam2 = findViewById(R.id.lightBeam2);
        lightBeam3 = findViewById(R.id.lightBeam3);

        Typeface typeface = ResourcesCompat.getFont(this, R.font.montserrat_bold);
        /*emailEditText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        emailEditText.setTypeface(typeface);*/

        emailEditText.addTextChangedListener(new TextWatcher() {
            boolean hint;
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if(s.length() == 0) {
                    // no text, hint is visible
                    hint = true;
                    emailEditText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
                    emailEditText.setTypeface(typeface); // setting the font
                } else if(hint) {
                    // no hint, text is visible
                    hint = false;
                    emailEditText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                    emailEditText.setTypeface(typeface); // setting the font
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        loginButton.setOnClickListener(v -> loginUser(v));
        signupButton.setOnClickListener(v -> startActivity(new Intent(LoginActivity.this, SignupActivity.class)));
        guestButton.setOnClickListener(v -> loginQuiz(v));


        // Start the light beam animation
        startLightBeamAnimation();

    }

    private void startLightBeamAnimation() {
        lightBeam.setVisibility(View.VISIBLE); // Make the light beam visible
        Animation lightBeamAnimation = AnimationUtils.loadAnimation(this, R.anim.light_beam_animation);
        lightBeam.startAnimation(lightBeamAnimation);
        lightBeam2.startAnimation(lightBeamAnimation);
        lightBeam3.startAnimation(lightBeamAnimation);
    }
    /*private void startLightEffectAnimation() {
        Animation lightEffectAnimation = AnimationUtils.loadAnimation(this, R.anim.light_effect_animation);
        loginButton.startAnimation(lightEffectAnimation);
    }*/

   /* private void startGlowAnimation(View view) {
        // Load the glow animation
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.1f);
        scaleX.setDuration(500);
        scaleY.setDuration(500);
        scaleX.setRepeatCount(ObjectAnimator.INFINITE);
        scaleY.setRepeatCount(ObjectAnimator.INFINITE);
        scaleX.setRepeatMode(ObjectAnimator.REVERSE);
        scaleY.setRepeatMode(ObjectAnimator.REVERSE);

        // Start the animation
        scaleX.start();
        scaleY.start();
    }*/


    private void loginQuiz(View v) {
        //Animation scaleAnimation = AnimationUtils.loadAnimation(this, R.anim.button_scale);
        //v.startAnimation(scaleAnimation);
        // Store user data in SharedPreferences
        // Dummy user data after successful login
        String username = "Guest";
        String email = "guest@quickquizzer.com";
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("username", username);
        editor.putString("email", email);
        editor.apply();

        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
        intent.putExtra("USER_EMAIL", email);
        startActivity(intent);
        finish();
        //startActivity(new Intent(LoginActivity.this, QuizCategoryActivity.class));
        //finish();
    }

    private void loginUser(View v) {
        //Animation scaleAnimation = AnimationUtils.loadAnimation(this, R.anim.button_scale2);
        //v.startAnimation(scaleAnimation);
        String username = emailEditText.getText().toString();
        String email = emailEditText.getText().toString();
        String password = passwordEditText.getText().toString();
        if(!email.equals("") && !password.equals("")) {
            authService.login(email, password, task -> {
                if (task.isSuccessful()) {
                    // Navigate to QuizActivity


                    SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString("username", username);
                    editor.putString("email", email);
                    editor.apply();

                    Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                    intent.putExtra("USER_EMAIL", email);
                    startActivity(intent);
                    finish();
                    //startActivity(new Intent(LoginActivity.this, QuizCategoryActivity.class));
                    //  finish();
                } else {
                    Toast.makeText(LoginActivity.this, "Login Failed", Toast.LENGTH_SHORT).show();
                }
            });
        }
        else {
            Toast.makeText(LoginActivity.this, "Please fill email id and password", Toast.LENGTH_SHORT).show();
        }

    }
}