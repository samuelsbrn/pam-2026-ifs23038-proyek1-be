package org.delcom.repositories

import org.delcom.data.UpdateProfileRequest
import org.delcom.entities.UserRecord
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class UserRepository : IUserRepository {
    private val usersById = ConcurrentHashMap<String, UserRecord>()
    private val userIdByEmail = ConcurrentHashMap<String, String>()

    override fun createUser(name: String, email: String, passwordHash: String): UserRecord? {
        val normalizedEmail = normalizeEmail(email)
        val now = System.currentTimeMillis()
        synchronized(this) {
            if (userIdByEmail.containsKey(normalizedEmail)) {
                return null
            }
            val user = UserRecord(
                id = UUID.randomUUID().toString(),
                name = name.trim(),
                email = normalizedEmail,
                passwordHash = passwordHash,
                createdAt = now
            )
            usersById[user.id] = user
            userIdByEmail[normalizedEmail] = user.id
            return user
        }
    }

    override fun findById(id: String): UserRecord? = usersById[id]

    override fun findByEmail(email: String): UserRecord? {
        val normalizedEmail = normalizeEmail(email)
        val userId = userIdByEmail[normalizedEmail] ?: return null
        return usersById[userId]
    }

    override fun updateProfile(userId: String, request: UpdateProfileRequest): UserRecord? {
        synchronized(this) {
            val user = usersById[userId] ?: return null
            request.name?.let { user.name = it.trim() }
            request.bio?.let { user.bio = it.trim() }
            request.avatarUrl?.let { user.avatarUrl = it.trim() }
            return user
        }
    }

    private fun normalizeEmail(email: String): String = email.trim().lowercase()
}
