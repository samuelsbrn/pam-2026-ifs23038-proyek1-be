package org.delcom.controllers

import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.delcom.data.AppDependencies
import org.delcom.data.AuctionQuery
import org.delcom.data.UpdateProfileRequest
import org.delcom.entities.AuctionStatus
import org.delcom.helpers.respondError
import org.delcom.helpers.toProfileResponse
import org.delcom.helpers.validateUpdateProfileRequest
import org.delcom.services.IAuctionService
import org.delcom.services.currentUserId

fun Route.registerProfileRoutes(
    dependencies: AppDependencies,
    auctionService: IAuctionService
) {
    val userRepository = dependencies.userRepository

    get("/profile") {
        val userId = call.currentUserId()
        if (userId == null) {
            call.respondError(HttpStatusCode.Unauthorized, "Unauthorized")
            return@get
        }

        val user = userRepository.findById(userId)
        if (user == null) {
            call.respondError(HttpStatusCode.NotFound, "User tidak ditemukan")
            return@get
        }

        call.respond(user.toProfileResponse())
    }

    put("/profile") {
        val userId = call.currentUserId()
        if (userId == null) {
            call.respondError(HttpStatusCode.Unauthorized, "Unauthorized")
            return@put
        }

        val request = call.receive<UpdateProfileRequest>()
        val validationError = validateUpdateProfileRequest(request)
        if (validationError != null) {
            call.respondError(HttpStatusCode.BadRequest, validationError)
            return@put
        }

        val updatedUser = userRepository.updateProfile(userId, request)
        if (updatedUser == null) {
            call.respondError(HttpStatusCode.NotFound, "User tidak ditemukan")
            return@put
        }

        call.respond(updatedUser.toProfileResponse())
    }

    get("/profile/auctions") {
        val userId = call.currentUserId()
        if (userId == null) {
            call.respondError(HttpStatusCode.Unauthorized, "Unauthorized")
            return@get
        }

        val query = AuctionQuery(
            status = call.request.queryParameters["status"]
                ?.uppercase()
                ?.let { runCatching { AuctionStatus.valueOf(it) }.getOrNull() },
            sellerId = userId,
            sortBy = call.request.queryParameters["sortBy"] ?: "newest",
            page = call.request.queryParameters["page"]?.toIntOrNull() ?: 1,
            pageSize = call.request.queryParameters["pageSize"]?.toIntOrNull() ?: 10
        )

        call.respond(auctionService.listAuctions(query))
    }
}
