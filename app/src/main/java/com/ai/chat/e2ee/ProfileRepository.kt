package com.ai.chat.e2ee

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object ProfileRepository {

    fun loadProfile(callback: (UserProfile?, String?) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val client = SupabaseClientProvider.client
                val userId = client.auth.currentUserOrNull()?.id
                    ?: throw Exception("Please log in again.")

                val profile = client.from("profiles")
                    .select {
                        filter {
                            eq("id", userId)
                        }
                    }
                    .decodeSingle<UserProfile>()

                withContext(Dispatchers.Main) {
                    callback(profile, null)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    callback(null, e.message ?: "Unable to load profile.")
                }
            }
        }
    }

    fun updateDisplayName(displayName: String, callback: (Boolean, String?) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                require(displayName.isNotBlank()) {
                    "Display name cannot be empty."
                }

                val client = SupabaseClientProvider.client
                val userId = client.auth.currentUserOrNull()?.id
                    ?: throw Exception("Please log in again.")

                client.from("profiles").update(
                    {
                        set("display_name", displayName.trim())
                    }
                ) {
                    filter {
                        eq("id", userId)
                    }
                }

                withContext(Dispatchers.Main) {
                    callback(true, null)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    callback(false, e.message ?: "Unable to update profile.")
                }
            }
        }
    }
}
