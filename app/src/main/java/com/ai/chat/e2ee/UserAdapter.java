
package com.ai.chat.e2ee;

import android.content.Context;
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

import java.util.ArrayList;
import java.util.List;

public class UserAdapter
        extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    public interface OnUserClickListener {
        void onUserClick(UserProfile user);
    }

    private final Context context;
    private final OnUserClickListener listener;

    private final List<UserProfile> users = new ArrayList<>();

    private boolean isDarkMode = false;

    public UserAdapter(
            Context context,
            OnUserClickListener listener) {

        this.context = context;
        this.listener = listener;
    }

    public void setUsers(List<UserProfile> newUsers) {

        users.clear();

        if (newUsers != null) {
            users.addAll(newUsers);
        }

        notifyDataSetChanged();
    }

    public void setDarkMode(boolean darkMode) {

        isDarkMode = darkMode;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        LinearLayout card = new LinearLayout(context);

        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);

        RecyclerView.LayoutParams cardParams =
                new RecyclerView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(
                0,
                dp(5),
                0,
                dp(7)
        );

        card.setLayoutParams(cardParams);

        card.setPadding(
                dp(14),
                dp(13),
                dp(14),
                dp(13)
        );

        // Avatar
        TextView avatar = new TextView(context);

        LinearLayout.LayoutParams avatarParams =
                new LinearLayout.LayoutParams(
                        dp(50),
                        dp(50)
                );

        avatar.setLayoutParams(avatarParams);
        avatar.setGravity(Gravity.CENTER);
        avatar.setTextSize(17);
        avatar.setTypeface(null, Typeface.BOLD);
        avatar.setTextColor(Color.WHITE);

        // User information
        LinearLayout information = new LinearLayout(context);

        information.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams infoParams =
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1
                );

        infoParams.setMargins(dp(13), 0, 0, 0);

        information.setLayoutParams(infoParams);

        TextView title = new TextView(context);

        title.setTextSize(16);
        title.setTypeface(null, Typeface.BOLD);
        title.setMaxLines(1);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);

        TextView subtitle = new TextView(context);

        subtitle.setTextSize(12);
        subtitle.setMaxLines(1);
        subtitle.setEllipsize(android.text.TextUtils.TruncateAt.END);

        LinearLayout.LayoutParams subtitleParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        subtitleParams.setMargins(0, dp(4), 0, 0);
        subtitle.setLayoutParams(subtitleParams);

        information.addView(title);
        information.addView(subtitle);

        // Arrow
        TextView arrow = new TextView(context);

        arrow.setText("›");
        arrow.setTextSize(28);
        arrow.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams arrowParams =
                new LinearLayout.LayoutParams(
                        dp(25),
                        dp(45)
                );

        arrow.setLayoutParams(arrowParams);

        card.addView(avatar);
        card.addView(information);
        card.addView(arrow);

        return new UserViewHolder(
                card,
                avatar,
                title,
                subtitle,
                arrow
        );
    }

    @Override
    public void onBindViewHolder(
            @NonNull UserViewHolder holder,
            int position) {

        UserProfile user = users.get(position);

        String name = user.getDisplay_name();
        String email = user.getEmail();

        if (name == null || name.trim().isEmpty()) {
            name = "User";
        }

        if (email == null) {
            email = "";
        }

        holder.title.setText(name);
        holder.subtitle.setText(email);

        int backgroundColor = isDarkMode
                ? Color.rgb(35, 30, 48)
                : Color.WHITE;

        int primaryTextColor = isDarkMode
                ? Color.rgb(245, 240, 255)
                : Color.rgb(55, 42, 82);

        int secondaryTextColor = isDarkMode
                ? Color.rgb(177, 166, 198)
                : Color.rgb(115, 104, 137);

        int avatarBackground = isDarkMode
                ? Color.rgb(112, 76, 190)
                : Color.rgb(139, 92, 246);

        GradientDrawable cardBackground = new GradientDrawable();

        cardBackground.setColor(backgroundColor);
        cardBackground.setCornerRadius(dp(18));

        holder.card.setBackground(cardBackground);
        holder.card.setElevation(dp(2));

        GradientDrawable avatarDrawable = new GradientDrawable();

        avatarDrawable.setColor(avatarBackground);
        avatarDrawable.setShape(GradientDrawable.OVAL);

        holder.avatar.setBackground(avatarDrawable);
        holder.avatar.setText(getInitials(name));

        holder.title.setTextColor(primaryTextColor);
        holder.subtitle.setTextColor(secondaryTextColor);

        holder.arrow.setTextColor(
                isDarkMode
                        ? Color.rgb(191, 167, 255)
                        : Color.rgb(139, 92, 246)
        );

        holder.itemView.setOnClickListener(
                v -> listener.onUserClick(user)
        );
    }

    private String getInitials(String name) {

        if (name == null || name.trim().isEmpty()) {
            return "U";
        }

        String[] parts = name.trim().split("\\s+");

        if (parts.length >= 2) {

            return (
                    parts[0].substring(0, 1) +
                            parts[parts.length - 1].substring(0, 1)
            ).toUpperCase();
        }

        return parts[0].substring(0, 1).toUpperCase();
    }

    private int dp(float value) {

        return (int) (value * context.getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {

        final LinearLayout card;

        final TextView avatar;
        final TextView title;
        final TextView subtitle;
        final TextView arrow;

        UserViewHolder(
                @NonNull LinearLayout card,
                TextView avatar,
                TextView title,
                TextView subtitle,
                TextView arrow) {

            super(card);

            this.card = card;
            this.avatar = avatar;
            this.title = title;
            this.subtitle = subtitle;
            this.arrow = arrow;
        }
    }
}
