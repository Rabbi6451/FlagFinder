package com.example.flagguessing.model

import com.google.gson.annotations.SerializedName

data class Country(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("continent") val continent: String,
    @SerializedName("capital") val capital: String,
    @SerializedName("flagAssetName") val flagAssetName: String,
    @SerializedName("mapAssetName") val mapAssetName: String,
    @SerializedName("nationalFood") val nationalFood: String,
    @SerializedName("foodHint") val foodHint: String,
    @SerializedName("traditionalClothes") val traditionalClothes: String,
    @SerializedName("clothesHint") val clothesHint: String,
    @SerializedName("popularSport") val popularSport: String,
    @SerializedName("sportHint") val sportHint: String
)
