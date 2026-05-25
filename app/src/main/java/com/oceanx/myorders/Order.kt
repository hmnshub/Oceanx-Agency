package com.oceanx.myorders

data class Order(
    val id: String,
    val title: String,
    val dateTime: String,
    val price: String,
    val pickupAddress: String,
    val dropAddress: String,
    val status: String,
    val isBookedAgain: Boolean = false
)
