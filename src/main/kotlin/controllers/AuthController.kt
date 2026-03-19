package org.delcom.controllers

import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.delcom.data.AppDependencies
import org.delcom.data.AuthResponse
import org.delcom.data.LoginRequest
import org.delcom.data.RegisterRequest
import org.delcom.helpers.PasswordHelper
import org.delcom.helpers.respondError
import org.delcom.helpers.toSummary
import org.delcom.helpers.validateRegisterRequest

fun Route.registerAuthRoutes(dependencies: AppDependencies) {
    val userRepository = dependencies.userRepository

    route("/auth") {
        post("/register") {
            val request = call.receive<RegisterRequest>()
            val validationError = validateRegisterRequest(request)
            if (validationError != null) {
                call.respondError(HttpStatusCode.BadRequest, validationError)
                return@post
            }

            val user = userRepository.createUser(
                name = request.name.trim(),
                email = request.email,
                passwordHash = PasswordHelper.hash(request.password)
            )

            if (user == null) {
                call.respondError(HttpStatusCode.Conflict, "Email sudah terdaftar")
                return@post
            }

            val token = dependencies.jwtService.generateToken(user.id)
            call.respond(HttpStatusCode.Created, AuthResponse(token = token, user = user.toSummary()))
        }

        post("/login") {
            val request = call.receive<LoginRequest>()
            if (request.email.isBlank() || request.password.isBlank()) {
                call.respondError(HttpStatusCode.BadRequest, "Email dan password wajib diisi")
                return@post
            }

            val user = userRepository.findByEmail(request.email)
            if (user == null || !PasswordHelper.verify(request.password, user.passwordHash)) {
                call.respondError(HttpStatusCode.Unauthorized, "Email atau password salah")
                return@post
            }

            val token = dependencies.jwtService.generateToken(user.id)
            call.respond(AuthResponse(token = token, user = user.toSummary()))
        }
    }
}
