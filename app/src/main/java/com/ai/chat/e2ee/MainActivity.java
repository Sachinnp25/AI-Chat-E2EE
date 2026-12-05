package com.ai.chat.e2ee;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class MainActivity extends AppCompatActivity {

    private TextInputLayout emailLayout;
    private TextInputLayout passwordLayout;

    private TextInputEditText emailInput;
    private TextInputEditText passwordInput;

    private Button loginButton;
    private Button registerButton;
    private Button sendOtpButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_auth);

        View rootView = findViewById(android.R.id.content);

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (view, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
            );

            view.setPadding(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    systemBars.bottom
            );

            return windowInsets;
        });

        // Input layouts
        emailLayout = findViewById(R.id.emailLayout);
        passwordLayout = findViewById(R.id.passwordLayout);

        // Input fields
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);

        // Buttons
        loginButton = findViewById(R.id.loginButton);
        registerButton = findViewById(R.id.registerButton);
        sendOtpButton = findViewById(R.id.sendOtpButton);

        // Login using email and password
        loginButton.setOnClickListener(view -> loginWithEmail());

        // Register using email and password
        registerButton.setOnClickListener(view -> registerWithEmail());

        // Phone OTP will work after the Supabase SMS provider is configured.
        sendOtpButton.setOnClickListener(view ->
                Toast.makeText(
                        MainActivity.this,
                        "Phone OTP requires SMS provider configuration in Supabase.",
                        Toast.LENGTH_LONG
                ).show()
        );
    }

    private void loginWithEmail() {
        String email = getInput(emailInput);
        String password = getInput(passwordInput);

        if (!validateEmailPassword(email, password)) {
            return;
        }

        setButtonsEnabled(false);

        AuthRepository.INSTANCE.loginWithEmailAsync(
                email,
                password,
                new AuthCallback() {
                    @Override
                    public void onResult(boolean success, String message) {
                        setButtonsEnabled(true);

                        if (success) {
                            Toast.makeText(
                                    MainActivity.this,
                                    "Login successful!",
                                    Toast.LENGTH_SHORT
                            ).show();
                        } else {
                            Toast.makeText(
                                    MainActivity.this,
                                    message != null
                                            ? message
                                            : "Login failed.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
                }
        );
    }

    private void registerWithEmail() {
        String email = getInput(emailInput);
        String password = getInput(passwordInput);

        if (!validateEmailPassword(email, password)) {
            return;
        }

        setButtonsEnabled(false);

        AuthRepository.INSTANCE.registerWithEmailAsync(
                email,
                password,
                new AuthCallback() {
                    @Override
                    public void onResult(boolean success, String message) {
                        setButtonsEnabled(true);

                        if (success) {
                            Toast.makeText(
                                    MainActivity.this,
                                    "Registration request successful. Check your email if confirmation is required.",
                                    Toast.LENGTH_LONG
                            ).show();
                        } else {
                            Toast.makeText(
                                    MainActivity.this,
                                    message != null
                                            ? message
                                            : "Registration failed.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
                }
        );
    }

    private boolean validateEmailPassword(
            String email,
            String password
    ) {
        boolean valid = true;

        emailLayout.setError(null);
        passwordLayout.setError(null);

        if (email.isEmpty()) {
            emailLayout.setError("Email is required.");
            valid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError("Enter a valid email address.");
            valid = false;
        }

        if (password.isEmpty()) {
            passwordLayout.setError("Password is required.");
            valid = false;
        } else if (password.length() < 6) {
            passwordLayout.setError(
                    "Password must contain at least 6 characters."
            );
            valid = false;
        }

        return valid;
    }

    private String getInput(TextInputEditText input) {
        if (input.getText() == null) {
            return "";
        }

        return input.getText().toString().trim();
    }

    private void setButtonsEnabled(boolean enabled) {
        loginButton.setEnabled(enabled);
        registerButton.setEnabled(enabled);
        sendOtpButton.setEnabled(enabled);
    }
}