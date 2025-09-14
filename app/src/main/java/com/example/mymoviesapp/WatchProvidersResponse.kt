package com.example.mymoviesapp

import com.google.gson.annotations.SerializedName

data class WatchProvidersResponse(
    val id: Int? = null,   // TMDB returns movie ID
    val results: Map<String, CountryProvider>
)

data class CountryProvider(
    val link: String?,
    val flatrate: List<Provider>?
)

data class Provider(
    @SerializedName("provider_id")
    val providerId: Int,

    @SerializedName("provider_name")
    val providerName: String,   // 👈 Use this field

    @SerializedName("logo_path")
    val logoPath: String?
)
