
package com.ai.chat.e2ee;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MessageAdapter
        extends RecyclerView.Adapter<MessageAdapter.MessageHolder> {

    public interface OnOwnMessageLongClickListener {
        void onLongClick(ChatMessageItem message);
    }

    private final List<ChatMessageItem> messages = new ArrayList<>();

    private OnOwnMessageLongClickListener longClickListener;

    private boolean isDarkMode = false;

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault());

    public void setOnOwnMessageLongClickListener(
            OnOwnMessageLongClickListener listener) {
        this.longClickListener = listener;
    }

    public void setDarkMode(boolean darkMode) {
        isDarkMode = darkMode;
        notifyDataSetChanged();
    }

    public void setMessages(List<ChatMessageItem> newMessages) {
        messages.clear();

        if (newMessages != null) {
            messages.addAll(newMessages);
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MessageHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        LinearLayout container = new LinearLayout(parent.getContext());
        container.setOrientation(LinearLayout.VERTICAL);

        RecyclerView.LayoutParams rowParams =
                new RecyclerView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        rowParams.setMargins(0, 4, 0, 4);

        container.setLayoutParams(rowParams);
        container.setPadding(4, 2, 4, 2);

        TextView text = new TextView(parent.getContext());

        text.setTextSize(16);
        text.setPadding(16, 11, 16, 11);
        text.setMaxWidth(
                (int) (parent.getResources()
                        .getDisplayMetrics().widthPixels * 0.78f)
        );

        TextView time = new TextView(parent.getContext());

        time.setTextSize(10);
        time.setPadding(4, 3, 4, 0);

        container.addView(text);
        container.addView(time);

        return new MessageHolder(container, text, time);
    }

    @Override
    public void onBindViewHolder(
            @NonNull MessageHolder holder,
            int position) {

        ChatMessageItem message = messages.get(position);

        holder.text.setText(message.getText());
        holder.time.setText(formatTime(message.getCreatedAt()));

        GradientDrawable bubble = new GradientDrawable();

        bubble.setCornerRadius(dp(holder, 22));

        LinearLayout.LayoutParams textParams =
                (LinearLayout.LayoutParams)
                        holder.text.getLayoutParams();

        LinearLayout.LayoutParams timeParams =
                (LinearLayout.LayoutParams)
                        holder.time.getLayoutParams();

        textParams.width = ViewGroup.LayoutParams.WRAP_CONTENT;
        textParams.height = ViewGroup.LayoutParams.WRAP_CONTENT;

        timeParams.width = ViewGroup.LayoutParams.WRAP_CONTENT;
        timeParams.height = ViewGroup.LayoutParams.WRAP_CONTENT;

        if (message.isMine()) {

            // Outgoing message
            bubble.setColor(
                    isDarkMode
                            ? Color.rgb(112, 76, 190)
                            : Color.rgb(139, 92, 246)
            );

            holder.text.setTextColor(Color.WHITE);

            holder.container.setGravity(Gravity.END);

            textParams.gravity = Gravity.END;
            timeParams.gravity = Gravity.END;

            textParams.setMargins(48, 0, 0, 0);
            timeParams.setMargins(48, 0, 2, 0);

            holder.time.setTextColor(
                    isDarkMode
                            ? Color.rgb(225, 214, 250)
                            : Color.rgb(112, 88, 150)
            );

            holder.text.setOnLongClickListener(v -> {

                if (longClickListener != null) {
                    longClickListener.onLongClick(message);
                }

                return true;
            });

        } else {

            // Incoming message
            bubble.setColor(
                    isDarkMode
                            ? Color.rgb(45, 40, 58)
                            : Color.WHITE
            );

            holder.text.setTextColor(
                    isDarkMode
                            ? Color.rgb(245, 240, 255)
                            : Color.rgb(42, 39, 48)
            );

            holder.container.setGravity(Gravity.START);

            textParams.gravity = Gravity.START;
            timeParams.gravity = Gravity.START;

            textParams.setMargins(0, 0, 48, 0);
            timeParams.setMargins(2, 0, 48, 0);

            holder.time.setTextColor(
                    isDarkMode
                            ? Color.rgb(177, 166, 198)
                            : Color.rgb(105, 99, 113)
            );

            holder.text.setOnLongClickListener(null);
        }

        holder.text.setBackground(bubble);

        holder.text.setLayoutParams(textParams);
        holder.time.setLayoutParams(timeParams);
    }

    private int dp(MessageHolder holder, float value) {
        return (int) (value * holder.itemView.getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    private String formatTime(String value) {

        if (value == null || value.trim().isEmpty()) {
            return "";
        }

        try {
            return Instant.parse(value)
                    .atZone(ZoneId.systemDefault())
                    .format(TIME_FORMAT);

        } catch (DateTimeParseException ignored) {

            try {
                return OffsetDateTime.parse(value)
                        .atZoneSameInstant(ZoneId.systemDefault())
                        .format(TIME_FORMAT);

            } catch (DateTimeParseException ignoredAgain) {

                try {
                    return LocalDateTime.parse(value.replace(" ", "T"))
                            .format(TIME_FORMAT);

                } catch (DateTimeParseException ignoredFinal) {
                    return "";
                }
            }
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class MessageHolder extends RecyclerView.ViewHolder {

        final LinearLayout container;
        final TextView text;
        final TextView time;

        MessageHolder(
                @NonNull LinearLayout container,
                @NonNull TextView text,
                @NonNull TextView time) {

            super(container);

            this.container = container;
            this.text = text;
            this.time = time;
        }
    }
}
