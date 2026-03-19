package org.delcom.tables

import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table

object AuctionTable : Table("auctions") {
    val id = uuid("id")
    val sellerId = uuid("seller_id").references(UserTable.id, onDelete = ReferenceOption.CASCADE)
    val title = varchar("title", 150)
    val description = text("description")
    val category = varchar("category", 100)
    val condition = varchar("condition", 20)
    val status = varchar("status", 20)
    val startPrice = double("start_price")
    val currentPrice = double("current_price")
    val buyNowPrice = double("buy_now_price").nullable()
    val endAt = long("end_at")
    val imageUrl = varchar("image_url", 255).nullable()
    val createdAt = long("created_at")
    val updatedAt = long("updated_at")

    override val primaryKey = PrimaryKey(id)
}
