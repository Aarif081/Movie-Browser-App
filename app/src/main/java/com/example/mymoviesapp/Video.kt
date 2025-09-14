package com.example.mymoviesapp

import com.google.gson.annotations.SerializedName

data class Video(
    val id: String,

    @SerializedName("key")
    val videoKey: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("site")
    val site: String,

    @SerializedName("type")
    val type: String
)
