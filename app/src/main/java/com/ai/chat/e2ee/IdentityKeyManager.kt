
package com.ai.chat.e2ee

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.spec.ECGenParameterSpec

object IdentityKeyManager {

    private const val KEYSTORE = "AndroidKeyStore"

    private fun getAlias(userId: String): String {
        require(userId.isNotBlank())
        return "AI_CHAT_IDENTITY_${userId.replace("-", "")}"
    }

    fun getOrCreateKeyPair(userId: String): KeyPair {
        val alias = getAlias(userId)

        val keyStore = KeyStore.getInstance(KEYSTORE)
        keyStore.load(null)

        if (keyStore.containsAlias(alias)) {
            val privateKey = keyStore.getKey(alias, null)
                    as java.security.PrivateKey

            val publicKey = keyStore.getCertificate(alias).publicKey

            return KeyPair(publicKey, privateKey)
        }

        val generator = KeyPairGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_EC,
            KEYSTORE
        )

        val spec = KeyGenParameterSpec.Builder(
            alias,
            KeyProperties.PURPOSE_AGREE_KEY
        )
            .setAlgorithmParameterSpec(
                ECGenParameterSpec("secp256r1")
            )
            .setDigests(KeyProperties.DIGEST_SHA256)
            .build()

        generator.initialize(spec)

        return generator.generateKeyPair()
    }

    fun getPublicKey(userId: String): String {
        val keyPair = getOrCreateKeyPair(userId)

        return Base64.encodeToString(
            keyPair.public.encoded,
            Base64.NO_WRAP
        )
    }
}
