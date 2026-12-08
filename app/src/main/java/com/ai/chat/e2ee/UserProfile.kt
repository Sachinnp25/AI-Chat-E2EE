
package com.ai.chat.e2ee

import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val id: String,
    val display_name: String? = null,
    val email: String? = null,
    val avatar_url: String? = null,
    val public_key: String? = null
)
