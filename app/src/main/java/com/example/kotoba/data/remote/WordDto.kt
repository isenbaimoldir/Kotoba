package com.example.kotoba.data.remote

import com.google.gson.annotations.SerializedName

/**
 * Data Transfer Objects (DTO) representing the raw API JSON response structure.
 */
data class KanjiWordDto(
    @SerializedName("meanings") val meanings: List<MeaningDto>? = null,
    @SerializedName("variants") val variants: List<VariantDto>? = null,
)

data class MeaningDto(
    @SerializedName("glosses") val glosses: List<String>? = null,
)

data class VariantDto(
    @SerializedName("written") val written: String? = null,
    @SerializedName("pronounced") val pronounced: String? = null,
    @SerializedName("priorities") val priorities: List<String>? = null,
)
