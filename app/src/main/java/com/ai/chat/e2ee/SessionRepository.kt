
package com.ai.chat.e2ee

import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object SessionRepository {

    fun logout(callback: (Boolean, String?) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                SupabaseClientProvider.client.auth.signOut()

                withContext(Dispatchers.Main) {
                    callback(true, null)
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    callback(
                        false,
                        e.message ?: "Logout failed."
                    )
                }
            }
        }
    }
}
