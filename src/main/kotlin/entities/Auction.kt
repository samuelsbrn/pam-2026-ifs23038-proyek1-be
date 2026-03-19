package org.delcom.entities

import kotlinx.serialization.Serializable

@Serializable
enum class AuctionStatus {
    OPEN,
    CLOSED,
    SOLD
}

@Serializable
enum class AuctionCondition {
    NEW,
    LIKE_NEW,
    USED,
    DAMAGED
}

data class AuctionRecord(
    val id: String,
    val sellerId: String,
    var title: String,
    var description: String,
    var category: String,
    var condition: AuctionCondition,
    var status: AuctionStatus,
    val startPrice: Double,
    var currentPrice: Double,
    var buyNowPrice: Double? = null,
    var endAt: Long,
    var imageUrl: String? = null,
    val createdAt: Long,
    var updatedAt: Long
)
