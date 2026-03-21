package org.delcom.data

import kotlinx.serialization.Serializable
import org.delcom.entities.AuctionCondition
import org.delcom.entities.AuctionStatus

@Serializable
data class AuctionItemResponse(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val condition: AuctionCondition,
    val status: AuctionStatus,
    val startPrice: Double,
    val currentPrice: Double,
    val buyNowPrice: Double? = null,
    val endAt: Long,
    val imageUrl: String? = null,
    val bidCount: Int,
    val bids: List<BidResponse> = emptyList(),
    val seller: UserSummary,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
data class BidResponse(
    val id: String,
    val auctionId: String,
    val bidder: UserSummary,
    val amount: Double,
    val createdAt: Long
)

@Serializable
data class PlaceBidResponse(
    val bid: BidResponse,
    val auction: AuctionItemResponse
)

@Serializable
data class AuctionListResponse(
    val items: List<AuctionItemResponse>,
    val page: Int,
    val pageSize: Int,
    val total: Int,
    val hasNext: Boolean,
    val nextPage: Int? = null
)

@Serializable
data class HomeResponse(
    val featured: List<AuctionItemResponse>,
    val endingSoon: List<AuctionItemResponse>,
    val recommended: List<AuctionItemResponse>
)
