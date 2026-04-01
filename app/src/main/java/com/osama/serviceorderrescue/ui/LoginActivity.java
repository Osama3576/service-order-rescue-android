package com.osama.serviceorderrescue.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.osama.serviceorderrescue.data.DemoPreferences;
import com.osama.serviceorderrescue.data.SessionManager;
import com.osama.serviceorderrescue.databinding.ActivityLoginBinding;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        new DemoPreferences(this).applySavedTheme();
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        sessionManager = new SessionManager(this);

        if (sessionManager.isLoggedIn()) {
            openMain();
            return;
        }

        binding.btnFillDemo.setOnClickListener(v -> {
            binding.etEmail.setText("demo@serviceflow.com");
            binding.etPassword.setText("1234");
        });

        binding.btnLogin.setOnClickListener(v -> tryLogin());
    }

    private void tryLogin() {
        String email = binding.etEmail.getText() == null ? "" : binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText() == null ? "" : binding.etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.setError("Enter a valid email");
            return;
        }
        if (password.length() < 4) {
            binding.etPassword.setError("Use at least 4 characters");
            return;
        }

        sessionManager.login(email);
        Toast.makeText(this, "Welcome back", Toast.LENGTH_SHORT).show();
        openMain();
    }

    private void openMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
