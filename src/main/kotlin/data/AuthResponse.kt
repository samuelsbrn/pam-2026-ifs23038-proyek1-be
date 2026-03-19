package org.delcom.data

import kotlinx.serialization.Serializable

@Serializable
data class UserSummary(
    val id: String,
    val name: String,
    val email: String,
    val avatarUrl: String? = null
)

@Serializable
data class AuthResponse(
    val token: String,
    val user: UserSummary
)

@Serializable
data class UserProfileResponse(
    val id: String,
    val name: String,
    val email: String,
    val bio: String? = null,
    val avatarUrl: String? = null,
    val joinedAt: Long
)
