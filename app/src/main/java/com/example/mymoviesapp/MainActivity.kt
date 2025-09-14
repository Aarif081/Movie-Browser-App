package com.example.mymoviesapp

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var popularAdapter: MoviesAdapter
    private lateinit var topRatedAdapter: MoviesAdapter
    private lateinit var upcomingAdapter: MoviesAdapter
    private lateinit var searchAdapter: MoviesAdapter

    private var popularPage = 1
    private var topRatedPage = 1
    private var upcomingPage = 1
    private var searchPage = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // ✅ Setup Toolbar as ActionBar
        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        // Optional: enable back button (only if needed on this screen)
        // supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // ✅ Setup Recyclers
        setupRecycler(R.id.popular_movies) { popularAdapter = it; getPopularMovies() }
        setupRecycler(R.id.top_rated_movies) { topRatedAdapter = it; getTopRatedMovies() }
        setupRecycler(R.id.upcoming_movies) { upcomingAdapter = it; getUpcomingMovies() }

        // 🔍 Search results recycler
        setupRecycler(R.id.search_results) { searchAdapter = it }
    }

    private fun setupRecycler(id: Int, assign: (MoviesAdapter) -> Unit) {
        val recycler = findViewById<RecyclerView>(id)
        recycler.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        val adapter = MoviesAdapter(mutableListOf()) { showMovieDetails(it) }
        recycler.adapter = adapter
        assign(adapter)
    }

    private fun searchMovies(query: String) =
        MoviesRepository.searchMovies(query, searchPage, { movies ->
            searchAdapter.setMovies(movies)
            searchPage++
        }, ::onError)

    private fun getPopularMovies() =
        MoviesRepository.getPopularMovies(popularPage, { movies ->
            popularAdapter.appendMovies(movies)
            popularPage++
        }, ::onError)

    private fun getTopRatedMovies() =
        MoviesRepository.getTopRatedMovies(topRatedPage, { movies ->
            topRatedAdapter.appendMovies(movies)
            topRatedPage++
        }, ::onError)

    private fun getUpcomingMovies() =
        MoviesRepository.getUpcomingMovies(upcomingPage, { movies ->
            upcomingAdapter.appendMovies(movies)
            upcomingPage++
        }, ::onError)

    private fun onError() =
        Toast.makeText(this, getString(R.string.error_fetch_movies), Toast.LENGTH_SHORT).show()

    // ✅ Navigate to MovieDetailsActivity
    private fun showMovieDetails(movie: Movie) {
        val intent = Intent(this, MovieDetailsActivity::class.java)
        intent.putExtra(MOVIE_BACKDROP, movie.backdropPath)
        intent.putExtra(MOVIE_POSTER, movie.posterPath)
        intent.putExtra(MOVIE_TITLE, movie.title)
        intent.putExtra(MOVIE_RATING, movie.rating)
        intent.putExtra(MOVIE_RELEASE_DATE, movie.releaseDate)
        intent.putExtra(MOVIE_OVERVIEW, movie.overview)
        intent.putExtra("movie_id", movie.id)
        startActivity(intent)
    }

    // ✅ Toolbar search menu
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)

        val searchItem = menu?.findItem(R.id.action_search)
        val searchView = searchItem?.actionView as? SearchView
        searchView?.queryHint = "Search movies..."

        // Make icons white
        val searchIcon = searchView?.findViewById<ImageView>(androidx.appcompat.R.id.search_mag_icon)
        searchIcon?.setColorFilter(Color.WHITE)

        val closeIcon = searchView?.findViewById<ImageView>(androidx.appcompat.R.id.search_close_btn)
        closeIcon?.setColorFilter(Color.WHITE)

        searchView?.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let {
                    val intent = Intent(this@MainActivity, SearchResultsActivity::class.java)
                    intent.putExtra("query", it)
                    startActivity(intent)
                }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean = false
        })
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> { // ✅ Handles back button
                onBackPressedDispatcher.onBackPressed()
                true
            }
            R.id.action_search -> true
            else -> super.onOptionsItemSelected(item)
        }
    }
}
