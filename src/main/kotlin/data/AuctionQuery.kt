package org.delcom.data

import org.delcom.entities.AuctionStatus

data class AuctionQuery(
    val search: String? = null,
    val category: String? = null,
    val status: AuctionStatus? = null,
    val minPrice: Double? = null,
    val maxPrice: Double? = null,
    val sellerId: String? = null,
    val sortBy: String = "newest",
    val page: Int = 1,
    val pageSize: Int = 10
)

data class PaginatedResult<T>(
    val items: List<T>,
    val page: Int,
    val pageSize: Int,
    val total: Int,
    val hasNext: Boolean,
    val nextPage: Int?
)
