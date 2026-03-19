package org.delcom.helpers

import org.delcom.data.AuctionListResponse

fun AuctionListResponse.isEmptyResult(): Boolean = items.isEmpty()
