
package com.ai.chat.e2ee;

import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class UsersActivity extends AppCompatActivity {

    private UserAdapter adapter;

    private EditText searchInput;
    private ProgressBar loadingProgress;

    private TextView emptyText;
    private TextView screenTitle;
    private TextView screenSubtitle;
    private TextView themeToggleButton;

    private View usersRoot;

    private List<UserProfile> allUsers = new ArrayList<>();

    private String currentEmail = "";

    private boolean isDarkMode = false;

    private static final String PREFS_NAME = "ai_chat_preferences";
    private static final String DARK_MODE_KEY = "dark_mode";

    private final int VIOLET = Color.rgb(139, 92, 246);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_users);

        currentEmail = getIntent().getStringExtra("user_email");

        if (currentEmail == null) {
            currentEmail = "";
        }

        usersRoot = findViewById(R.id.usersRoot);

        screenTitle = findViewById(R.id.usersTitle);
        screenSubtitle = findViewById(R.id.usersSubtitle);
        themeToggleButton = findViewById(R.id.themeToggleButton);

        searchInput = findViewById(R.id.searchInput);
        loadingProgress = findViewById(R.id.loadingProgress);
        emptyText = findViewById(R.id.emptyText);

        RecyclerView recyclerView =
                findViewById(R.id.usersRecyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new UserAdapter(this, user -> {

            ConversationRepository.INSTANCE.getOrCreateConversation(
                    user.getId(),
                    (conversationId, error) -> {

                        if (error != null) {

                            Toast.makeText(
                                    this,
                                    error,
                                    Toast.LENGTH_LONG
                            ).show();

                        } else {

                            Intent intent = new Intent(
                                    UsersActivity.this,
                                    ChatActivity.class
                            );

                            intent.putExtra(
                                    "conversation_id",
                                    conversationId
                            );

                            intent.putExtra(
                                    "other_user_id",
                                    user.getId()
                            );

                            intent.putExtra(
                                    "user_name",
                                    user.getDisplay_name()
                            );

                            startActivity(intent);
                        }

                        return kotlin.Unit.INSTANCE;
                    }
            );
        });

        recyclerView.setAdapter(adapter);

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

        loadUsers();

        searchInput.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count) {

                filterUsers(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void applyTheme() {

        int backgroundColor;
        int primaryTextColor;
        int secondaryTextColor;
        int searchBackgroundColor;

        if (isDarkMode) {

            backgroundColor = Color.rgb(17, 16, 26);
            primaryTextColor = Color.rgb(245, 240, 255);
            secondaryTextColor = Color.rgb(190, 178, 218);
            searchBackgroundColor = Color.rgb(42, 36, 57);

        } else {

            backgroundColor = Color.rgb(247, 245, 252);
            primaryTextColor = Color.rgb(55, 42, 82);
            secondaryTextColor = Color.rgb(105, 85, 138);
            searchBackgroundColor = Color.WHITE;
        }

        usersRoot.setBackgroundColor(backgroundColor);

        screenTitle.setTextColor(primaryTextColor);
        screenSubtitle.setTextColor(secondaryTextColor);
        emptyText.setTextColor(secondaryTextColor);

        searchInput.setTextColor(primaryTextColor);
        searchInput.setHintTextColor(secondaryTextColor);

        GradientDrawable searchBackground = new GradientDrawable();
        searchBackground.setColor(searchBackgroundColor);
        searchBackground.setCornerRadius(dp(16));

        searchInput.setBackground(searchBackground);

        searchInput.setCompoundDrawableTintList(
                ColorStateList.valueOf(secondaryTextColor)
        );

        loadingProgress.setIndeterminateTintList(
                ColorStateList.valueOf(VIOLET)
        );

        themeToggleButton.setText(isDarkMode ? "☀" : "☾");
        themeToggleButton.setTextColor(primaryTextColor);

        GradientDrawable toggleBackground = new GradientDrawable();

        toggleBackground.setColor(
                isDarkMode
                        ? Color.rgb(55, 44, 79)
                        : Color.rgb(220, 210, 250)
        );

        toggleBackground.setCornerRadius(dp(24));

        themeToggleButton.setBackground(toggleBackground);

        adapter.setDarkMode(isDarkMode);

        getWindow().setStatusBarColor(backgroundColor);
        getWindow().setNavigationBarColor(backgroundColor);

        getWindow().getDecorView().setSystemUiVisibility(
                isDarkMode ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        );
    }

    private int dp(float value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    private void loadUsers() {

        loadingProgress.setVisibility(View.VISIBLE);
        emptyText.setVisibility(View.GONE);

        UsersRepository.INSTANCE.getUsers((users, error) -> {

            loadingProgress.setVisibility(View.GONE);

            if (error != null) {

                Toast.makeText(
                        this,
                        error,
                        Toast.LENGTH_LONG
                ).show();

                emptyText.setText("Unable to load users.");
                emptyText.setVisibility(View.VISIBLE);

                return kotlin.Unit.INSTANCE;
            }

            allUsers.clear();

            if (users != null) {

                for (UserProfile user : users) {

                    if (user.getEmail() == null ||
                            !user.getEmail().equalsIgnoreCase(currentEmail)) {

                        allUsers.add(user);
                    }
                }
            }

            filterUsers(searchInput.getText().toString());

            return kotlin.Unit.INSTANCE;
        });
    }

    private void filterUsers(String query) {

        List<UserProfile> filtered = new ArrayList<>();

        String search = query.toLowerCase(Locale.ROOT).trim();

        for (UserProfile user : allUsers) {

            String name = user.getDisplay_name() == null
                    ? "" : user.getDisplay_name();

            String email = user.getEmail() == null
                    ? "" : user.getEmail();

            if (name.toLowerCase(Locale.ROOT).contains(search) ||
                    email.toLowerCase(Locale.ROOT).contains(search)) {

                filtered.add(user);
            }
        }

        adapter.setUsers(filtered);

        if (filtered.isEmpty()) {

            emptyText.setText(
                    search.isEmpty()
                            ? "No other users available yet."
                            : "No users found. Try another search."
            );

            emptyText.setVisibility(View.VISIBLE);

        } else {

            emptyText.setVisibility(View.GONE);
        }
    }
}
