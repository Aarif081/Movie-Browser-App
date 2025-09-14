package com.example.mymoviesapp

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

object MoviesRepository {

    // ✅ Your TMDB API key
    const val API_KEY = "498d6f0c2d8032d8ba551bff4c8da61c"

    private val api = RetrofitInstance.api

    fun getPopularMovies(page: Int, onSuccess: (List<Movie>) -> Unit, onError: () -> Unit) {
        api.getPopularMovies(page).enqueue(object : Callback<GetMoviesResponse> {
            override fun onResponse(
                call: Call<GetMoviesResponse>,
                response: Response<GetMoviesResponse>
            ) {
                if (response.isSuccessful) {
                    onSuccess(response.body()?.movies ?: emptyList())
                } else onError()
            }

            override fun onFailure(call: Call<GetMoviesResponse>, t: Throwable) = onError()
        })
    }

    fun getTopRatedMovies(page: Int, onSuccess: (List<Movie>) -> Unit, onError: () -> Unit) {
        api.getTopRatedMovies(page).enqueue(object : Callback<GetMoviesResponse> {
            override fun onResponse(
                call: Call<GetMoviesResponse>,
                response: Response<GetMoviesResponse>
            ) {
                if (response.isSuccessful) {
                    onSuccess(response.body()?.movies ?: emptyList())
                } else onError()
            }

            override fun onFailure(call: Call<GetMoviesResponse>, t: Throwable) = onError()
        })
    }

    fun getUpcomingMovies(page: Int, onSuccess: (List<Movie>) -> Unit, onError: () -> Unit) {
        api.getUpcomingMovies(page).enqueue(object : Callback<GetMoviesResponse> {
            override fun onResponse(
                call: Call<GetMoviesResponse>,
                response: Response<GetMoviesResponse>
            ) {
                if (response.isSuccessful) {
                    onSuccess(response.body()?.movies ?: emptyList())
                } else onError()
            }

            override fun onFailure(call: Call<GetMoviesResponse>, t: Throwable) = onError()
        })
    }

    fun searchMovies(query: String, page: Int, onSuccess: (List<Movie>) -> Unit, onError: () -> Unit) {
        api.searchMovies(query, page).enqueue(object : Callback<GetMoviesResponse> {
            override fun onResponse(
                call: Call<GetMoviesResponse>,
                response: Response<GetMoviesResponse>
            ) {
                if (response.isSuccessful) {
                    onSuccess(response.body()?.movies ?: emptyList())
                } else onError()
            }

            override fun onFailure(call: Call<GetMoviesResponse>, t: Throwable) = onError()
        })
    }

    // ✅ Fetch watch providers
    fun getWatchProviders(movieId: Int, onSuccess: (List<String>) -> Unit, onError: () -> Unit) {
        api.getWatchProviders(movieId).enqueue(object : Callback<WatchProvidersResponse> {
            override fun onResponse(
                call: Call<WatchProvidersResponse>,
                response: Response<WatchProvidersResponse>
            ) {
                if (response.isSuccessful && response.body() != null) {
                    val results = response.body()!!.results
                    // 👇 FIX: Use `providerName` (not provider_name)
                    val providers = results["IN"]?.flatrate?.map { it.providerName } ?: emptyList()
                    onSuccess(providers)
                } else onError()
            }

            override fun onFailure(call: Call<WatchProvidersResponse>, t: Throwable) = onError()
        })
    }

    // ✅ Fetch trailers
    fun getMovieVideos(movieId: Int, onSuccess: (List<Video>) -> Unit, onError: () -> Unit) {
        api.getMovieVideos(movieId).enqueue(object : Callback<VideosResponse> {
            override fun onResponse(
                call: Call<VideosResponse>,
                response: Response<VideosResponse>
            ) {
                if (response.isSuccessful && response.body() != null) {
                    onSuccess(response.body()!!.results)
                } else onError()
            }

            override fun onFailure(call: Call<VideosResponse>, t: Throwable) = onError()
        })
    }
}
