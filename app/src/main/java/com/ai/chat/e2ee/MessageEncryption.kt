
package com.ai.chat.e2ee

import android.util.Base64
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object MessageEncryption {

    data class EncryptedMessage(
        val ciphertext: String,
        val nonce: String
    )

    fun encrypt(
        plainText: String,
        key: SecretKey
    ): EncryptedMessage {

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")

        cipher.init(Cipher.ENCRYPT_MODE, key)

        val encryptedBytes = cipher.doFinal(
            plainText.toByteArray(Charsets.UTF_8)
        )

        val nonce = cipher.iv

        return EncryptedMessage(
            ciphertext = Base64.encodeToString(
                encryptedBytes,
                Base64.NO_WRAP
            ),
            nonce = Base64.encodeToString(
                nonce,
                Base64.NO_WRAP
            )
        )
    }

    fun decrypt(
        ciphertext: String,
        nonce: String,
        key: SecretKey
    ): String {

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")

        val nonceBytes = Base64.decode(nonce, Base64.NO_WRAP)

        val parameterSpec = GCMParameterSpec(128, nonceBytes)

        cipher.init(
            Cipher.DECRYPT_MODE,
            key,
            parameterSpec
        )

        val encryptedBytes = Base64.decode(
            ciphertext,
            Base64.NO_WRAP
        )

        val decryptedBytes = cipher.doFinal(encryptedBytes)

        return String(decryptedBytes, Charsets.UTF_8)
    }
}
