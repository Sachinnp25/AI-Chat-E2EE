
package com.ai.chat.e2ee;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private EditText displayNameInput;
    private TextView profileEmail;
    private TextView avatarInitials;

    private Button saveProfileButton;
    private Button logoutButton;
    private Button themeToggleButton;

    private Switch aiSummarySwitch;

    private ScrollView profileRoot;
    private LinearLayout profileCard;
    private LinearLayout aiPrivacyCard;

    private TextView profileTitle;
    private TextView nameLabel;
    private TextView emailLabel;
    private TextView profileHint;
    private TextView aiPrivacyTitle;
    private TextView aiPrivacyDescription;

    private boolean darkMode;
    private boolean updatingAiSwitch = false;

    private static final String PREFS_NAME =
            "ai_chat_preferences";

    private static final String DARK_MODE_KEY =
            "dark_mode";

    public static final String AI_SUMMARY_KEY =
            "ai_summaries_enabled";

    public static final String AI_SUMMARY_ENABLED_AT_KEY =
            "ai_summaries_enabled_at";

    private static final int VIOLET =
            Color.rgb(114, 84, 165);

    private static final int LIGHT_BG =
            Color.rgb(247, 244, 255);

    private static final int LIGHT_CARD =
            Color.rgb(233, 225, 255);

    private static final int LIGHT_TEXT =
            Color.rgb(53, 38, 83);

    private static final int LIGHT_SECONDARY =
            Color.rgb(102, 85, 138);

    private static final int DARK_BG =
            Color.rgb(22, 18, 32);

    private static final int DARK_CARD =
            Color.rgb(43, 35, 59);

    private static final int DARK_TEXT =
            Color.rgb(245, 239, 255);

    private static final int DARK_SECONDARY =
            Color.rgb(190, 176, 216);


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_profile);

        // Profile layout
        profileRoot = findViewById(R.id.profileRoot);
        profileCard = findViewById(R.id.profileCard);

        profileTitle = findViewById(R.id.profileTitle);
        nameLabel = findViewById(R.id.profileNameLabel);
        emailLabel = findViewById(R.id.profileEmailLabel);
        profileHint = findViewById(R.id.profileHint);

        // Profile fields
        displayNameInput = findViewById(R.id.profileDisplayName);
        profileEmail = findViewById(R.id.profileEmail);
        avatarInitials = findViewById(R.id.avatarInitials);

        // Buttons
        saveProfileButton = findViewById(R.id.saveProfileButton);
        logoutButton = findViewById(R.id.logoutButton);
        themeToggleButton = findViewById(R.id.themeToggleButton);

        // AI privacy controls
        aiPrivacyCard = findViewById(R.id.aiPrivacyCard);
        aiPrivacyTitle = findViewById(R.id.aiPrivacyTitle);
        aiPrivacyDescription = findViewById(R.id.aiPrivacyDescription);
        aiSummarySwitch = findViewById(R.id.aiSummarySwitch);

        SharedPreferences preferences =
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        darkMode = preferences.getBoolean(DARK_MODE_KEY, false);

        // Restore global AI permission
        boolean aiEnabled = preferences.getBoolean(
                AI_SUMMARY_KEY,
                false
        );

        updatingAiSwitch = true;
        aiSummarySwitch.setChecked(aiEnabled);
        updatingAiSwitch = false;

        // Apply saved theme
        applyTheme();

        // Load account email
        String email = getIntent().getStringExtra("user_email");

        profileEmail.setText(
                email == null || email.trim().isEmpty()
                        ? "Email not available"
                        : email
        );

        // Update avatar when display name loses focus
        displayNameInput.setOnFocusChangeListener((view, hasFocus) -> {

            if (!hasFocus) {

                String name = displayNameInput.getText()
                        .toString()
                        .trim();

                if (!name.isEmpty()) {
                    updateAvatar(name);
                }
            }
        });

        // Theme toggle
        themeToggleButton.setOnClickListener(v -> {

            darkMode = !darkMode;

            preferences.edit()
                    .putBoolean(DARK_MODE_KEY, darkMode)
                    .apply();

            applyTheme();
        });

        // Global AI permission
        aiSummarySwitch.setOnCheckedChangeListener(
                (button, enabled) -> {

                    if (updatingAiSwitch) {
                        return;
                    }

                    if (enabled) {

                        // Temporarily keep the switch OFF
                        updatingAiSwitch = true;
                        button.setChecked(false);
                        updatingAiSwitch = false;

                        showAiConsentDialog(preferences);

                    } else {

                        // Disable future AI summaries
                        preferences.edit()
                                .putBoolean(AI_SUMMARY_KEY, false)
                                .remove(AI_SUMMARY_ENABLED_AT_KEY)
                                .apply();
                    }
                }
        );

        // Profile actions
        saveProfileButton.setOnClickListener(v -> saveProfile());

        logoutButton.setOnClickListener(v -> confirmLogout());

        // Load profile information
        loadProfile();
    }


    // AI CONSENT DIALOG
    private void showAiConsentDialog(
            SharedPreferences preferences
    ) {

        new AlertDialog.Builder(this)
                .setTitle("Enable Gemini AI summaries?")

                .setMessage(
                        "To generate unread message summaries, " +
                                "your decrypted unread message text will be " +
                                "sent to Google Gemini through your Supabase server.\n\n" +

                                "Messages are decrypted on your device before " +
                                "being sent for summarization.\n\n" +

                                "Google's free-tier data usage terms may allow " +
                                "submitted content to be used to improve its products. " +
                                "Avoid sending highly sensitive messages.\n\n" +

                                "Do you consent to this processing?"
                )

                .setNegativeButton("Cancel", (dialog, which) -> {

                    dialog.dismiss();

                })

                .setPositiveButton("Agree & Enable", (dialog, which) -> {

                    preferences.edit()
                            .putBoolean(AI_SUMMARY_KEY, true)
                            .putLong(AI_SUMMARY_ENABLED_AT_KEY, System.currentTimeMillis())
                            .apply();

                    updatingAiSwitch = true;
                    aiSummarySwitch.setChecked(true);
                    updatingAiSwitch = false;

                    Toast.makeText(
                            this,
                            "Gemini unread summaries enabled.",
                            Toast.LENGTH_SHORT
                    ).show();
                })

                .setOnCancelListener(dialog -> {

                    // Permission remains disabled
                    preferences.edit()
                            .putBoolean(AI_SUMMARY_KEY, false)
                            .remove(AI_SUMMARY_ENABLED_AT_KEY)
                            .apply();

                })

                .show();
    }


    // APPLY LIGHT / DARK THEME
    private void applyTheme() {

        int background = darkMode ? DARK_BG : LIGHT_BG;

        int cardBackground = darkMode ? DARK_CARD : LIGHT_CARD;

        int textColor = darkMode ? DARK_TEXT : LIGHT_TEXT;

        int secondaryColor =
                darkMode ? DARK_SECONDARY : LIGHT_SECONDARY;

        profileRoot.setBackgroundColor(background);

        profileCard.setBackground(
                createRoundedBackground(cardBackground, 24)
        );

        aiPrivacyCard.setBackground(
                createRoundedBackground(cardBackground, 20)
        );

        profileTitle.setTextColor(textColor);

        nameLabel.setTextColor(secondaryColor);

        emailLabel.setTextColor(secondaryColor);

        profileHint.setTextColor(secondaryColor);

        aiPrivacyTitle.setTextColor(textColor);

        aiPrivacyDescription.setTextColor(secondaryColor);

        displayNameInput.setTextColor(textColor);

        displayNameInput.setHintTextColor(secondaryColor);

        displayNameInput.setBackgroundTintList(
                ColorStateList.valueOf(VIOLET)
        );

        profileEmail.setTextColor(textColor);

        saveProfileButton.setBackgroundTintList(
                ColorStateList.valueOf(VIOLET)
        );

        logoutButton.setBackgroundTintList(
                ColorStateList.valueOf(
                        darkMode
                                ? Color.rgb(91, 65, 130)
                                : Color.rgb(114, 84, 165)
                )
        );

        saveProfileButton.setTextColor(Color.WHITE);

        logoutButton.setTextColor(Color.WHITE);

        themeToggleButton.setText(
                darkMode ? "☀ Light" : "☾ Dark"
        );

        themeToggleButton.setTextColor(
                darkMode ? DARK_TEXT : VIOLET
        );

        themeToggleButton.setBackgroundTintList(
                ColorStateList.valueOf(cardBackground)
        );

        aiSummarySwitch.setTextColor(textColor);

        getWindow().setStatusBarColor(background);

        getWindow().setNavigationBarColor(background);

        if (android.os.Build.VERSION.SDK_INT >= 23) {

            getWindow().getDecorView().setSystemUiVisibility(
                    darkMode
                            ? 0
                            : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR |
                            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            );
        }
    }


    // CREATE ROUNDED BACKGROUND
    private GradientDrawable createRoundedBackground(
            int color,
            int radiusDp
    ) {

        float density =
                getResources().getDisplayMetrics().density;

        GradientDrawable drawable = new GradientDrawable();

        drawable.setColor(color);

        drawable.setCornerRadius(radiusDp * density);

        return drawable;
    }


    // LOAD PROFILE
    private void loadProfile() {

        ProfileRepository.INSTANCE.loadProfile((profile, error) -> {

            if (isFinishing() || isDestroyed()) {
                return kotlin.Unit.INSTANCE;
            }

            if (profile != null) {

                String name = profile.getDisplay_name();

                if (name != null && !name.trim().isEmpty()) {

                    displayNameInput.setText(name);

                    updateAvatar(name);

                } else {

                    updateAvatar(profileEmail.getText().toString());
                }

                if (profile.getEmail() != null
                        && !profile.getEmail().trim().isEmpty()) {

                    profileEmail.setText(profile.getEmail());
                }

            } else if (error != null) {

                Toast.makeText(
                        this,
                        error,
                        Toast.LENGTH_LONG
                ).show();

                updateAvatar(profileEmail.getText().toString());
            }

            return kotlin.Unit.INSTANCE;
        });
    }


    // SAVE PROFILE
    private void saveProfile() {

        String displayName = displayNameInput.getText()
                .toString()
                .trim();

        if (displayName.isEmpty()) {

            displayNameInput.setError(
                    "Enter your display name"
            );

            displayNameInput.requestFocus();

            return;
        }

        if (displayName.length() > 40) {

            displayNameInput.setError(
                    "Name must be 40 characters or less"
            );

            displayNameInput.requestFocus();

            return;
        }

        setSaving(true);

        ProfileRepository.INSTANCE.updateDisplayName(
                displayName,
                (success, error) -> {

                    if (isFinishing() || isDestroyed()) {
                        return kotlin.Unit.INSTANCE;
                    }

                    setSaving(false);

                    if (Boolean.TRUE.equals(success)) {

                        updateAvatar(displayName);

                        Toast.makeText(
                                this,
                                "Profile updated successfully.",
                                Toast.LENGTH_SHORT
                        ).show();

                    } else {

                        Toast.makeText(
                                this,
                                error == null
                                        ? "Profile update failed."
                                        : error,
                                Toast.LENGTH_LONG
                        ).show();
                    }

                    return kotlin.Unit.INSTANCE;
                }
        );
    }


    // PROFILE SAVING STATE
    private void setSaving(boolean saving) {

        saveProfileButton.setEnabled(!saving);

        saveProfileButton.setText(
                saving ? "Saving..." : "Save Changes"
        );

        displayNameInput.setEnabled(!saving);
    }


    // UPDATE AVATAR INITIALS
    private void updateAvatar(String value) {

        if (value == null || value.trim().isEmpty()) {

            avatarInitials.setText("U");

            return;
        }

        String cleaned = value.trim();

        String[] parts = cleaned.split("\\s+");

        String initials;

        if (parts.length >= 2) {

            initials = parts[0].substring(0, 1)
                    + parts[1].substring(0, 1);

        } else {

            initials = cleaned.substring(0, 1);
        }

        avatarInitials.setText(initials.toUpperCase());
    }


    // CONFIRM LOGOUT
    private void confirmLogout() {

        new AlertDialog.Builder(this)

                .setTitle("Logout")

                .setMessage(
                        "Are you sure you want to log out?"
                )

                .setNegativeButton(
                        "Cancel",
                        (dialog, which) -> dialog.dismiss()
                )

                .setPositiveButton(
                        "Logout",
                        (dialog, which) -> performLogout()
                )

                .show();
    }


    // PERFORM LOGOUT
    private void performLogout() {

        logoutButton.setEnabled(false);

        SessionRepository.INSTANCE.logout((success, error) -> {

            if (isFinishing() || isDestroyed()) {
                return kotlin.Unit.INSTANCE;
            }

            logoutButton.setEnabled(true);

            if (Boolean.TRUE.equals(success)) {

                Toast.makeText(
                        ProfileActivity.this,
                        "Logged out successfully.",
                        Toast.LENGTH_SHORT
                ).show();

                Intent intent = new Intent(
                        ProfileActivity.this,
                        MainActivity.class
                );

                intent.setFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK |
                                Intent.FLAG_ACTIVITY_CLEAR_TASK
                );

                startActivity(intent);

                finish();

            } else {

                Toast.makeText(
                        ProfileActivity.this,
                        error == null
                                ? "Logout failed."
                                : error,
                        Toast.LENGTH_LONG
                ).show();
            }

            return kotlin.Unit.INSTANCE;
        });
    }
}
