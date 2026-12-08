
package com.ai.chat.e2ee

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object KeyExchangeRepository {

    fun deriveConversationKey(
        otherUserId: String,
        conversationId: String,
        callback: (ByteArray?, String?) -> Unit
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val client = SupabaseClientProvider.client

                val currentUserId =
                    client.auth.currentUserOrNull()?.id
                        ?: throw Exception("Please log in again.")

                require(currentUserId != otherUserId) {
                    "Invalid conversation participant."
                }

                val otherProfile = client.from("profiles")
                    .select {
                        filter {
                            eq("id", otherUserId)
                        }
                    }
                    .decodeSingle<UserProfile>()

                val otherPublicKey = otherProfile.public_key
                    ?: throw Exception("Other user's public key is missing.")

                val sharedKey = KeyExchangeManager.deriveSharedKey(
                    currentUserId,
                    otherPublicKey,
                    conversationId
                )

                withContext(Dispatchers.Main) {
                    callback(sharedKey, null)
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    callback(
                        null,
                        e.message ?: "Key exchange failed."
                    )
                }
            }
        }
    }
}
