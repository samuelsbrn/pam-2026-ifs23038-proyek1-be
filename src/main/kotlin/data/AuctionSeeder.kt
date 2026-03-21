package org.delcom.data

import org.delcom.repositories.IAuctionRepository
import org.delcom.repositories.IUserRepository

fun seedInitialData(userRepository: IUserRepository, auctionRepository: IAuctionRepository) {
    // Menghapus semua data awal agar user bisa menambahkan datanya sendiri
    // Dan data tidak akan terhapus kecuali dihapus manual oleh user
}
