
package com.ai.chat.e2ee

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.crypto.spec.SecretKeySpec

object RecentChatsRepository {

    fun loadRecentChats(
        callback: (List<RecentChatItem>?, String?) -> Unit
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val client = SupabaseClientProvider.client

                val currentUserId = client.auth.currentUserOrNull()?.id
                    ?: throw Exception("Please log in again.")

                val firstList = client.from("conversations")
                    .select {
                        filter {
                            eq("participant_one", currentUserId)
                        }
                    }
                    .decodeList<Conversation>()

                val secondList = client.from("conversations")
                    .select {
                        filter {
                            eq("participant_two", currentUserId)
                        }
                    }
                    .decodeList<Conversation>()

                val conversations = (firstList + secondList)
                    .distinctBy { it.id }

                val recentChats = mutableListOf<RecentChatItem>()

                for (conversation in conversations) {

                    val otherUserId =
                        if (conversation.participant_one == currentUserId) {
                            conversation.participant_two
                        } else {
                            conversation.participant_one
                        }

                    try {
                        val profile = client.from("profiles")
                            .select {
                                filter {
                                    eq("id", otherUserId)
                                }
                            }
                            .decodeSingle<UserProfile>()

                        val messages = client.from("messages")
                            .select {
                                filter {
                                    eq("conversation_id", conversation.id)
                                }
                            }
                            .decodeList<Message>()

                        val latestMessage = messages.maxByOrNull {
                            it.created_at ?: ""
                        }

                        var preview = "Start a conversation"
                        var timestamp: String? = null

                        if (latestMessage != null) {
                            timestamp = latestMessage.created_at

                            try {
                                val publicKey = profile.public_key
                                    ?: throw Exception("Public key missing")

                                val keyBytes =
                                    KeyExchangeManager.deriveSharedKey(
                                        currentUserId,
                                        publicKey,
                                        conversation.id
                                    )

                                val encryptionKey =
                                    SecretKeySpec(keyBytes, "AES")

                                preview = MessageEncryption.decrypt(
                                    latestMessage.ciphertext,
                                    latestMessage.nonce,
                                    encryptionKey
                                )

                            } catch (e: Exception) {
                                preview = "Encrypted message"
                            }
                        }

                        recentChats.add(
                            RecentChatItem(
                                conversationId = conversation.id,
                                otherUserId = otherUserId,
                                userName = profile.display_name
                                    ?: profile.email
                                    ?: "User",
                                lastMessage = preview,
                                createdAt = timestamp
                            )
                        )

                    } catch (e: Exception) {
                        // Skip a conversation whose details cannot be loaded.
                    }
                }

                val sortedChats = recentChats.sortedByDescending {
                    it.createdAt ?: ""
                }

                withContext(Dispatchers.Main) {
                    callback(sortedChats, null)
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    callback(
                        null,
                        e.message ?: "Unable to load recent chats."
                    )
                }
            }
        }
    }
}
