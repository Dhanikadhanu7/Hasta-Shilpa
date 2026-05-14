package com.example.hastashilpa.data

/** Lightweight model for RecyclerView rows mapped from one design object. */
data class Product(
    val id: String,
    val name: String,
    val description: String,
    val priceText: String,
    val artisanName: String,
    val category: String,
    val material: String,
    val imageUrl: String,
)
