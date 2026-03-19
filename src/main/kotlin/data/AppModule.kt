package org.delcom.data

import io.ktor.server.application.*
import io.ktor.util.*
import org.delcom.repositories.IAuctionRepository
import org.delcom.repositories.IUserRepository
import org.delcom.services.JwtService

data class AppDependencies(
    val userRepository: IUserRepository,
    val auctionRepository: IAuctionRepository,
    val jwtService: JwtService
)

private val dependenciesKey = AttributeKey<AppDependencies>("app.dependencies")

fun Application.setDependencies(dependencies: AppDependencies) {
    attributes.put(dependenciesKey, dependencies)
}

fun Application.dependencies(): AppDependencies = attributes[dependenciesKey]
