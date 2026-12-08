
package com.ai.chat.e2ee

import java.security.KeyFactory
import java.security.PublicKey
import java.security.spec.X509EncodedKeySpec
import javax.crypto.KeyAgreement
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import android.util.Base64

object KeyExchangeManager {

    fun deriveSharedKey(
        userId: String,
        otherPublicKeyBase64: String,
        conversationId: String
    ): ByteArray {

        require(conversationId.isNotBlank())

        // Retrieve this account's private identity key.
        val keyPair = IdentityKeyManager.getOrCreateKeyPair(userId)

        // Decode the other user's public key.
        val publicKeyBytes = Base64.decode(
            otherPublicKeyBase64,
            Base64.NO_WRAP
        )

        val keySpec = X509EncodedKeySpec(publicKeyBytes)

        val otherPublicKey: PublicKey =
            KeyFactory.getInstance("EC")
                .generatePublic(keySpec)

        // ECDH shared secret.
        val agreement = KeyAgreement.getInstance("ECDH")
        agreement.init(keyPair.private)
        agreement.doPhase(otherPublicKey, true)

        val sharedSecret = agreement.generateSecret()

        // Derive a conversation-specific key using HKDF-SHA256.
        val salt = "AIChat-E2EE-v1".toByteArray(Charsets.UTF_8)

        val extract = Mac.getInstance("HmacSHA256")
        extract.init(SecretKeySpec(salt, "HmacSHA256"))
        val pseudorandomKey = extract.doFinal(sharedSecret)

        val expand = Mac.getInstance("HmacSHA256")
        expand.init(SecretKeySpec(pseudorandomKey, "HmacSHA256"))

        val info = conversationId.toByteArray(Charsets.UTF_8)
        expand.update(info)
        expand.update(1.toByte())

        return expand.doFinal().copyOf(32)
    }
}
