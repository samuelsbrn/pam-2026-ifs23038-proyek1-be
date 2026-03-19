package org.delcom.data

import org.delcom.entities.AuctionCondition
import org.delcom.entities.AuctionRecord
import org.delcom.entities.AuctionStatus
import org.delcom.helpers.PasswordHelper
import org.delcom.repositories.IAuctionRepository
import org.delcom.repositories.IUserRepository
import java.util.UUID

fun seedInitialData(userRepository: IUserRepository, auctionRepository: IAuctionRepository) {
    val demoSeller = userRepository.createUser(
        name = "Demo Seller",
        email = "seller@auction.dev",
        passwordHash = PasswordHelper.hash("password123")
    ) ?: return

    val demoBuyer = userRepository.createUser(
        name = "Demo Buyer",
        email = "buyer@auction.dev",
        passwordHash = PasswordHelper.hash("password123")
    ) ?: return

    val now = System.currentTimeMillis()
    val oneDay = 24 * 60 * 60 * 1000L

    val samples = listOf(
        CreateAuctionRequest(
            title = "iPhone 13 128GB",
            description = "Kondisi mulus, battery health 88%, fullset.",
            category = "Electronics",
            condition = AuctionCondition.LIKE_NEW,
            startPrice = 6500000.0,
            buyNowPrice = 8500000.0,
            endAt = now + (3 * oneDay),
            imageUrl = "https://example.com/images/iphone13.jpg"
        ),
        CreateAuctionRequest(
            title = "Sneakers Limited Edition",
            description = "Size 42, original, dipakai 2x.",
            category = "Fashion",
            condition = AuctionCondition.LIKE_NEW,
            startPrice = 1200000.0,
            buyNowPrice = 2000000.0,
            endAt = now + (2 * oneDay),
            imageUrl = "https://example.com/images/sneakers.jpg"
        ),
        CreateAuctionRequest(
            title = "Mechanical Keyboard Custom",
            description = "Switch linear, stabilizer sudah di-lube.",
            category = "Electronics",
            condition = AuctionCondition.USED,
            startPrice = 700000.0,
            buyNowPrice = 1250000.0,
            endAt = now + (5 * oneDay),
            imageUrl = "https://example.com/images/keyboard.jpg"
        ),
        CreateAuctionRequest(
            title = "Vintage Vinyl Record",
            description = "Piringan lawas koleksi pribadi, suara masih bagus.",
            category = "Collectibles",
            condition = AuctionCondition.USED,
            startPrice = 350000.0,
            buyNowPrice = 600000.0,
            endAt = now + oneDay,
            imageUrl = "https://example.com/images/vinyl.jpg"
        ),
        CreateAuctionRequest(
            title = "Action Camera 4K",
            description = "Lengkap dengan 2 baterai dan waterproof case.",
            category = "Electronics",
            condition = AuctionCondition.NEW,
            startPrice = 1800000.0,
            buyNowPrice = 2600000.0,
            endAt = now + (4 * oneDay),
            imageUrl = "https://example.com/images/actioncam.jpg"
        ),
        CreateAuctionRequest(
            title = "Jacket Denim",
            description = "Jaket denim pria, ukuran L.",
            category = "Fashion",
            condition = AuctionCondition.USED,
            startPrice = 250000.0,
            buyNowPrice = 450000.0,
            endAt = now + (6 * oneDay),
            imageUrl = "https://example.com/images/jacket.jpg"
        )
    )

    val createdAuctionIds = samples.map {
        auctionRepository.createAuction(demoSeller.id, it).id
    }

    createdAuctionIds.forEachIndexed { index, auctionId ->
        val increment = (index + 1) * 75_000.0
        auctionRepository.placeBid(
            auctionId = auctionId,
            bidderId = demoBuyer.id,
            amount = samples[index].startPrice + increment
        )
    }

    val expiredAuction = AuctionRecord(
        id = UUID.randomUUID().toString(),
        sellerId = demoSeller.id,
        title = "Headphone Lama",
        description = "Unit lama, masih berfungsi.",
        category = "Electronics",
        condition = AuctionCondition.USED,
        status = AuctionStatus.CLOSED,
        startPrice = 300000.0,
        currentPrice = 420000.0,
        buyNowPrice = 600000.0,
        endAt = now - oneDay,
        imageUrl = "https://example.com/images/headphone.jpg",
        createdAt = now - (7 * oneDay),
        updatedAt = now - oneDay
    )
    auctionRepository.seedAuction(expiredAuction)
}
