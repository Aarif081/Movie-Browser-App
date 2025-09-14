package com.example.mymoviesapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.LocalDate
import java.time.format.DateTimeParseException

class MovieDetailsActivity : AppCompatActivity() {

    private lateinit var backdrop: ImageView
    private lateinit var poster: ImageView
    private lateinit var title: TextView
    private lateinit var rating: RatingBar
    private lateinit var releaseDate: TextView
    private lateinit var overview: TextView
    private lateinit var whereToWatchLabel: TextView
    private lateinit var whereToWatchValue: TextView
    private lateinit var watchTrailerButton: Button

    private var movieId: Int = -1

    // ✅ API instance
    private val api: Api by lazy { RetrofitInstance.api }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_movie_details)

        // ✅ Setup Toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Movie Details"

        // ✅ Views
        backdrop = findViewById(R.id.movie_backdrop)
        poster = findViewById(R.id.movie_poster)
        title = findViewById(R.id.movie_title)
        rating = findViewById(R.id.movie_rating)
        releaseDate = findViewById(R.id.movie_release_date)
        overview = findViewById(R.id.movie_overview)
        whereToWatchLabel = findViewById(R.id.where_to_watch_label)
        whereToWatchValue = findViewById(R.id.where_to_watch_value)
        watchTrailerButton = findViewById(R.id.watch_trailer_button)

        val extras = intent.extras
        if (extras != null) {
            movieId = extras.getInt("movie_id", -1)
            populateDetails(extras)

            if (movieId != -1) {
                loadWatchProviders(movieId)
                loadMovieTrailer(movieId)
            }
        } else {
            finish()
        }
    }

    // ✅ Handle back button
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun populateDetails(extras: Bundle) {
        extras.getString(MOVIE_BACKDROP)?.let { backdropPath ->
            Glide.with(this)
                .load("https://image.tmdb.org/t/p/w1280$backdropPath")
                .transform(CenterCrop())
                .into(backdrop)
        }

        extras.getString(MOVIE_POSTER)?.let { posterPath ->
            Glide.with(this)
                .load("https://image.tmdb.org/t/p/w342$posterPath")
                .transform(CenterCrop())
                .into(poster)
        }

        title.text = extras.getString(MOVIE_TITLE, "Untitled")
        rating.rating = extras.getFloat(MOVIE_RATING, 0f) / 2
        val releaseDateStr = extras.getString(MOVIE_RELEASE_DATE, "Unknown")
        releaseDate.text = releaseDateStr
        overview.text = extras.getString(MOVIE_OVERVIEW, "No overview available")

        // Show Coming Soon if not released yet
        try {
            val today = LocalDate.now()
            val parsedDate = LocalDate.parse(releaseDateStr)
            if (parsedDate.isAfter(today)) {
                whereToWatchLabel.visibility = View.VISIBLE
                whereToWatchValue.visibility = View.VISIBLE
                whereToWatchValue.text = "Coming Soon"
            }
        } catch (_: DateTimeParseException) {}
    }

    // ✅ Providers
    private fun loadWatchProviders(movieId: Int) {
        api.getWatchProviders(movieId).enqueue(object : Callback<WatchProvidersResponse> {
            override fun onResponse(
                call: Call<WatchProvidersResponse>,
                response: Response<WatchProvidersResponse>
            ) {
                if (response.isSuccessful && response.body() != null) {
                    val results = response.body()!!.results
                    val providers: List<String> =
                        results["IN"]?.flatrate?.map { it.providerName } ?: emptyList()

                    if (whereToWatchValue.text != "Coming Soon") {
                        whereToWatchLabel.visibility = View.VISIBLE
                        whereToWatchValue.visibility = View.VISIBLE
                        whereToWatchValue.text = if (providers.isNotEmpty()) {
                            "Watch on: ${providers.joinToString(", ")}"
                        } else {
                            "Not available for streaming"
                        }
                    }
                }
            }

            override fun onFailure(call: Call<WatchProvidersResponse>, t: Throwable) {
                whereToWatchLabel.visibility = View.GONE
                whereToWatchValue.visibility = View.GONE
            }
        })
    }

    // ✅ Trailer
    private fun loadMovieTrailer(movieId: Int) {
        api.getMovieVideos(movieId).enqueue(object : Callback<VideosResponse> {
            override fun onResponse(call: Call<VideosResponse>, response: Response<VideosResponse>) {
                if (response.isSuccessful) {
                    val videos = response.body()?.results ?: emptyList()
                    val trailer = videos.firstOrNull { it.site == "YouTube" && it.type == "Trailer" }

                    trailer?.let { video ->
                        watchTrailerButton.visibility = View.VISIBLE
                        watchTrailerButton.setOnClickListener {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://www.youtube.com/watch?v=${video.videoKey}")
                            )
                            startActivity(intent)
                        }
                    }
                }
            }

            override fun onFailure(call: Call<VideosResponse>, t: Throwable) {
                watchTrailerButton.visibility = View.GONE
            }
        })
    }
}
