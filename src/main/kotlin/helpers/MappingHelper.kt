package org.delcom.helpers

import org.delcom.data.AuctionItemResponse
import org.delcom.data.BidResponse
import org.delcom.data.UserProfileResponse
import org.delcom.data.UserSummary
import org.delcom.entities.AuctionRecord
import org.delcom.entities.BidRecord
import org.delcom.entities.UserRecord
import org.delcom.repositories.IUserRepository

fun UserRecord.toSummary(): UserSummary {
    return UserSummary(
        id = id,
        name = name,
        email = email,
        avatarUrl = avatarUrl
    )
}

fun UserRecord.toProfileResponse(): UserProfileResponse {
    return UserProfileResponse(
        id = id,
        name = name,
        email = email,
        bio = bio,
        avatarUrl = avatarUrl,
        joinedAt = createdAt
    )
}

fun AuctionRecord.toAuctionResponse(userRepository: IUserRepository, bidCount: Int): AuctionItemResponse {
    val seller = userRepository.findById(sellerId)?.toSummary()
        ?: UserSummary(
            id = sellerId,
            name = "Unknown Seller",
            email = "unknown@auction.local"
        )

    return AuctionItemResponse(
        id = id,
        title = title,
        description = description,
        category = category,
        condition = condition,
        status = status,
        startPrice = startPrice,
        currentPrice = currentPrice,
        buyNowPrice = buyNowPrice,
        endAt = endAt,
        imageUrl = imageUrl,
        bidCount = bidCount,
        seller = seller,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun BidRecord.toBidResponse(userRepository: IUserRepository): BidResponse {
    val bidder = userRepository.findById(bidderId)?.toSummary()
        ?: UserSummary(
            id = bidderId,
            name = "Unknown Bidder",
            email = "unknown@auction.local"
        )

    return BidResponse(
        id = id,
        auctionId = auctionId,
        bidder = bidder,
        amount = amount,
        createdAt = createdAt
    )
}
