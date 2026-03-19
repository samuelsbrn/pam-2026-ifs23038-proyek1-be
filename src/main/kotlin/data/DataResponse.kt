package org.delcom.data

import kotlinx.serialization.Serializable

@Serializable
data class DataResponse(
    val message: String,
    val id: String? = null
)
