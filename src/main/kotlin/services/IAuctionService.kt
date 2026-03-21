package org.delcom.services

import org.delcom.data.AuctionListResponse
import org.delcom.data.AuctionQuery
import org.delcom.data.BidResponse
import org.delcom.data.HomeResponse
import org.delcom.data.PlaceBidResponse
import org.delcom.entities.AuctionRecord
import org.delcom.entities.PlaceBidResult

interface IAuctionService {
    fun buildHomeResponse(): HomeResponse
    fun listAuctions(query: AuctionQuery): AuctionListResponse
    fun findAuctionById(auctionId: String): AuctionRecord?
    fun toAuctionResponse(auction: AuctionRecord): org.delcom.data.AuctionItemResponse
    fun toAuctionDetailResponse(auction: AuctionRecord): org.delcom.data.AuctionItemResponse
    fun listBids(auctionId: String): List<BidResponse>
    fun placeBid(auctionId: String, userId: String, amount: Double): PlaceBidResult
    fun toPlaceBidResponse(result: PlaceBidResult.Success): PlaceBidResponse
}
