package org.delcom.repositories

import org.delcom.data.AuctionQuery
import org.delcom.data.CreateAuctionRequest
import org.delcom.data.PaginatedResult
import org.delcom.data.UpdateAuctionRequest
import org.delcom.entities.AuctionRecord
import org.delcom.entities.BidRecord
import org.delcom.entities.PlaceBidResult

interface IAuctionRepository {
    fun createAuction(sellerId: String, request: CreateAuctionRequest): AuctionRecord
    fun findById(auctionId: String): AuctionRecord?
    fun deleteById(auctionId: String): Boolean
    fun updateAuction(auction: AuctionRecord, request: UpdateAuctionRequest): AuctionRecord
    fun listAuctions(query: AuctionQuery): PaginatedResult<AuctionRecord>
    fun listBids(auctionId: String): List<BidRecord>
    fun placeBid(auctionId: String, bidderId: String, amount: Double): PlaceBidResult
    fun seedAuction(auction: AuctionRecord)
    fun bidCount(auctionId: String): Int
}
