
package com.ai.chat.e2ee;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class HomeActivity extends AppCompatActivity {

    private RecentChatAdapter adapter;
    private RecyclerView recentChatsRecyclerView;
    private ProgressBar loadingProgress;
    private TextView emptyText;

    private View homeRoot;
    private LinearLayout homeHeader;
    private TextView appName;
    private TextView appSubtitle;
    private TextView welcomeText;
    private TextView recentChatsTitle;
    private TextView recentChatsSubtitle;
    private Button findPeopleButton;
    private Button profileButton;
    private Button themeToggleButton;

    private String email;
    private boolean darkMode;

    private static final String PREFS_NAME = "ai_chat_preferences";
    private static final String KEY_DARK_MODE = "dark_mode";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        email = getIntent().getStringExtra("user_email");

        SharedPreferences preferences =
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        darkMode = preferences.getBoolean(KEY_DARK_MODE, false);

        homeRoot = findViewById(R.id.homeRoot);
        homeHeader = findViewById(R.id.homeHeader);

        appName = findViewById(R.id.appName);
        appSubtitle = findViewById(R.id.appSubtitle);
        welcomeText = findViewById(R.id.welcomeText);

        recentChatsTitle = findViewById(R.id.recentChatsTitle);
        recentChatsSubtitle = findViewById(R.id.recentChatsSubtitle);

        findPeopleButton = findViewById(R.id.findPeopleButton);
        profileButton = findViewById(R.id.profileButton);
        themeToggleButton = findViewById(R.id.themeToggleButton);

        recentChatsRecyclerView =
                findViewById(R.id.recentChatsRecyclerView);

        loadingProgress = findViewById(R.id.loadingProgress);
        emptyText = findViewById(R.id.emptyText);

        String displayEmail =
                email == null || email.trim().isEmpty()
                        ? "there"
                        : email;

        welcomeText.setText("Welcome back,\n" + displayEmail);

        recentChatsRecyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new RecentChatAdapter(this::openChat);
        recentChatsRecyclerView.setAdapter(adapter);

        themeToggleButton.setOnClickListener(v -> toggleTheme());

        findPeopleButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    HomeActivity.this,
                    UsersActivity.class
            );

            intent.putExtra("user_email", email);
            startActivity(intent);
        });

        profileButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    HomeActivity.this,
                    ProfileActivity.class
            );

            intent.putExtra("user_email", email);
            startActivity(intent);
        });

        applyTheme();

        // Register this account's public identity key.
        IdentityKeyRepository.INSTANCE.registerPublicKey(
                (success, error) -> {
                    if (!success) {
                        Toast.makeText(
                                HomeActivity.this,
                                "Key registration failed: " + error,
                                Toast.LENGTH_LONG
                        ).show();
                    }

                    return kotlin.Unit.INSTANCE;
                }
        );
    }

    private void toggleTheme() {
        darkMode = !darkMode;

        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_DARK_MODE, darkMode)
                .apply();

        applyTheme();
    }

    private void applyTheme() {

        int backgroundColor = Color.parseColor(
                darkMode ? "#11101A" : "#F7F5FC"
        );

        int headerColor = Color.parseColor(
                darkMode ? "#211A35" : "#EDE7FF"
        );

        int primaryText = Color.parseColor(
                darkMode ? "#F5F0FF" : "#241A38"
        );

        int secondaryText = Color.parseColor(
                darkMode ? "#B7AACF" : "#776C8B"
        );

        int violet = Color.parseColor("#8B5CF6");

        int softButton = Color.parseColor(
                darkMode ? "#302444" : "#E9E1FA"
        );

        homeRoot.setBackgroundColor(backgroundColor);
        homeHeader.setBackgroundColor(headerColor);

        appName.setTextColor(primaryText);
        appSubtitle.setTextColor(secondaryText);
        welcomeText.setTextColor(primaryText);
        recentChatsTitle.setTextColor(primaryText);
        recentChatsSubtitle.setTextColor(secondaryText);
        emptyText.setTextColor(secondaryText);

        findPeopleButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(violet)
        );

        findPeopleButton.setTextColor(Color.WHITE);

        profileButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(softButton)
        );

        profileButton.setTextColor(
                darkMode ? primaryText : Color.parseColor("#6841B8")
        );

        themeToggleButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(softButton)
        );

        themeToggleButton.setTextColor(primaryText);

        themeToggleButton.setText(
                darkMode ? "☀ Light" : "☾ Dark"
        );

        loadingProgress.setIndeterminateTintList(
                android.content.res.ColorStateList.valueOf(violet)
        );

        adapter.setDarkMode(darkMode);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecentChats();
    }

    private void loadRecentChats() {

        loadingProgress.setVisibility(View.VISIBLE);
        emptyText.setVisibility(View.GONE);

        RecentChatsRepository.INSTANCE.loadRecentChats(
                (chats, error) -> {

                    loadingProgress.setVisibility(View.GONE);

                    if (isFinishing() || isDestroyed()) {
                        return kotlin.Unit.INSTANCE;
                    }

                    if (error != null) {

                        Toast.makeText(
                                HomeActivity.this,
                                error,
                                Toast.LENGTH_LONG
                        ).show();

                        emptyText.setText(
                                "Unable to load conversations.\nPlease try again."
                        );

                        emptyText.setVisibility(View.VISIBLE);

                    } else if (chats != null) {

                        adapter.setChats(chats);

                        if (chats.isEmpty()) {

                            emptyText.setText(
                                    "No conversations yet.\n\n" +
                                            "Find people and start your first private chat."
                            );

                            emptyText.setVisibility(View.VISIBLE);

                        } else {
                            emptyText.setVisibility(View.GONE);
                        }
                    }

                    return kotlin.Unit.INSTANCE;
                }
        );
    }

    private void openChat(RecentChatItem item) {

        Intent intent = new Intent(
                HomeActivity.this,
                ChatActivity.class
        );

        intent.putExtra(
                "conversation_id",
                item.getConversationId()
        );

        intent.putExtra(
                "other_user_id",
                item.getOtherUserId()
        );

        intent.putExtra(
                "user_name",
                item.getUserName()
        );

        startActivity(intent);
    }
}
