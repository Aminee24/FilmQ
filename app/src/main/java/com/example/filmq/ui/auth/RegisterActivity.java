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

public class RegisterActivity extends AppCompatActivity {

    private EditText email, password;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // FIX: Match the exact IDs from your XML layout
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        Button registerBtn = findViewById(R.id.registerBtn);
        TextView goLogin = findViewById(R.id.goLogin);

        auth = FirebaseAuth.getInstance();

        registerBtn.setOnClickListener(v -> {
            String em = email.getText().toString().trim();
            String pw = password.getText().toString().trim();

            if (TextUtils.isEmpty(em)) {
                email.setError("Email required");
                email.requestFocus();
                return;
            }
            if (TextUtils.isEmpty(pw) || pw.length() < 6) {
                password.setError("Password must be >= 6 characters");
                password.requestFocus();
                return;
            }

            auth.createUserWithEmailAndPassword(em, pw)
                    .addOnSuccessListener(authResult -> {
                        startActivity(new Intent(RegisterActivity.this, MainActivity.class));
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(RegisterActivity.this, e.getMessage(), Toast.LENGTH_LONG).show()
                    );
        });

        // Safe null-check in case the layout textview isn't added yet
        if (goLogin != null) {
            goLogin.setOnClickListener(v -> finish());
        }
    }
}