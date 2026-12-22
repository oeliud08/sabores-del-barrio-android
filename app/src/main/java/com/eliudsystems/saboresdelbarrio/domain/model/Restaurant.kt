package com.eliudsystems.saboresdelbarrio.domain.model

data class Restaurant(
    val id: Int,
    val name: String,
    val category: String,
    val description: String,
    val isOpen: Boolean,
    val deliveryText: String
)