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
    val runtimeArgs = buildList {
        addAll(args)
        val hasExplicitPortArg = args.any { it == "-port" || it.startsWith("-port=") }
        if (!hasExplicitPortArg) {
            val envPort = System.getenv("PORT")?.toIntOrNull()
                ?: System.getenv("APP_PORT")?.toIntOrNull()
            if (envPort != null) {
                add("-port=$envPort")
            }
        }

        val hasExplicitHostArg = args.any { it == "-host" || it.startsWith("-host=") }
        if (!hasExplicitHostArg) {
            val envHost = System.getenv("HOST")?.trim()?.takeIf { it.isNotEmpty() }
                ?: System.getenv("APP_HOST")?.trim()?.takeIf { it.isNotEmpty() }
            if (envHost != null) {
                add("-host=$envHost")
            }
        }
    }.toTypedArray()

    io.ktor.server.netty.EngineMain.main(runtimeArgs)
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
