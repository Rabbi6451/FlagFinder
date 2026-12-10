package com.example.flagguessing.model

data class MistakeItem(
    val countryId: String,
    val countryName: String,
    val capital: String,
    val categoryId: String,
    val flagResOrUrl: String,
    var mistakeCount: Int = 1
)
