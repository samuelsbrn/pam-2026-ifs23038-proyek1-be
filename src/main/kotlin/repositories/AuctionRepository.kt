package org.delcom.repositories

import org.delcom.data.AuctionQuery
import org.delcom.data.CreateAuctionRequest
import org.delcom.data.PaginatedResult
import org.delcom.data.UpdateAuctionRequest
import org.delcom.entities.AuctionRecord
import org.delcom.entities.AuctionStatus
import org.delcom.entities.BidRecord
import org.delcom.entities.PlaceBidFailure
import org.delcom.entities.PlaceBidResult
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class AuctionRepository : IAuctionRepository {
    private val auctionsById = ConcurrentHashMap<String, AuctionRecord>()
    private val bidsByAuctionId = ConcurrentHashMap<String, MutableList<BidRecord>>()

    override fun createAuction(
        sellerId: String,
        request: CreateAuctionRequest
    ): AuctionRecord {
        val now = System.currentTimeMillis()
        val auction = AuctionRecord(
            id = UUID.randomUUID().toString(),
            sellerId = sellerId,
            title = request.title.trim(),
            description = request.description.trim(),
            category = request.category.trim(),
            condition = request.condition,
            status = AuctionStatus.OPEN,
            startPrice = request.startPrice,
            currentPrice = request.startPrice,
            buyNowPrice = request.buyNowPrice,
            endAt = request.endAt,
            imageUrl = request.imageUrl?.trim(),
            createdAt = now,
            updatedAt = now
        )
        auctionsById[auction.id] = auction
        bidsByAuctionId[auction.id] = mutableListOf()
        return auction
    }

    override fun findById(auctionId: String): AuctionRecord? {
        val auction = auctionsById[auctionId] ?: return null
        closeIfExpired(auction)
        return auction
    }

    override fun deleteById(auctionId: String): Boolean {
        val removedAuction = auctionsById.remove(auctionId) ?: return false
        bidsByAuctionId.remove(removedAuction.id)
        return true
    }

    override fun updateAuction(auction: AuctionRecord, request: UpdateAuctionRequest): AuctionRecord {
        val now = System.currentTimeMillis()
        synchronized(this) {
            request.title?.let { auction.title = it.trim() }
            request.description?.let { auction.description = it.trim() }
            request.category?.let { auction.category = it.trim() }
            request.condition?.let { auction.condition = it }
            request.buyNowPrice?.let { auction.buyNowPrice = it }
            request.endAt?.let { auction.endAt = it }
            request.imageUrl?.let { auction.imageUrl = it.trim() }
            request.status?.let { auction.status = it }
            closeIfExpired(auction)
            auction.updatedAt = now
            return auction
        }
    }

    override fun listAuctions(query: AuctionQuery): PaginatedResult<AuctionRecord> {
        val now = System.currentTimeMillis()
        val normalizedSearch = query.search?.trim()?.lowercase()?.takeIf { it.isNotBlank() }
        val normalizedCategory = query.category?.trim()?.lowercase()?.takeIf { it.isNotBlank() }
        val normalizedSellerId = query.sellerId?.trim()?.takeIf { it.isNotBlank() }
        val safePage = query.page.coerceAtLeast(1)
        val safePageSize = query.pageSize.coerceIn(1, 50)

        val filtered = auctionsById.values
            .asSequence()
            .onEach { auction ->
                if (auction.status == AuctionStatus.OPEN && auction.endAt <= now) {
                    auction.status = AuctionStatus.CLOSED
                    auction.updatedAt = now
                }
            }
            .filter { auction ->
                normalizedSearch == null ||
                    auction.title.lowercase().contains(normalizedSearch) ||
                    auction.description.lowercase().contains(normalizedSearch)
            }
            .filter { auction ->
                normalizedCategory == null || auction.category.lowercase() == normalizedCategory
            }
            .filter { auction ->
                query.status == null || auction.status == query.status
            }
            .filter { auction ->
                query.minPrice == null || auction.currentPrice >= query.minPrice
            }
            .filter { auction ->
                query.maxPrice == null || auction.currentPrice <= query.maxPrice
            }
            .filter { auction ->
                normalizedSellerId == null || auction.sellerId == normalizedSellerId
            }
            .toList()

        val sorted = when (query.sortBy.trim().lowercase()) {
            "endingsoon", "ending" -> filtered.sortedWith(compareBy(AuctionRecord::endAt, AuctionRecord::createdAt))
            "priceasc" -> filtered.sortedWith(compareBy(AuctionRecord::currentPrice, AuctionRecord::createdAt))
            "pricedesc" -> filtered.sortedWith(compareByDescending<AuctionRecord> { it.currentPrice }.thenByDescending { it.createdAt })
            "popular" -> filtered.sortedWith(compareByDescending<AuctionRecord> { bidsByAuctionId[it.id]?.size ?: 0 }.thenByDescending { it.createdAt })
            else -> filtered.sortedByDescending { it.createdAt }
        }

        val total = sorted.size
        val startIndex = ((safePage - 1) * safePageSize).coerceAtLeast(0)
        if (startIndex >= total) {
            return PaginatedResult(
                items = emptyList(),
                page = safePage,
                pageSize = safePageSize,
                total = total,
                hasNext = false,
                nextPage = null
            )
        }

        val endIndex = (startIndex + safePageSize).coerceAtMost(total)
        val pageItems = sorted.subList(startIndex, endIndex)
        val hasNext = endIndex < total

        return PaginatedResult(
            items = pageItems,
            page = safePage,
            pageSize = safePageSize,
            total = total,
            hasNext = hasNext,
            nextPage = if (hasNext) safePage + 1 else null
        )
    }

    override fun listBids(auctionId: String): List<BidRecord> {
        return bidsByAuctionId[auctionId]
            ?.sortedByDescending { it.createdAt }
            ?: emptyList()
    }

    override fun placeBid(auctionId: String, bidderId: String, amount: Double): PlaceBidResult {
        synchronized(this) {
            val auction = auctionsById[auctionId] ?: return PlaceBidResult.Failure(PlaceBidFailure.AUCTION_NOT_FOUND)
            closeIfExpired(auction)
            if (auction.status != AuctionStatus.OPEN) {
                return PlaceBidResult.Failure(PlaceBidFailure.AUCTION_NOT_OPEN)
            }
            if (auction.sellerId == bidderId) {
                return PlaceBidResult.Failure(PlaceBidFailure.OWNER_BID_NOT_ALLOWED)
            }
            if (amount <= auction.currentPrice) {
                return PlaceBidResult.Failure(
                    reason = PlaceBidFailure.AMOUNT_TOO_LOW,
                    minAllowed = auction.currentPrice + 1
                )
            }

            val bid = BidRecord(
                id = UUID.randomUUID().toString(),
                auctionId = auctionId,
                bidderId = bidderId,
                amount = amount,
                createdAt = System.currentTimeMillis()
            )
            bidsByAuctionId.computeIfAbsent(auctionId) { mutableListOf() }.add(bid)
            auction.currentPrice = amount
            if (auction.buyNowPrice != null && amount >= auction.buyNowPrice!!) {
                auction.status = AuctionStatus.SOLD
            }
            auction.updatedAt = System.currentTimeMillis()

            return PlaceBidResult.Success(bid, auction)
        }
    }

    override fun seedAuction(auction: AuctionRecord) {
        auctionsById[auction.id] = auction
        bidsByAuctionId.putIfAbsent(auction.id, mutableListOf())
    }

    private fun closeIfExpired(auction: AuctionRecord) {
        if (auction.status == AuctionStatus.OPEN && auction.endAt <= System.currentTimeMillis()) {
            auction.status = AuctionStatus.CLOSED
            auction.updatedAt = System.currentTimeMillis()
        }
    }

    override fun bidCount(auctionId: String): Int = bidsByAuctionId[auctionId]?.size ?: 0
}
