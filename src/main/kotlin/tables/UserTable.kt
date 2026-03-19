package org.delcom.tables

import org.jetbrains.exposed.sql.Table

object UserTable : Table("users") {
    val id = uuid("id")
    val name = varchar("name", 100)
    val email = varchar("email", 100)
    val password = varchar("password", 255)
    val bio = text("bio").nullable()
    val avatarUrl = varchar("avatar_url", 255).nullable()
    val createdAt = long("created_at")
    val updatedAt = long("updated_at")

    override val primaryKey = PrimaryKey(id)
}
