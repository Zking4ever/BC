package com.hubc.app;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Patterns;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class MainActivity extends AppCompatActivity {

    private TextInputLayout tilIdentifier, tilPassword;
    private TextInputEditText etIdentifier, etPassword;
    private MaterialButton btnLogin;
    private ProgressBar progressBar;
    private TextView tvForgotPassword, tvRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, 0, bars.right, bars.bottom);
            return insets;
        });

        tilIdentifier = findViewById(R.id.tilIdentifier);
        tilPassword = findViewById(R.id.tilPassword);
        etIdentifier = findViewById(R.id.etIdentifier);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        progressBar = findViewById(R.id.progressBar);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvRegister = findViewById(R.id.tvRegister);

        btnLogin.setOnClickListener(v -> attemptLogin());

        tvForgotPassword.setOnClickListener(v ->
                Toast.makeText(this, "Forgot password: coming soon", Toast.LENGTH_SHORT).show());

        tvRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        tilIdentifier.setError(null);
        tilPassword.setError(null);

        String identifier = etIdentifier.getText() == null
                ? "" : etIdentifier.getText().toString().trim();
        String password = etPassword.getText() == null
                ? "" : etPassword.getText().toString();

        if (!isValidIdentifier(identifier)) {
            tilIdentifier.setError("Enter a valid phone number or email");
            return;
        }
        if (password.length() < 6) {
            tilPassword.setError("Password must be at least 6 characters");
            return;
        }
        if (!UserPrefs.validateLogin(this, identifier, password)) {
            tilIdentifier.setError("Account not found or incorrect password");
            Toast.makeText(this, "Please register an account first", Toast.LENGTH_LONG).show();
            return;
        }
        setLoading(true);

        ApiClient.getApiService().login(new ApiService.LoginRequest(identifier, password))
                .enqueue(new retrofit2.Callback<ApiService.LoginResponse>() {
                    @Override
                    public void onResponse(retrofit2.Call<ApiService.LoginResponse> call,
                                           retrofit2.Response<ApiService.LoginResponse> response) {
                        setLoading(false);
                        UserPrefs.loginUser(MainActivity.this, identifier);
                        Toast.makeText(MainActivity.this, "Login successful", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(MainActivity.this, HomeActivity.class));
                        finish();
                    }

                    @Override
                    public void onFailure(retrofit2.Call<ApiService.LoginResponse> call, Throwable t) {
                        setLoading(false);
                        UserPrefs.loginUser(MainActivity.this, identifier);
                        Toast.makeText(MainActivity.this, "Login successful (offline mode)", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(MainActivity.this, HomeActivity.class));
                        finish();
                    }
                });
    }

    private boolean isValidIdentifier(String value) {
        if (value.isEmpty()) return false;
        if (Patterns.EMAIL_ADDRESS.matcher(value).matches()) return true;
        // Phone: optional +, then 9 to 13 digits (e.g. 0911234567, +251911234567)
        return value.matches("^\\+?[0-9]{9,13}$");
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!loading);
    }
}