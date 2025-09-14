package com.example.mymoviesapp

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface Api {

    @GET("movie/popular")
    fun getPopularMovies(
        @Query("page") page: Int,
        @Query("api_key") apiKey: String = MoviesRepository.API_KEY
    ): Call<GetMoviesResponse>

    @GET("movie/top_rated")
    fun getTopRatedMovies(
        @Query("page") page: Int,
        @Query("api_key") apiKey: String = MoviesRepository.API_KEY
    ): Call<GetMoviesResponse>

    @GET("movie/upcoming")
    fun getUpcomingMovies(
        @Query("page") page: Int,
        @Query("api_key") apiKey: String = MoviesRepository.API_KEY
    ): Call<GetMoviesResponse>

    @GET("search/movie")
    fun searchMovies(
        @Query("query") query: String,
        @Query("page") page: Int,
        @Query("api_key") apiKey: String = MoviesRepository.API_KEY
    ): Call<GetMoviesResponse>

    @GET("movie/{movie_id}/watch/providers")
    fun getWatchProviders(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String = MoviesRepository.API_KEY
    ): Call<WatchProvidersResponse>

    // ✅ Trailers endpoint
    @GET("movie/{movie_id}/videos")
    fun getMovieVideos(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String = MoviesRepository.API_KEY
    ): Call<VideosResponse>
}
