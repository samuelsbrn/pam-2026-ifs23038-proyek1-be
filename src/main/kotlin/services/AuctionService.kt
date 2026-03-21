package org.delcom.services

import org.delcom.data.AuctionItemResponse
import org.delcom.data.AuctionListResponse
import org.delcom.data.AuctionQuery
import org.delcom.data.BidResponse
import org.delcom.data.HomeResponse
import org.delcom.data.PlaceBidResponse
import org.delcom.entities.AuctionRecord
import org.delcom.entities.AuctionStatus
import org.delcom.entities.PlaceBidResult
import org.delcom.helpers.toAuctionResponse
import org.delcom.helpers.toBidResponse
import org.delcom.repositories.IAuctionRepository
import org.delcom.repositories.IUserRepository

class AuctionService(
    private val userRepository: IUserRepository,
    private val auctionRepository: IAuctionRepository
) : IAuctionService {

    override fun buildHomeResponse(): HomeResponse {
        val featured = auctionRepository.listAuctions(
            AuctionQuery(
                status = AuctionStatus.OPEN,
                sortBy = "popular",
                page = 1,
                pageSize = 5
            )
        ).items.map(::toAuctionResponse)

        val endingSoon = auctionRepository.listAuctions(
            AuctionQuery(
                status = AuctionStatus.OPEN,
                sortBy = "endingSoon",
                page = 1,
                pageSize = 5
            )
        ).items.map(::toAuctionResponse)

        val recommended = auctionRepository.listAuctions(
            AuctionQuery(
                status = AuctionStatus.OPEN,
                sortBy = "newest",
                page = 1,
                pageSize = 5
            )
        ).items.map(::toAuctionResponse)

        return HomeResponse(
            featured = featured,
            endingSoon = endingSoon,
            recommended = recommended
        )
    }

    override fun listAuctions(query: AuctionQuery): AuctionListResponse {
        val pagedResult = auctionRepository.listAuctions(query)
        val items = pagedResult.items.map(::toAuctionResponse)

        return AuctionListResponse(
            items = items,
            page = pagedResult.page,
            pageSize = pagedResult.pageSize,
            total = pagedResult.total,
            hasNext = pagedResult.hasNext,
            nextPage = pagedResult.nextPage
        )
    }

    override fun findAuctionById(auctionId: String): AuctionRecord? = auctionRepository.findById(auctionId)

    override fun toAuctionResponse(auction: AuctionRecord): AuctionItemResponse {
        return auction.toAuctionResponse(userRepository, auctionRepository.bidCount(auction.id))
    }

    override fun toAuctionDetailResponse(auction: AuctionRecord): AuctionItemResponse {
        val bids = listBids(auction.id)
        return toAuctionResponse(auction).copy(bids = bids)
    }

    override fun listBids(auctionId: String): List<BidResponse> {
        return auctionRepository.listBids(auctionId).map { it.toBidResponse(userRepository) }
    }

    override fun placeBid(auctionId: String, userId: String, amount: Double): PlaceBidResult {
        return auctionRepository.placeBid(auctionId, userId, amount)
    }

    override fun toPlaceBidResponse(result: PlaceBidResult.Success): PlaceBidResponse {
        return PlaceBidResponse(
            bid = result.bid.toBidResponse(userRepository),
            auction = result.auction.toAuctionResponse(userRepository, auctionRepository.bidCount(result.auction.id))
        )
    }
}
