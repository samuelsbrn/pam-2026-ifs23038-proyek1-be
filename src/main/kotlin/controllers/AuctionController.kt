package org.delcom.controllers

import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.delcom.data.AppDependencies
import org.delcom.data.AuctionQuery
import org.delcom.data.CreateAuctionRequest
import org.delcom.data.DataResponse
import org.delcom.data.PlaceBidRequest
import org.delcom.data.UpdateAuctionRequest
import org.delcom.entities.AuctionStatus
import org.delcom.entities.PlaceBidFailure
import org.delcom.entities.PlaceBidResult
import org.delcom.helpers.respondError
import org.delcom.helpers.validateCreateAuctionRequest
import org.delcom.helpers.validateUpdateAuctionRequest
import org.delcom.services.IAuctionService
import org.delcom.services.currentUserId

fun Route.registerAuctionRoutes(
    dependencies: AppDependencies,
    auctionService: IAuctionService
) {
    val auctionRepository = dependencies.auctionRepository

    route("/auctions") {
        get {
            val limit = call.request.queryParameters["limit"]?.toIntOrNull()
                ?: call.request.queryParameters["pageSize"]?.toIntOrNull()
                ?: 10
            val safeLimit = limit.coerceAtLeast(1)

            val page = call.request.queryParameters["page"]?.toIntOrNull()
                ?.takeIf { it > 0 }
                ?: run {
                    val offset = call.request.queryParameters["offset"]?.toIntOrNull()
                        ?.coerceAtLeast(0)
                    if (offset == null) 1 else (offset / safeLimit) + 1
                }

            val query = AuctionQuery(
                search = call.request.queryParameters["search"],
                category = call.request.queryParameters["category"],
                status = call.request.queryParameters["status"]
                    ?.uppercase()
                    ?.let { runCatching { AuctionStatus.valueOf(it) }.getOrNull() },
                minPrice = call.request.queryParameters["minPrice"]?.toDoubleOrNull(),
                maxPrice = call.request.queryParameters["maxPrice"]?.toDoubleOrNull(),
                sellerId = call.request.queryParameters["sellerId"],
                sortBy = call.request.queryParameters["sortBy"] ?: "newest",
                page = page,
                pageSize = safeLimit
            )
            call.respond(auctionService.listAuctions(query))
        }

        get("/{id}") {
            val auctionId = call.parameters["id"]
            if (auctionId.isNullOrBlank()) {
                call.respondError(HttpStatusCode.BadRequest, "ID auction tidak valid")
                return@get
            }

            val auction = auctionService.findAuctionById(auctionId)
            if (auction == null) {
                call.respondError(HttpStatusCode.NotFound, "Data auction tidak ditemukan")
                return@get
            }

            call.respond(auctionService.toAuctionDetailResponse(auction))
        }

        get("/{id}/bids") {
            val auctionId = call.parameters["id"]
            if (auctionId.isNullOrBlank()) {
                call.respondError(HttpStatusCode.BadRequest, "ID auction tidak valid")
                return@get
            }

            if (auctionService.findAuctionById(auctionId) == null) {
                call.respondError(HttpStatusCode.NotFound, "Data auction tidak ditemukan")
                return@get
            }

            call.respond(auctionService.listBids(auctionId))
        }

        authenticate("auth-jwt") {
            post {
                val userId = call.currentUserId()
                if (userId == null) {
                    call.respondError(HttpStatusCode.Unauthorized, "Unauthorized")
                    return@post
                }

                val request = call.receive<CreateAuctionRequest>()
                val validationError = validateCreateAuctionRequest(request)
                if (validationError != null) {
                    call.respondError(HttpStatusCode.BadRequest, validationError)
                    return@post
                }

                val auction = auctionRepository.createAuction(userId, request)
                call.respond(HttpStatusCode.Created, auctionService.toAuctionResponse(auction))
            }

            put("/{id}") {
                val userId = call.currentUserId()
                if (userId == null) {
                    call.respondError(HttpStatusCode.Unauthorized, "Unauthorized")
                    return@put
                }

                val auctionId = call.parameters["id"]
                if (auctionId.isNullOrBlank()) {
                    call.respondError(HttpStatusCode.BadRequest, "ID auction tidak valid")
                    return@put
                }

                val auction = auctionService.findAuctionById(auctionId)
                if (auction == null) {
                    call.respondError(HttpStatusCode.NotFound, "Data auction tidak ditemukan")
                    return@put
                }

                if (auction.sellerId != userId) {
                    call.respondError(HttpStatusCode.Forbidden, "Anda tidak memiliki akses mengubah data ini")
                    return@put
                }

                val request = call.receive<UpdateAuctionRequest>()
                val validationError = validateUpdateAuctionRequest(auction, request)
                if (validationError != null) {
                    call.respondError(HttpStatusCode.BadRequest, validationError)
                    return@put
                }

                val updatedAuction = auctionRepository.updateAuction(auction, request)
                call.respond(auctionService.toAuctionResponse(updatedAuction))
            }

            delete("/{id}") {
                val userId = call.currentUserId()
                if (userId == null) {
                    call.respondError(HttpStatusCode.Unauthorized, "Unauthorized")
                    return@delete
                }

                val auctionId = call.parameters["id"]
                if (auctionId.isNullOrBlank()) {
                    call.respondError(HttpStatusCode.BadRequest, "ID auction tidak valid")
                    return@delete
                }

                val auction = auctionService.findAuctionById(auctionId)
                if (auction == null) {
                    call.respondError(HttpStatusCode.NotFound, "Data auction tidak ditemukan")
                    return@delete
                }

                if (auction.sellerId != userId) {
                    call.respondError(HttpStatusCode.Forbidden, "Anda tidak memiliki akses menghapus data ini")
                    return@delete
                }

                auctionRepository.deleteById(auctionId)
                call.respond(DataResponse(message = "Data auction berhasil dihapus", id = auctionId))
            }

            post("/{id}/bids") {
                val userId = call.currentUserId()
                if (userId == null) {
                    call.respondError(HttpStatusCode.Unauthorized, "Unauthorized")
                    return@post
                }

                val auctionId = call.parameters["id"]
                if (auctionId.isNullOrBlank()) {
                    call.respondError(HttpStatusCode.BadRequest, "ID auction tidak valid")
                    return@post
                }

                val request = call.receive<PlaceBidRequest>()
                if (request.amount <= 0.0) {
                    call.respondError(HttpStatusCode.BadRequest, "Nilai bid harus lebih dari 0")
                    return@post
                }

                when (val result = auctionService.placeBid(auctionId, userId, request.amount)) {
                    is PlaceBidResult.Success -> {
                        call.respond(HttpStatusCode.Created, auctionService.toPlaceBidResponse(result))
                    }

                    is PlaceBidResult.Failure -> {
                        when (result.reason) {
                            PlaceBidFailure.AUCTION_NOT_FOUND -> {
                                call.respondError(HttpStatusCode.NotFound, "Data auction tidak ditemukan")
                            }

                            PlaceBidFailure.AUCTION_NOT_OPEN -> {
                                call.respondError(HttpStatusCode.BadRequest, "Auction sudah ditutup")
                            }

                            PlaceBidFailure.OWNER_BID_NOT_ALLOWED -> {
                                call.respondError(HttpStatusCode.BadRequest, "Pemilik auction tidak boleh melakukan bid")
                            }

                            PlaceBidFailure.AMOUNT_TOO_LOW -> {
                                val minText = result.minAllowed?.let { " Minimal: $it" } ?: ""
                                call.respondError(HttpStatusCode.BadRequest, "Nilai bid terlalu kecil.$minText")
                            }
                        }
                    }
                }
            }
        }
    }
}
