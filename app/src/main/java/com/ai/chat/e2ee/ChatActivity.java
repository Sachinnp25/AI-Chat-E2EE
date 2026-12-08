
package com.ai.chat.e2ee;

import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ChatActivity extends AppCompatActivity {

    private MessageAdapter adapter;
    private EditText messageInput;
    private Button sendButton;
    private RecyclerView recyclerView;

    private TextView emptyMessagesText;
    private TextView chatUserName;
    private TextView chatSubtitle;
    private TextView themeToggleButton;

    private LinearLayout chatRoot;
    private LinearLayout chatHeader;
    private LinearLayout composerContainer;
    private LinearLayout aiSummaryCard;
    private TextView aiSummaryText;

    private List<ChatMessageItem> latestMessages = new ArrayList<>();
    private boolean initialLoadHandled = false;
    private boolean summaryRequestInProgress = false;

    private String conversationId;
    private String otherUserId;
    private String defaultSendButtonText = "Send";

    private boolean isDarkMode = false;

    private static final String PREFS_NAME = "ai_chat_preferences";
    private static final String DARK_MODE_KEY = "dark_mode";
    private static final String AI_SUMMARY_KEY = "ai_summaries_enabled";
    private static final String AI_SUMMARY_ENABLED_AT_KEY = "ai_summaries_enabled_at";
    private static final String AI_PROCESSED_PREFIX = "ai_summary_processed_";

    private final int VIOLET = Color.rgb(139, 92, 246);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        conversationId = getIntent().getStringExtra("conversation_id");
        otherUserId = getIntent().getStringExtra("other_user_id");
        String userName = getIntent().getStringExtra("user_name");

        chatRoot = findViewById(R.id.chatRoot);
        chatHeader = findViewById(R.id.chatHeader);
        composerContainer = findViewById(R.id.composerContainer);
        aiSummaryCard = findViewById(R.id.aiSummaryCard);
        aiSummaryText = findViewById(R.id.aiSummaryText);

        chatUserName = findViewById(R.id.chatUserName);
        chatSubtitle = findViewById(R.id.chatSubtitle);
        themeToggleButton = findViewById(R.id.themeToggleButton);

        TextView backButton = findViewById(R.id.chatBackButton);

        recyclerView = findViewById(R.id.messagesRecyclerView);
        messageInput = findViewById(R.id.messageInput);
        sendButton = findViewById(R.id.sendButton);
        emptyMessagesText = findViewById(R.id.emptyMessagesText);

        chatUserName.setText(
                userName == null || userName.trim().isEmpty()
                        ? "Chat" : userName
        );

        backButton.setOnClickListener(v -> finish());

        defaultSendButtonText = sendButton.getText().toString();

        SharedPreferences preferences =
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        isDarkMode = preferences.getBoolean(DARK_MODE_KEY, false);

        adapter = new MessageAdapter();
        adapter.setOnOwnMessageLongClickListener(this::confirmDeleteMessage);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);

        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);

        themeToggleButton.setOnClickListener(v -> {
            isDarkMode = !isDarkMode;

            preferences.edit()
                    .putBoolean(DARK_MODE_KEY, isDarkMode)
                    .apply();

            applyTheme();
        });

        applyTheme();

        if (conversationId == null || otherUserId == null) {
            Toast.makeText(this, "Invalid conversation.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        loadMessages();

        sendButton.setOnClickListener(v -> sendMessage());
    }

    private void applyTheme() {

        int backgroundColor;
        int headerColor;
        int primaryTextColor;
        int secondaryTextColor;
        int inputBackgroundColor;
        int inputTextColor;

        if (isDarkMode) {
            backgroundColor = Color.rgb(17, 16, 26);
            headerColor = Color.rgb(33, 26, 53);
            primaryTextColor = Color.rgb(245, 240, 255);
            secondaryTextColor = Color.rgb(190, 178, 218);
            inputBackgroundColor = Color.rgb(42, 36, 57);
            inputTextColor = Color.rgb(245, 240, 255);
        } else {
            backgroundColor = Color.rgb(247, 245, 252);
            headerColor = Color.rgb(237, 231, 255);
            primaryTextColor = Color.rgb(55, 42, 82);
            secondaryTextColor = Color.rgb(105, 85, 138);
            inputBackgroundColor = Color.rgb(240, 236, 248);
            inputTextColor = Color.rgb(42, 39, 48);
        }

        chatRoot.setBackgroundColor(backgroundColor);
        chatHeader.setBackgroundColor(headerColor);
        composerContainer.setBackgroundColor(headerColor);

        chatUserName.setTextColor(primaryTextColor);
        chatSubtitle.setTextColor(secondaryTextColor);
        emptyMessagesText.setTextColor(secondaryTextColor);
        aiSummaryCard.setBackground(createRoundedBackground(
                isDarkMode ? Color.rgb(43, 35, 59) : Color.rgb(233, 225, 255)
        ));
        aiSummaryText.setTextColor(primaryTextColor);

        messageInput.setTextColor(inputTextColor);
        messageInput.setHintTextColor(secondaryTextColor);

        GradientDrawable inputBackground = new GradientDrawable();
        inputBackground.setColor(inputBackgroundColor);
        inputBackground.setCornerRadius(dp(24));

        messageInput.setBackground(inputBackground);

        sendButton.setBackgroundTintList(
                ColorStateList.valueOf(VIOLET)
        );
        sendButton.setTextColor(Color.WHITE);

        themeToggleButton.setText(isDarkMode ? "☀" : "☾");
        themeToggleButton.setTextColor(primaryTextColor);

        themeToggleButton.setBackground(createRoundedBackground(
                isDarkMode
                        ? Color.rgb(55, 44, 79)
                        : Color.rgb(220, 210, 250)
        ));

        recyclerView.setBackgroundColor(backgroundColor);

        adapter.setDarkMode(isDarkMode);

        getWindow().setStatusBarColor(headerColor);
        getWindow().setNavigationBarColor(backgroundColor);

        getWindow().getDecorView().setSystemUiVisibility(
                isDarkMode ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        );
    }

    private GradientDrawable createRoundedBackground(int color) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(24));
        return drawable;
    }

    private int dp(float value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    private void sendMessage() {

        String message = messageInput.getText().toString().trim();

        if (message.isEmpty()) {
            messageInput.setError("Type a message first");
            return;
        }

        setSendingState(true);

        MessageRepository.INSTANCE.sendEncryptedMessage(
                conversationId,
                otherUserId,
                message,
                (success, error) -> {

                    if (isFinishing() || isDestroyed()) {
                        return kotlin.Unit.INSTANCE;
                    }

                    setSendingState(false);

                    if (Boolean.TRUE.equals(success)) {
                        messageInput.setText("");
                        loadMessages();
                    } else {
                        Toast.makeText(
                                this,
                                error == null
                                        ? "Message sending failed."
                                        : error,
                                Toast.LENGTH_LONG
                        ).show();
                    }

                    return kotlin.Unit.INSTANCE;
                }
        );
    }

    private void confirmDeleteMessage(ChatMessageItem message) {

        String messageId = message.getMessageId();

        if (messageId == null || messageId.trim().isEmpty()) {
            Toast.makeText(
                    this,
                    "This message cannot be deleted.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Delete message")
                .setMessage(
                        "Delete this message for everyone in this conversation?"
                )
                .setNegativeButton(
                        "Cancel",
                        (dialog, which) -> dialog.dismiss()
                )
                .setPositiveButton(
                        "Delete",
                        (dialog, which) -> deleteMessage(messageId)
                )
                .show();
    }

    private void deleteMessage(String messageId) {

        MessageRepository.INSTANCE.deleteOwnMessage(
                messageId,
                (success, error) -> {

                    if (isFinishing() || isDestroyed()) {
                        return kotlin.Unit.INSTANCE;
                    }

                    if (Boolean.TRUE.equals(success)) {
                        Toast.makeText(
                                this,
                                "Message deleted.",
                                Toast.LENGTH_SHORT
                        ).show();

                        loadMessages();

                    } else {
                        Toast.makeText(
                                this,
                                error == null
                                        ? "Unable to delete message."
                                        : error,
                                Toast.LENGTH_LONG
                        ).show();
                    }

                    return kotlin.Unit.INSTANCE;
                }
        );
    }


    /**
     * Summarizes incoming messages created after the user enabled AI summaries.
     * Existing messages are ignored. Successfully summarized message IDs are saved
     * locally so Realtime refreshes and later chat openings do not repeat summaries.
     */
    private void maybeSummarizeUnread(List<ChatMessageItem> messages) {

        SharedPreferences preferences =
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        if (!preferences.getBoolean(AI_SUMMARY_KEY, false)) {
            return;
        }

        long enabledAt = preferences.getLong(
                AI_SUMMARY_ENABLED_AT_KEY,
                -1L
        );

        // Older installations may already have AI enabled but have no activation
        // timestamp. Set the baseline now so historical messages are not sent.
        if (enabledAt <= 0L) {
            preferences.edit()
                    .putLong(AI_SUMMARY_ENABLED_AT_KEY, System.currentTimeMillis())
                    .apply();
            return;
        }

        if (summaryRequestInProgress) {
            return;
        }

        String processedKey = AI_PROCESSED_PREFIX + conversationId;
        Set<String> processedIds = new HashSet<>(
                preferences.getStringSet(processedKey, new HashSet<>())
        );

        List<ChatMessageItem> newIncoming = new ArrayList<>();

        for (ChatMessageItem message : messages) {
            if (message == null || message.isMine()) {
                continue;
            }

            String messageId = message.getMessageId();
            String createdAt = message.getCreatedAt();

            if (messageId == null || messageId.trim().isEmpty()
                    || createdAt == null || createdAt.trim().isEmpty()
                    || processedIds.contains(messageId)) {
                continue;
            }

            try {
                long messageTime = Instant.parse(createdAt).toEpochMilli();

                if (messageTime > enabledAt && message.getText() != null
                        && !message.getText().trim().isEmpty()) {
                    newIncoming.add(message);
                }
            } catch (DateTimeParseException ignored) {
                // If a timestamp cannot be parsed safely, do not send that message.
            }
        }

        if (newIncoming.isEmpty()) {
            return;
        }

        // The Edge Function accepts a maximum of 40 messages per request.
        List<ChatMessageItem> batch = newIncoming.subList(
                0,
                Math.min(40, newIncoming.size())
        );

        List<String> messageTexts = new ArrayList<>();
        List<String> batchIds = new ArrayList<>();

        for (ChatMessageItem message : batch) {
            messageTexts.add(message.getText());
            batchIds.add(message.getMessageId());
        }

        summaryRequestInProgress = true;

        AiSummaryRepository.INSTANCE.summarize(
                messageTexts,
                (summary, error) -> {

                    summaryRequestInProgress = false;

                    if (isFinishing() || isDestroyed()) {
                        return kotlin.Unit.INSTANCE;
                    }

                    boolean stillEnabled = getSharedPreferences(
                            PREFS_NAME,
                            MODE_PRIVATE
                    ).getBoolean(AI_SUMMARY_KEY, false);

                    if (error == null && summary != null
                            && !summary.trim().isEmpty() && stillEnabled) {

                        Set<String> updatedIds = new HashSet<>(
                                getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                                        .getStringSet(processedKey, new HashSet<>())
                        );

                        updatedIds.addAll(batchIds);

                        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                                .edit()
                                .putStringSet(processedKey, updatedIds)
                                .apply();

                        aiSummaryText.setText(summary.trim());
                        aiSummaryCard.setVisibility(View.VISIBLE);

                        // Process the next batch, if more than 40 new messages exist.
                        maybeSummarizeUnread(latestMessages);

                    } else if (error != null && stillEnabled) {
                        Toast.makeText(
                                ChatActivity.this,
                                "AI summary failed: " + error,
                                Toast.LENGTH_LONG
                        ).show();
                    }

                    return kotlin.Unit.INSTANCE;
                }
        );
    }

    private void setSendingState(boolean sending) {

        sendButton.setEnabled(!sending);
        sendButton.setText(sending ? "Sending..." : defaultSendButtonText);
        messageInput.setEnabled(!sending);

        sendButton.setAlpha(sending ? 0.65f : 1f);
    }

    @Override
    protected void onStart() {
        super.onStart();

        if (conversationId != null) {

            MessageRepository.INSTANCE.startRealtime(
                    conversationId,

                    () -> {
                        loadMessages();
                        return kotlin.Unit.INSTANCE;
                    },

                    error -> {

                        if (!isFinishing() && !isDestroyed()) {
                            Toast.makeText(
                                    this,
                                    "Realtime: " + error,
                                    Toast.LENGTH_LONG
                            ).show();
                        }

                        return kotlin.Unit.INSTANCE;
                    }
            );
        }
    }

    @Override
    protected void onStop() {
        MessageRepository.INSTANCE.stopRealtime();
        super.onStop();
    }

    private void loadMessages() {

        MessageRepository.INSTANCE.loadDecryptedMessages(
                conversationId,
                otherUserId,

                (messages, error) -> {

                    if (isFinishing() || isDestroyed()) {
                        return kotlin.Unit.INSTANCE;
                    }

                    if (error != null) {

                        Toast.makeText(
                                this,
                                error,
                                Toast.LENGTH_LONG
                        ).show();

                    } else if (messages != null) {

                        adapter.setMessages(messages);
                        latestMessages = new ArrayList<>(messages);

                        // Check once when this chat screen first loads.
                        // Realtime refreshes will not repeatedly summarize the same chat session.
                        if (!initialLoadHandled) {
                            initialLoadHandled = true;
                            maybeSummarizeUnread(messages);
                        }

                        boolean empty = messages.isEmpty();

                        emptyMessagesText.setVisibility(
                                empty ? View.VISIBLE : View.GONE
                        );

                        recyclerView.setVisibility(
                                empty ? View.GONE : View.VISIBLE
                        );

                        if (!empty) {
                            recyclerView.post(() ->
                                    recyclerView.scrollToPosition(
                                            messages.size() - 1
                                    )
                            );
                        }
                    }

                    return kotlin.Unit.INSTANCE;
                }
        );
    }
}
