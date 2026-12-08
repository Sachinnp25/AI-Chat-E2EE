
package com.ai.chat.e2ee

import javax.crypto.KeyAgreement
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import java.security.MessageDigest
import io.github.jan.supabase.auth.auth

object KeyAgreementTest {

    fun verify(
        accountAId: String,
        accountBId: String,
        conversationId: String
    ): Boolean {

        require(accountAId != accountBId)
        require(conversationId.isNotBlank())

        // Retrieve both account-specific identity key pairs.
        val keyPairA =
            IdentityKeyManager.getOrCreateKeyPair(accountAId)

        val keyPairB =
            IdentityKeyManager.getOrCreateKeyPair(accountBId)

        // Account A derives a secret using B's public key.
        val agreementA = KeyAgreement.getInstance("ECDH")
        agreementA.init(keyPairA.private)
        agreementA.doPhase(keyPairB.public, true)
        val secretA = agreementA.generateSecret()

        // Account B derives a secret using A's public key.
        val agreementB = KeyAgreement.getInstance("ECDH")
        agreementB.init(keyPairB.private)
        agreementB.doPhase(keyPairA.public, true)
        val secretB = agreementB.generateSecret()

        // Derive conversation-specific keys.
        val derivedA = deriveKey(secretA, conversationId)
        val derivedB = deriveKey(secretB, conversationId)

        // Compare without exposing either key.
        return MessageDigest.isEqual(derivedA, derivedB)
    }
    fun verifyCurrentUser(
        otherUserId: String,
        conversationId: String
    ): Boolean {
        val currentUserId = SupabaseClientProvider.client
            .auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("User is not logged in.")

        return verify(
            currentUserId,
            otherUserId,
            conversationId
        )
    }
    private fun deriveKey(
        sharedSecret: ByteArray,
        conversationId: String
    ): ByteArray {

        val salt = "AIChat-E2EE-v1".toByteArray(Charsets.UTF_8)

        val extract = Mac.getInstance("HmacSHA256")
        extract.init(SecretKeySpec(salt, "HmacSHA256"))
        val pseudorandomKey = extract.doFinal(sharedSecret)

        val expand = Mac.getInstance("HmacSHA256")
        expand.init(SecretKeySpec(pseudorandomKey, "HmacSHA256"))
        expand.update(conversationId.toByteArray(Charsets.UTF_8))
        expand.update(1.toByte())

        return expand.doFinal().copyOf(32)
    }
}
