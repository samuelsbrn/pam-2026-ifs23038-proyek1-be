package org.delcom.helpers

import io.github.cdimascio.dotenv.dotenv

object DatabaseHelper {
    private val env = dotenv {
        ignoreIfMalformed = true
        ignoreIfMissing = true
    }

    fun host(): String = env["DB_HOST"] ?: "127.0.0.1"
    fun port(): Int = env["DB_PORT"]?.toIntOrNull() ?: 5432
    fun database(): String = env["DB_NAME"] ?: "db_auction_app"
    fun user(): String = env["DB_USER"] ?: "postgres"
    fun password(): String = env["DB_PASSWORD"] ?: "postgres"
}
