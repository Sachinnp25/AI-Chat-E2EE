
package com.ai.chat.e2ee

data class RecentChatItem(
    val conversationId: String,
    val otherUserId: String,
    val userName: String,
    val lastMessage: String,
    val createdAt: String?
)
