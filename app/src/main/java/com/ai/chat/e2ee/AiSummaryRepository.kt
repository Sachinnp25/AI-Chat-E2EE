
package com.ai.chat.e2ee

import android.util.Log
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.functions.functions
import io.ktor.client.call.body
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

object AiSummaryRepository {

    private const val TAG = "AI_SUMMARY"

    private val scope = CoroutineScope(Dispatchers.IO)

    fun summarize(
        unreadMessages: List<String>,
        callback: (String?, String?) -> Unit
    ) {
        scope.launch {
            try {
                require(unreadMessages.isNotEmpty()) {
                    "There are no new messages to summarize."
                }

                Log.d(TAG, "Starting AI summary request")
                Log.d(TAG, "Messages to summarize: ${unreadMessages.size}")

                val client = SupabaseClientProvider.client

                val session = client.auth.currentSessionOrNull()

                Log.d(TAG, "Session available: ${session != null}")

                val accessToken = session?.accessToken
                    ?.takeIf { it.isNotBlank() }
                    ?: throw Exception(
                        "No valid access token found. Please log in again."
                    )
                val tokenParts = accessToken.split(".")

                Log.d(TAG, "Token diagnostics: length=${accessToken.length}")
                Log.d(TAG, "Token segments=${tokenParts.size}")
                Log.d(TAG, "Session user ID=${session.user?.id}")

                Log.d(TAG, "Access token available: true")
                Log.d(TAG, "Calling summarize-unread Edge Function")

                val response = client.functions.invoke(
                    function = "summarize-unread",
                    body = AiSummaryRequest(
                        unreadMessages = unreadMessages
                    ),
                    headers = Headers.build {
                        append(
                            HttpHeaders.ContentType,
                            "application/json"
                        )
                    }
                )

                Log.d(TAG, "Edge Function invocation completed")

                val result = response.body<AiSummaryResponse>()

                Log.d(TAG, "AI summary received successfully")

                withContext(Dispatchers.Main) {
                    callback(result.summary, null)
                }

            } catch (e: Exception) {

                Log.e(
                    TAG,
                    "AI summary request failed: ${e.message}",
                    e
                )

                withContext(Dispatchers.Main) {
                    callback(
                        null,
                        e.message ?: "Unable to generate AI summary."
                    )
                }
            }
        }
    }

    @Serializable
    private data class AiSummaryRequest(
        val unreadMessages: List<String>
    )

    @Serializable
    private data class AiSummaryResponse(
        val summary: String
    )
}
