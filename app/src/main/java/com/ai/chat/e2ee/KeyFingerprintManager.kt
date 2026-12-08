
package com.ai.chat.e2ee

import android.util.Base64
import java.security.MessageDigest

object KeyFingerprintManager {

    fun generateFingerprint(publicKeyBase64: String): String {
        val publicKeyBytes = Base64.decode(
            publicKeyBase64,
            Base64.NO_WRAP
        )

        val digest = MessageDigest.getInstance("SHA-256")
            .digest(publicKeyBytes)

        return digest.joinToString("") {
            "%02X".format(it)
        }
    }
}
