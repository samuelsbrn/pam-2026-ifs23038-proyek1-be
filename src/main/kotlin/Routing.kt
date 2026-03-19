package org.delcom

import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.delcom.controllers.registerAuctionRoutes
import org.delcom.controllers.registerAuthRoutes
import org.delcom.controllers.registerHomeRoutes
import org.delcom.controllers.registerProfileRoutes
import org.delcom.data.dependencies
import org.delcom.services.AuctionService

fun Application.configureRouting() {
    val dependencies = dependencies()
    val auctionService = AuctionService(
        userRepository = dependencies.userRepository,
        auctionRepository = dependencies.auctionRepository
    )

    routing {
        get("/") {
            call.respond(
                mapOf(
                    "message" to "Auction API is running",
                    "version" to "1.0.0"
                )
            )
        }

        route("/api") {
            registerAuthRoutes(dependencies)
            registerHomeRoutes(auctionService)
            registerAuctionRoutes(dependencies, auctionService)

            authenticate("auth-jwt") {
                registerProfileRoutes(dependencies, auctionService)
            }
        }
    }
}
