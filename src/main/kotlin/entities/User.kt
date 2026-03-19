package org.delcom.entities

data class UserRecord(
    val id: String,
    var name: String,
    val email: String,
    var passwordHash: String,
    var bio: String? = null,
    var avatarUrl: String? = null,
    val createdAt: Long
)
