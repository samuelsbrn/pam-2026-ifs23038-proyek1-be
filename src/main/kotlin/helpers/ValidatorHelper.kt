package org.delcom.helpers

import org.delcom.data.CreateAuctionRequest
import org.delcom.data.RegisterRequest
import org.delcom.data.UpdateAuctionRequest
import org.delcom.data.UpdateProfileRequest
import org.delcom.entities.AuctionRecord

fun validateRegisterRequest(request: RegisterRequest): String? {
    if (request.name.isBlank()) return "Nama wajib diisi"
    if (!request.email.matches(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"))) return "Format email tidak valid"
    if (request.password.length < 6) return "Password minimal 6 karakter"
    return null
}

fun validateUpdateProfileRequest(request: UpdateProfileRequest): String? {
    if (request.name != null && request.name.isBlank()) return "Nama tidak boleh kosong"
    if (request.avatarUrl != null && request.avatarUrl.isBlank()) return "Avatar URL tidak boleh kosong"
    return null
}

fun validateCreateAuctionRequest(request: CreateAuctionRequest): String? {
    if (request.title.isBlank()) return "Judul auction wajib diisi"
    if (request.description.isBlank()) return "Deskripsi auction wajib diisi"
    if (request.category.isBlank()) return "Kategori auction wajib diisi"
    if (request.startPrice <= 0.0) return "Harga awal harus lebih dari 0"
    if (request.buyNowPrice != null && request.buyNowPrice <= request.startPrice) {
        return "Buy now price harus lebih besar dari harga awal"
    }
    if (request.endAt <= System.currentTimeMillis()) return "Waktu akhir auction harus di masa depan"
    return null
}

fun validateUpdateAuctionRequest(auction: AuctionRecord, request: UpdateAuctionRequest): String? {
    if (request.title != null && request.title.isBlank()) return "Judul auction tidak boleh kosong"
    if (request.description != null && request.description.isBlank()) return "Deskripsi auction tidak boleh kosong"
    if (request.category != null && request.category.isBlank()) return "Kategori auction tidak boleh kosong"
    if (request.buyNowPrice != null && request.buyNowPrice <= auction.currentPrice) {
        return "Buy now price harus lebih besar dari harga saat ini"
    }
    if (request.endAt != null && request.endAt <= System.currentTimeMillis()) {
        return "Waktu akhir auction harus di masa depan"
    }
    return null
}
