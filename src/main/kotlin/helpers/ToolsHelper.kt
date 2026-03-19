package org.delcom.helpers

fun toSafePage(value: Int?): Int = (value ?: 1).coerceAtLeast(1)

fun toSafePageSize(value: Int?): Int = (value ?: 10).coerceIn(1, 50)
