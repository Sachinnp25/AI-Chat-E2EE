package com.ai.chat.e2ee

import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.OTP
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object AuthRepository {

    private val auth
        get() = SupabaseClientProvider.client.auth

    suspend fun registerWithEmail(
        email: String,
        password: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            auth.signUpWith(Email) {
                this.email = email.trim()
                this.password = password
            }
            Unit
        }
    }

    suspend fun loginWithEmail(
        email: String,
        password: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            auth.signInWith(Email) {
                this.email = email.trim()
                this.password = password
            }
            Unit
        }
    }

    suspend fun sendPhoneOtp(
        phoneNumber: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            auth.signInWith(OTP) {
                phone = phoneNumber.trim()
            }
            Unit
        }
    }

    suspend fun verifyPhoneOtp(
        phoneNumber: String,
        otp: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            auth.verifyPhoneOtp(
                type = OtpType.Phone.SMS,
                phone = phoneNumber.trim(),
                token = otp.trim()
            )
            Unit
        }
    }

    // Java-friendly login method.
    fun loginWithEmailAsync(
        email: String,
        password: String,
        callback: AuthCallback
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            val result = loginWithEmail(email, password)

            withContext(Dispatchers.Main) {
                callback.onResult(
                    result.isSuccess,
                    result.exceptionOrNull()?.message
                )
            }
        }
    }

    // Java-friendly registration method.
    fun registerWithEmailAsync(
        email: String,
        password: String,
        callback: AuthCallback
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            val result = registerWithEmail(email, password)

            withContext(Dispatchers.Main) {
                callback.onResult(
                    result.isSuccess,
                    result.exceptionOrNull()?.message
                )
            }
        }
    }
}

// Callback interface used by MainActivity.java.
interface AuthCallback {
    fun onResult(success: Boolean, message: String?)
}