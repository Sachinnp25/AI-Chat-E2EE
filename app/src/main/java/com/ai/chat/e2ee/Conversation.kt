
package com.ai.chat.e2ee

import kotlinx.serialization.Serializable

@Serializable
data class Conversation(
    val id: String,
    val participant_one: String,
    val participant_two: String
)
