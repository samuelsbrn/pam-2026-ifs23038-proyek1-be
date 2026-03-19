package org.delcom.repositories

import org.delcom.data.UpdateProfileRequest
import org.delcom.entities.UserRecord

interface IUserRepository {
    fun createUser(name: String, email: String, passwordHash: String): UserRecord?
    fun findById(id: String): UserRecord?
    fun findByEmail(email: String): UserRecord?
    fun updateProfile(userId: String, request: UpdateProfileRequest): UserRecord?
}
