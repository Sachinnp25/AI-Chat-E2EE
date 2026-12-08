
package com.ai.chat.e2ee

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object ConversationRepository {

    fun getOrCreateConversation(
        otherUserId: String,
        callback: (String?, String?) -> Unit
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val client = SupabaseClientProvider.client
                val currentUserId = client.auth.currentUserOrNull()?.id
                    ?: throw Exception("Please log in again.")

                if (currentUserId == otherUserId) {
                    throw Exception("You cannot start a conversation with yourself.")
                }

                // Keep participant IDs in sorted order.
                val first = minOf(currentUserId, otherUserId)
                val second = maxOf(currentUserId, otherUserId)

                // Check whether the conversation already exists.
                val existing = client.from("conversations")
                    .select {
                        filter {
                            eq("participant_one", first)
                            eq("participant_two", second)
                        }
                    }
                    .decodeList<Conversation>()

                if (existing.isNotEmpty()) {
                    withContext(Dispatchers.Main) {
                        callback(existing[0].id, null)
                    }
                    return@launch
                }

                // Create a new conversation.
                val created = client.from("conversations")
                    .insert(
                        mapOf(
                            "participant_one" to first,
                            "participant_two" to second
                        )
                    ) {
                        select()
                    }
                    .decodeSingle<Conversation>()

                withContext(Dispatchers.Main) {
                    callback(created.id, null)
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    callback(null, e.message ?: "Could not create conversation.")
                }
            }
        }
    }
}
