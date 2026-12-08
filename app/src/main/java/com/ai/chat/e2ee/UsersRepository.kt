package com.ai.chat.e2ee

import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object UsersRepository {

    fun getUsers(
        callback: (List<UserProfile>?, String?) -> Unit
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val users = SupabaseClientProvider.client
                    .from("profiles")
                    .select()
                    .decodeList<UserProfile>()

                withContext(Dispatchers.Main) {
                    callback(users, null)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    callback(null, e.message ?: "Unable to load users")
                }
            }
        }
    }
}
