package org.delcom.data

import kotlinx.serialization.Serializable
import org.delcom.entities.AuctionCondition
import org.delcom.entities.AuctionStatus

@Serializable
data class CreateAuctionRequest(
    val title: String,
    val description: String,
    val category: String,
    val condition: AuctionCondition,
    val startPrice: Double,
    val buyNowPrice: Double? = null,
    val endAt: Long,
    val imageUrl: String? = null
)

@Serializable
data class UpdateAuctionRequest(
    val title: String? = null,
    val description: String? = null,
    val category: String? = null,
    val condition: AuctionCondition? = null,
    val buyNowPrice: Double? = null,
    val endAt: Long? = null,
    val imageUrl: String? = null,
    val status: AuctionStatus? = null
)

@Serializable
data class PlaceBidRequest(
    val amount: Double
)
