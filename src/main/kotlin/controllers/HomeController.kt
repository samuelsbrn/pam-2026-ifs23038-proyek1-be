package org.delcom.controllers

import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.delcom.services.IAuctionService

fun Route.registerHomeRoutes(auctionService: IAuctionService) {
    get("/home") {
        call.respond(auctionService.buildHomeResponse())
    }
}
