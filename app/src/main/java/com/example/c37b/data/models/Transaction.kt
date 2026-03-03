package com.example.c37b.data.models

data class Transaction(
    val id: String = "",
    val productId: String = "",
    val productName: String = "",
    val quantity: Int = 0,
    val type: String = "", // "stock_in" or "stock_out"
    val timestamp: Long = System.currentTimeMillis()
)
