package org.delcom

import io.ktor.server.application.*
import org.delcom.data.AppDependencies
import org.delcom.data.seedInitialData
import org.delcom.data.setDependencies
import org.delcom.repositories.AuctionRepository
import org.delcom.repositories.UserRepository
import org.delcom.services.JwtService
import org.delcom.services.configureSecurity
import org.delcom.services.defaultJwtConfig

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    val userRepository = UserRepository()
    val auctionRepository = AuctionRepository()
    seedInitialData(userRepository, auctionRepository)
    val jwtService = JwtService(defaultJwtConfig(environment.config))
    val appDependencies = AppDependencies(
        userRepository = userRepository,
        auctionRepository = auctionRepository,
        jwtService = jwtService
    )
    setDependencies(appDependencies)

    configureHTTP()
    configureSerialization()
    configureSecurity(appDependencies)
    configureRouting()
}
