package org.delcom.services

import com.auth0.jwt.JWT
import com.auth0.jwt.JWTVerifier
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.config.*
import io.ktor.server.response.*
import org.delcom.data.AppDependencies
import org.delcom.data.ErrorResponse
import java.time.Duration
import java.util.Date

data class JwtConfig(
    val secret: String,
    val issuer: String,
    val audience: String,
    val realm: String,
    val expiresInMillis: Long
)

class JwtService(private val config: JwtConfig) {
    private val algorithm = Algorithm.HMAC256(config.secret)
    private val verifier: JWTVerifier = JWT.require(algorithm)
        .withIssuer(config.issuer)
        .withAudience(config.audience)
        .build()

    fun generateToken(userId: String): String {
        val now = System.currentTimeMillis()
        return JWT.create()
            .withIssuer(config.issuer)
            .withAudience(config.audience)
            .withClaim("uid", userId)
            .withIssuedAt(Date(now))
            .withExpiresAt(Date(now + config.expiresInMillis))
            .sign(algorithm)
    }

    fun verifier(): JWTVerifier = verifier

    val realm: String
        get() = config.realm
}

fun Application.configureSecurity(dependencies: AppDependencies) {
    install(Authentication) {
        jwt("auth-jwt") {
            realm = dependencies.jwtService.realm
            verifier(dependencies.jwtService.verifier())
            validate { credential ->
                val userId = credential.payload.getClaim("uid")?.asString()
                if (userId != null && dependencies.userRepository.findById(userId) != null) {
                    JWTPrincipal(credential.payload)
                } else {
                    null
                }
            }
            challenge { _, _ ->
                call.respond(
                    HttpStatusCode.Unauthorized,
                    ErrorResponse("Token tidak valid atau sudah kedaluwarsa")
                )
            }
        }
    }
}

fun ApplicationCall.currentUserId(): String? {
    val principal = principal<JWTPrincipal>() ?: return null
    return principal.payload.getClaim("uid")?.asString()
}

fun defaultJwtConfig(config: ApplicationConfig): JwtConfig {
    val expiresInHours = config.propertyOrNull("jwt.expiresInHours")?.getString()?.toLongOrNull() ?: 168L
    return JwtConfig(
        secret = config.propertyOrNull("jwt.secret")?.getString()
            ?: "please-change-this-secret-for-production",
        issuer = config.propertyOrNull("jwt.issuer")?.getString() ?: "auction-api",
        audience = config.propertyOrNull("jwt.audience")?.getString() ?: "auction-android-app",
        realm = config.propertyOrNull("jwt.realm")?.getString() ?: "auction-app",
        expiresInMillis = Duration.ofHours(expiresInHours).toMillis()
    )
}
