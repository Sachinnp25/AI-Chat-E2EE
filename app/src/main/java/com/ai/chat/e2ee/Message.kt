
package com.ai.chat.e2ee

import kotlinx.serialization.Serializable

@Serializable
data class Message(
    val id: String? = null,
    val conversation_id: String,
    val sender_id: String,
    val ciphertext: String,
    val nonce: String,
    val key_version: Int = 1,
    val created_at: String? = null
)
