
package com.ai.chat.e2ee;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class MainActivity extends AppCompatActivity {

    private TextInputLayout emailLayout;
    private TextInputLayout passwordLayout;
    private TextInputLayout phoneLayout;

    private TextInputEditText emailInput;
    private TextInputEditText passwordInput;

    private Button loginButton;
    private Button registerButton;
    private Button sendOtpButton;

    private LinearLayout authCard;
    private View authRoot;
    private View dividerLine;

    private TextView authTitle;
    private TextView authSubtitle;
    private TextView securityMessage;
    private TextView phoneTitle;
    private TextView setupStatus;
    private TextView themeToggleButton;

    private boolean isDarkMode = false;

    private static final String PREFS_NAME = "ai_chat_preferences";
    private static final String DARK_MODE_KEY = "dark_mode";

    private final int VIOLET = Color.rgb(139, 92, 246);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_auth);

        authRoot = findViewById(R.id.authRoot);

        ViewCompat.setOnApplyWindowInsetsListener(
                authRoot,
                (view, windowInsets) -> {

                    Insets systemBars = windowInsets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    view.setPadding(
                            systemBars.left + dp(20),
                            systemBars.top + dp(12),
                            systemBars.right + dp(20),
                            systemBars.bottom + dp(12)
                    );

                    return windowInsets;
                }
        );

        authCard = findViewById(R.id.authCard);
        dividerLine = findViewById(R.id.dividerLine);

        authTitle = findViewById(R.id.authTitle);
        authSubtitle = findViewById(R.id.authSubtitle);
        securityMessage = findViewById(R.id.securityMessage);
        phoneTitle = findViewById(R.id.phoneTitle);
        setupStatus = findViewById(R.id.setupStatus);
        themeToggleButton = findViewById(R.id.themeToggleButton);

        emailLayout = findViewById(R.id.emailLayout);
        passwordLayout = findViewById(R.id.passwordLayout);
        phoneLayout = findViewById(R.id.phoneLayout);

        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);

        loginButton = findViewById(R.id.loginButton);
        registerButton = findViewById(R.id.registerButton);
        sendOtpButton = findViewById(R.id.sendOtpButton);

        SharedPreferences preferences =
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        isDarkMode = preferences.getBoolean(DARK_MODE_KEY, false);

        applyTheme();

        themeToggleButton.setOnClickListener(v -> {

            isDarkMode = !isDarkMode;

            preferences.edit()
                    .putBoolean(DARK_MODE_KEY, isDarkMode)
                    .apply();

            applyTheme();
        });

        loginButton.setOnClickListener(view -> loginWithEmail());

        registerButton.setOnClickListener(view -> registerWithEmail());

        // Phone OTP requires an SMS provider configured in Supabase.
        sendOtpButton.setOnClickListener(view ->
                Toast.makeText(
                        MainActivity.this,
                        "Phone OTP requires SMS provider configuration in Supabase.",
                        Toast.LENGTH_LONG
                ).show()
        );
    }

    private void applyTheme() {

        int backgroundColor;
        int cardColor;
        int primaryTextColor;
        int secondaryTextColor;
        int inputBackgroundColor;
        int messageBackgroundColor;
        int dividerColor;

        if (isDarkMode) {

            backgroundColor = Color.rgb(17, 16, 26);
            cardColor = Color.rgb(29, 25, 43);
            primaryTextColor = Color.rgb(245, 240, 255);
            secondaryTextColor = Color.rgb(190, 178, 218);
            inputBackgroundColor = Color.rgb(42, 36, 57);
            messageBackgroundColor = Color.rgb(55, 43, 79);
            dividerColor = Color.rgb(75, 64, 99);

        } else {

            backgroundColor = Color.rgb(247, 245, 252);
            cardColor = Color.WHITE;
            primaryTextColor = Color.rgb(55, 42, 82);
            secondaryTextColor = Color.rgb(105, 85, 138);
            inputBackgroundColor = Color.rgb(250, 248, 255);
            messageBackgroundColor = Color.rgb(237, 231, 255);
            dividerColor = Color.rgb(220, 214, 245);
        }

        authRoot.setBackgroundColor(backgroundColor);
        authCard.setBackground(createRoundedBackground(cardColor, 24));

        authTitle.setTextColor(primaryTextColor);
        authSubtitle.setTextColor(secondaryTextColor);
        phoneTitle.setTextColor(primaryTextColor);
        setupStatus.setTextColor(secondaryTextColor);

        securityMessage.setTextColor(
                isDarkMode
                        ? Color.rgb(224, 211, 255)
                        : Color.rgb(81, 65, 165)
        );

        securityMessage.setBackground(
                createRoundedBackground(messageBackgroundColor, 16)
        );

        dividerLine.setBackgroundColor(dividerColor);

        // Input styling
        styleInputLayout(emailLayout, primaryTextColor, secondaryTextColor);
        styleInputLayout(passwordLayout, primaryTextColor, secondaryTextColor);
        styleInputLayout(phoneLayout, primaryTextColor, secondaryTextColor);

        emailInput.setTextColor(primaryTextColor);
        passwordInput.setTextColor(primaryTextColor);

        emailInput.setHintTextColor(secondaryTextColor);
        passwordInput.setHintTextColor(secondaryTextColor);

        emailLayout.setBoxBackgroundColor(inputBackgroundColor);
        passwordLayout.setBoxBackgroundColor(inputBackgroundColor);
        phoneLayout.setBoxBackgroundColor(inputBackgroundColor);

        // Primary and outlined buttons
        loginButton.setBackgroundTintList(
                ColorStateList.valueOf(VIOLET)
        );
        loginButton.setTextColor(Color.WHITE);

        registerButton.setTextColor(
                isDarkMode
                        ? Color.rgb(207, 185, 255)
                        : Color.rgb(111, 76, 180)
        );

        registerButton.setBackgroundTintList(
                ColorStateList.valueOf(Color.TRANSPARENT)
        );

        sendOtpButton.setBackgroundTintList(
                ColorStateList.valueOf(
                        isDarkMode
                                ? Color.rgb(76, 59, 111)
                                : Color.rgb(229, 220, 255)
                )
        );

        sendOtpButton.setTextColor(
                isDarkMode ? Color.WHITE : Color.rgb(81, 65, 165)
        );

        themeToggleButton.setText(isDarkMode ? "☀" : "☾");

        themeToggleButton.setTextColor(primaryTextColor);

        themeToggleButton.setBackground(
                createRoundedBackground(
                        isDarkMode
                                ? Color.rgb(55, 44, 79)
                                : Color.rgb(220, 210, 250),
                        24
                )
        );

        getWindow().setStatusBarColor(backgroundColor);
        getWindow().setNavigationBarColor(backgroundColor);

        getWindow().getDecorView().setSystemUiVisibility(
                isDarkMode ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        );
    }

    private void styleInputLayout(
            TextInputLayout layout,
            int textColor,
            int hintColor) {

        layout.setBoxStrokeColor(VIOLET);

        layout.setDefaultHintTextColor(
                ColorStateList.valueOf(hintColor)
        );

        layout.setBoxStrokeWidth(dp(1));
        layout.setBoxStrokeWidthFocused(dp(2));

        layout.setEndIconTintList(
                ColorStateList.valueOf(hintColor)
        );
    }

    private GradientDrawable createRoundedBackground(
            int color,
            int radiusDp) {

        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radiusDp));

        return drawable;
    }

    private int dp(float value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    // Existing email/password login functionality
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

                            Intent intent = new Intent(
                                    MainActivity.this,
                                    HomeActivity.class
                            );

                            intent.putExtra("user_email", email);

                            startActivity(intent);
                            finish();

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

    // Existing registration functionality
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
            String password) {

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
