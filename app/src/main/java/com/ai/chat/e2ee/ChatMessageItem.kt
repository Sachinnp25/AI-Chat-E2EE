package com.ai.chat.e2ee

data class ChatMessageItem(
    val text: String,
    val isMine: Boolean,
    val createdAt: String? = null,
    val messageId: String? = null
)
