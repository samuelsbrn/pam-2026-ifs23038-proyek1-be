package org.delcom.entities

data class BidRecord(
    val id: String,
    val auctionId: String,
    val bidderId: String,
    val amount: Double,
    val createdAt: Long
)

enum class PlaceBidFailure {
    AUCTION_NOT_FOUND,
    AUCTION_NOT_OPEN,
    OWNER_BID_NOT_ALLOWED,
    AMOUNT_TOO_LOW
}

sealed interface PlaceBidResult {
    data class Success(val bid: BidRecord, val auction: AuctionRecord) : PlaceBidResult
    data class Failure(val reason: PlaceBidFailure, val minAllowed: Double? = null) : PlaceBidResult
}
