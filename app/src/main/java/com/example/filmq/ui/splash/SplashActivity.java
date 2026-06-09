package com.example.filmq.ui.splash;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

import com.example.filmq.MainActivity;
import com.example.filmq.R;
import com.example.filmq.ui.auth.LoginActivity;
import com.google.firebase.auth.FirebaseAuth;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_splash);

        new Handler().postDelayed(() -> {

            FirebaseAuth auth = FirebaseAuth.getInstance();

            if (auth.getCurrentUser() != null) {
                // user already logged in
                startActivity(new Intent(this, MainActivity.class));
            } else {
                // user not logged in
                startActivity(new Intent(this, LoginActivity.class));
            }

            finish();

        }, 2000);
    }
}