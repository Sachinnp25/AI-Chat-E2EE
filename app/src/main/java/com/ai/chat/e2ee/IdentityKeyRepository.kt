
package com.ai.chat.e2ee

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object IdentityKeyRepository {

    fun registerPublicKey(
        callback: (Boolean, String?) -> Unit
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val client = SupabaseClientProvider.client

                val userId = client.auth.currentUserOrNull()?.id
                    ?: throw Exception("User is not logged in.")

                // Generate or retrieve this account's identity key pair.
                val publicKey = IdentityKeyManager.getPublicKey(userId)

                // Publish only the public key.
                client.from("profiles").update(
                    {
                        set("public_key", publicKey)
                        set("key_algorithm", "ECDH-P256")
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
                    callback(
                        false,
                        e.message ?: "Public key registration failed."
                    )
                }
            }
        }
    }
}
