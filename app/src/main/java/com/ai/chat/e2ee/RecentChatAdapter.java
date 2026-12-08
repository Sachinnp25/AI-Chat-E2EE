
package com.ai.chat.e2ee;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RecentChatAdapter
        extends RecyclerView.Adapter<RecentChatAdapter.ChatHolder> {

    public interface OnChatClickListener {
        void onChatClick(RecentChatItem item);
    }

    private final List<RecentChatItem> chats = new ArrayList<>();
    private final OnChatClickListener listener;

    private boolean darkMode = false;

    public RecentChatAdapter(OnChatClickListener listener) {
        this.listener = listener;
    }

    public void setDarkMode(boolean darkMode) {
        this.darkMode = darkMode;
        notifyDataSetChanged();
    }

    public void setChats(List<RecentChatItem> newChats) {
        chats.clear();

        if (newChats != null) {
            chats.addAll(newChats);
        }

        notifyDataSetChanged();
    }

    private int dp(View view, int value) {
        return (int) (value * view.getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable roundedBackground(
            int color,
            int radius
    ) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    @NonNull
    @Override
    public ChatHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        LinearLayout container = new LinearLayout(parent.getContext());
        container.setOrientation(LinearLayout.HORIZONTAL);
        container.setGravity(Gravity.CENTER_VERTICAL);
        container.setPadding(
                dp(container, 14),
                dp(container, 14),
                dp(container, 14),
                dp(container, 14)
        );

        RecyclerView.LayoutParams cardParams =
                new RecyclerView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(
                0,
                dp(container, 5),
                0,
                dp(container, 5)
        );

        container.setLayoutParams(cardParams);

        // Avatar
        TextView avatar = new TextView(parent.getContext());

        LinearLayout.LayoutParams avatarParams =
                new LinearLayout.LayoutParams(
                        dp(container, 52),
                        dp(container, 52)
                );

        avatar.setGravity(Gravity.CENTER);
        avatar.setTextSize(17);
        avatar.setTypeface(null, Typeface.BOLD);

        container.addView(avatar, avatarParams);

        // Name and message section
        LinearLayout textContainer =
                new LinearLayout(parent.getContext());

        textContainer.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams textParams =
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1
                );

        textParams.setMargins(
                dp(container, 13),
                0,
                dp(container, 8),
                0
        );

        container.addView(textContainer, textParams);

        TextView name = new TextView(parent.getContext());
        name.setTextSize(15);
        name.setTypeface(null, Typeface.BOLD);
        name.setMaxLines(1);
        name.setEllipsize(
                android.text.TextUtils.TruncateAt.END
        );

        TextView message = new TextView(parent.getContext());
        message.setTextSize(13);
        message.setMaxLines(1);
        message.setEllipsize(
                android.text.TextUtils.TruncateAt.END
        );

        LinearLayout.LayoutParams messageParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        messageParams.topMargin = dp(container, 5);

        textContainer.addView(name);
        textContainer.addView(message, messageParams);

        // Timestamp
        TextView time = new TextView(parent.getContext());
        time.setTextSize(11);
        time.setGravity(Gravity.END);
        time.setMaxLines(1);

        LinearLayout.LayoutParams timeParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        timeParams.gravity = Gravity.TOP;

        container.addView(time, timeParams);

        return new ChatHolder(
                container,
                avatar,
                name,
                message,
                time
        );
    }

    @Override
    public void onBindViewHolder(
            @NonNull ChatHolder holder,
            int position
    ) {

        RecentChatItem item = chats.get(position);

        int cardColor = Color.parseColor(
                darkMode ? "#211C2E" : "#FFFFFF"
        );

        int nameColor = Color.parseColor(
                darkMode ? "#F4EEFF" : "#292039"
        );

        int messageColor = Color.parseColor(
                darkMode ? "#B9ADC9" : "#82778F"
        );

        int timeColor = Color.parseColor(
                darkMode ? "#A99ABF" : "#958AA2"
        );

        int avatarBackground = Color.parseColor(
                darkMode ? "#49316D" : "#EDE4FF"
        );

        int avatarText = Color.parseColor(
                darkMode ? "#E9D9FF" : "#7041C6"
        );

        holder.container.setBackground(
                roundedBackground(
                        cardColor,
                        dp(holder.container, 20)
                )
        );

        holder.avatar.setBackground(
                roundedBackground(
                        avatarBackground,
                        dp(holder.avatar, 100)
                )
        );

        holder.avatar.setTextColor(avatarText);

        String userName = item.getUserName();

        if (userName == null || userName.trim().isEmpty()) {
            userName = "User";
        }

        holder.name.setText(userName);
        holder.avatar.setText(getInitials(userName));

        String lastMessage = item.getLastMessage();

        holder.message.setText(
                lastMessage == null || lastMessage.trim().isEmpty()
                        ? "Start a conversation"
                        : lastMessage
        );

        holder.time.setText(formatTime(item.getCreatedAt()));

        holder.name.setTextColor(nameColor);
        holder.message.setTextColor(messageColor);
        holder.time.setTextColor(timeColor);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onChatClick(item);
            }
        });
    }

    private String getInitials(String name) {

        if (name == null || name.trim().isEmpty()) {
            return "U";
        }

        String[] parts = name.trim().split("\\s+");

        if (parts.length >= 2) {
            return (
                    parts[0].substring(0, 1) +
                            parts[1].substring(0, 1)
            ).toUpperCase(Locale.ROOT);
        }

        return parts[0]
                .substring(0, 1)
                .toUpperCase(Locale.ROOT);
    }

    private String formatTime(String value) {

        if (value == null || value.isEmpty()) {
            return "";
        }

        try {
            Instant instant = Instant.parse(value);
            ZoneId zone = ZoneId.systemDefault();

            LocalDate messageDate =
                    instant.atZone(zone).toLocalDate();

            LocalDate today = LocalDate.now(zone);

            DateTimeFormatter formatter;

            if (messageDate.equals(today)) {
                formatter =
                        DateTimeFormatter.ofPattern("HH:mm");
            } else {
                formatter =
                        DateTimeFormatter.ofPattern("dd MMM");
            }

            return formatter.withZone(zone).format(instant);

        } catch (Exception e) {
            return "";
        }
    }

    @Override
    public int getItemCount() {
        return chats.size();
    }

    static class ChatHolder extends RecyclerView.ViewHolder {

        LinearLayout container;
        TextView avatar;
        TextView name;
        TextView message;
        TextView time;

        ChatHolder(
                @NonNull View itemView,
                TextView avatar,
                TextView name,
                TextView message,
                TextView time
        ) {
            super(itemView);

            this.container = (LinearLayout) itemView;
            this.avatar = avatar;
            this.name = name;
            this.message = message;
            this.time = time;
        }
    }
}
