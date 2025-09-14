package com.example.mymoviesapp

import com.google.gson.annotations.SerializedName

data class GetMoviesResponse(
    @SerializedName("results") val movies: List<Movie>
)
