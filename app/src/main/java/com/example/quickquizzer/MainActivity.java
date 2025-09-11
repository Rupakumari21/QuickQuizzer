package com.example.quickquizzer;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.util.TypedValue;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.LinearInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {
    ImageView logo,back_anim;
    TextView dev_name,dev_name2;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        logo=findViewById(R.id.logo);
        back_anim=findViewById(R.id.back_anim);
        dev_name=findViewById(R.id.dev_name);
        dev_name2=findViewById(R.id.dev_name2);
        Animation animation = AnimationUtils.loadAnimation(getBaseContext(), R.anim.loop_rotate);
        animation.setInterpolator(new LinearInterpolator());
        animation.setRepeatCount(Animation.INFINITE);
        animation.setDuration(1400);
        back_anim.startAnimation(animation);

        Typeface typeface = ResourcesCompat.getFont(this, R.font.montserrat_bold);
        dev_name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        dev_name.setTypeface(typeface);
        dev_name2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        dev_name2.setTypeface(typeface);
        logo.setOnClickListener(v -> login());
        new Handler().postDelayed(() -> {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        }, 5000);
    }
    private void login() {
        startActivity(new Intent(MainActivity.this, LoginActivity.class));
        finish();
    }
}