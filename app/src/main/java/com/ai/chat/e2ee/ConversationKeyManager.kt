
package com.ai.chat.e2ee

import android.util.Base64
import java.security.SecureRandom

object ConversationKeyManager {

    fun generateConversationKey(): String {
        val keyBytes = ByteArray(32)
        SecureRandom().nextBytes(keyBytes)

        return Base64.encodeToString(
            keyBytes,
            Base64.NO_WRAP
        )
    }

    fun decodeConversationKey(encodedKey: String): ByteArray {
        val keyBytes = Base64.decode(
            encodedKey,
            Base64.NO_WRAP
        )

        require(keyBytes.size == 32) {
            "Invalid conversation key"
        }

        return keyBytes
    }
}
