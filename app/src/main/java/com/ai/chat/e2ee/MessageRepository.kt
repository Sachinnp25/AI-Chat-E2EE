
package com.ai.chat.e2ee

import android.util.Log

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.RealtimeChannel
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import javax.crypto.spec.SecretKeySpec

object MessageRepository {

    private const val TAG = "CHAT_REALTIME"

    private val realtimeScope =
        CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var realtimeJob: Job? = null
    private var realtimeChannel: RealtimeChannel? = null

    // SEND ENCRYPTED MESSAGE
    fun sendEncryptedMessage(
        conversationId: String,
        otherUserId: String,
        plainText: String,
        callback: (Boolean, String?) -> Unit
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                require(plainText.isNotBlank()) {
                    "Message cannot be empty."
                }

                val client = SupabaseClientProvider.client

                val currentUserId =
                    client.auth.currentUserOrNull()?.id
                        ?: throw Exception("Please log in again.")

                val otherProfile = client.from("profiles")
                    .select {
                        filter {
                            eq("id", otherUserId)
                        }
                    }
                    .decodeSingle<UserProfile>()

                val otherPublicKey = otherProfile.public_key
                    ?: throw Exception("Other user's public key is missing.")

                val keyBytes = KeyExchangeManager.deriveSharedKey(
                    currentUserId,
                    otherPublicKey,
                    conversationId
                )

                val encryptionKey = SecretKeySpec(keyBytes, "AES")

                val encrypted = MessageEncryption.encrypt(
                    plainText,
                    encryptionKey
                )

                client.from("messages").insert(
                    NewMessage(
                        conversation_id = conversationId,
                        sender_id = currentUserId,
                        ciphertext = encrypted.ciphertext,
                        nonce = encrypted.nonce,
                        key_version = 1
                    )
                )

                withContext(Dispatchers.Main) {
                    callback(true, null)
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    callback(
                        false,
                        e.message ?: "Message sending failed."
                    )
                }
            }
        }
    }

    // LOAD AND DECRYPT MESSAGES
    fun loadDecryptedMessages(
        conversationId: String,
        otherUserId: String,
        callback: (List<ChatMessageItem>?, String?) -> Unit
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val client = SupabaseClientProvider.client

                val currentUserId =
                    client.auth.currentUserOrNull()?.id
                        ?: throw Exception("Please log in again.")

                val profile = client.from("profiles")
                    .select {
                        filter {
                            eq("id", otherUserId)
                        }
                    }
                    .decodeSingle<UserProfile>()

                val publicKey = profile.public_key
                    ?: throw Exception("Other user's public key is missing.")

                val keyBytes = KeyExchangeManager.deriveSharedKey(
                    currentUserId,
                    publicKey,
                    conversationId
                )

                val encryptionKey = SecretKeySpec(keyBytes, "AES")

                val messages = client.from("messages")
                    .select {
                        filter {
                            eq("conversation_id", conversationId)
                        }
                    }
                    .decodeList<Message>()
                    .sortedBy { it.created_at }

                val chatMessages = messages.map { message ->
                    val decryptedText = try {
                        MessageEncryption.decrypt(
                            message.ciphertext,
                            message.nonce,
                            encryptionKey
                        )
                    } catch (_: Exception) {
                        "[Unable to decrypt this old message]"
                    }

                    ChatMessageItem(
                        text = decryptedText,
                        isMine = message.sender_id == currentUserId,
                        createdAt = message.created_at,
                        messageId = message.id
                    )
                }

                withContext(Dispatchers.Main) {
                    callback(chatMessages, null)
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    callback(
                        null,
                        e.message ?: "Unable to load messages."
                    )
                }
            }
        }
    }

    // DELETE ONLY A MESSAGE SENT BY THE CURRENT USER
    fun deleteOwnMessage(
        messageId: String,
        callback: (Boolean, String?) -> Unit
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val client = SupabaseClientProvider.client

                val currentUserId =
                    client.auth.currentUserOrNull()?.id
                        ?: throw Exception("Please log in again.")

                client.from("messages").delete {
                    filter {
                        eq("id", messageId)
                        eq("sender_id", currentUserId)
                    }
                }

                withContext(Dispatchers.Main) {
                    callback(true, null)
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    callback(
                        false,
                        e.message ?: "Unable to delete message."
                    )
                }
            }
        }
    }

    // START REALTIME LISTENER
    fun startRealtime(
        conversationId: String,
        onChange: () -> Unit,
        onError: (String) -> Unit
    ) {
        stopRealtime()

        realtimeJob = realtimeScope.launch {
            try {
                val client = SupabaseClientProvider.client

                Log.d(TAG, "Connecting: $conversationId")

                // Monitor WebSocket connection status
                launch {
                    client.realtime.status.collect { status ->
                        Log.d(TAG, "WEBSOCKET STATUS: $status")
                    }
                }

                // Create channel
                val activeChannel =
                    client.realtime.channel("chat-$conversationId")

                realtimeChannel = activeChannel

                // Listen for new message inserts
                val changes =
                    activeChannel.postgresChangeFlow<PostgresAction.Insert>(
                        schema = "public"
                    ) {
                        table = "messages"
                    }

                // Start collecting events before subscribing
                val collector = launch {
                    changes.collect { event ->
                        Log.d(TAG, "INSERT EVENT RECEIVED: $event")

                        withContext(Dispatchers.Main) {
                            onChange()
                        }
                    }
                }

                Log.d(TAG, "Subscribing...")

                // Wait until Supabase confirms channel subscription
                activeChannel.subscribe(
                    blockUntilSubscribed = true
                )

                Log.d(TAG, "SUBSCRIBED SUCCESSFULLY")

                collector.join()

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                Log.e(TAG, "REALTIME ERROR", e)

                withContext(Dispatchers.Main) {
                    onError(
                        e.message ?: "Realtime connection failed."
                    )
                }
            }
        }
    }

    // STOP REALTIME LISTENER
    fun stopRealtime() {
        realtimeJob?.cancel()
        realtimeJob = null

        val oldChannel = realtimeChannel
        realtimeChannel = null

        if (oldChannel != null) {
            realtimeScope.launch {
                try {
                    SupabaseClientProvider.client.realtime
                        .removeChannel(oldChannel)

                    Log.d(TAG, "Realtime channel removed")

                } catch (e: Exception) {
                    Log.e(TAG, "Channel cleanup failed", e)
                }
            }
        }
    }
}
