package org.delcom.tables

import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table

object BidTable : Table("bids") {
    val id = uuid("id")
    val auctionId = uuid("auction_id").references(AuctionTable.id, onDelete = ReferenceOption.CASCADE)
    val bidderId = uuid("bidder_id").references(UserTable.id, onDelete = ReferenceOption.CASCADE)
    val amount = double("amount")
    val createdAt = long("created_at")

    override val primaryKey = PrimaryKey(id)
}
