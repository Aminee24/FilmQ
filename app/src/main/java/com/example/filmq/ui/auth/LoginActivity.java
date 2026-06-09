package com.example.filmq.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.filmq.MainActivity;
import com.example.filmq.R;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private EditText email, password;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        Button loginBtn = findViewById(R.id.loginBtn);
        TextView goRegister = findViewById(R.id.goRegister);

        auth = FirebaseAuth.getInstance();

        loginBtn.setOnClickListener(v -> {
            String em = email.getText().toString().trim();
            String pw = password.getText().toString().trim();

            if (TextUtils.isEmpty(em)) {
                email.setError("Email is required");
                email.requestFocus();
                return;
            }

            if (TextUtils.isEmpty(pw)) {
                password.setError("Password is required");
                password.requestFocus();
                return;
            }

            auth.signInWithEmailAndPassword(em, pw)
                    .addOnSuccessListener(authResult -> {
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(LoginActivity.this, e.getMessage(), Toast.LENGTH_LONG).show()
                    );
        });

        goRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class))
        );
    }
}