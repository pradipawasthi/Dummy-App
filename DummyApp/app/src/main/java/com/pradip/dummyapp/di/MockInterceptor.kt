package com.pradip.dummyapp.di // Your package

import android.content.Context
import android.util.Log
import androidx.compose.foundation.layout.size
import com.google.gson.Gson
import com.pradip.dummyapp.data.MovieDto
import com.pradip.dummyapp.data.MoviesResponseDto
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.io.IOException
import javax.inject.Inject
import kotlin.collections.filter
import kotlin.jvm.java

class MockInterceptor @Inject constructor(
    private val context: Context,
    private val gson: Gson
) : Interceptor {

    companion object {
        const val DEFAULT_PAGE_SIZE = 5
    }

    private var fullMoviesList: List<MovieDto> = emptyList() // Store the original full list

    init {
        loadAllMockMovies()
    }

    private fun loadAllMockMovies() {
        try {
            val jsonString = context.assets.open("paging_sample.json") // Ensure this is your JSON file name
                .bufferedReader()
                .use { it.readText() }
            val fullResponse: MoviesResponseDto? = gson.fromJson(jsonString, MoviesResponseDto::class.java)
            fullMoviesList = fullResponse?.results ?: emptyList()
            Log.d("MockInterceptor", "Loaded ${fullMoviesList.size} movies from JSON.")
        } catch (e: IOException) {
            Log.e("MockInterceptor", "Error loading JSON: ${e.message}", e)
            fullMoviesList = emptyList()
        } catch (e: Exception) {
            Log.e("MockInterceptor", "Error parsing JSON: ${e.message}", e)
            fullMoviesList = emptyList()
        }
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url

        if (url.encodedPath.endsWith("mock/movies_paging")) {
            val pageQuery = url.queryParameter("page")?.toIntOrNull() ?: 1
            val pageSizeQuery = url.queryParameter("page_size")?.toIntOrNull() ?: DEFAULT_PAGE_SIZE
            val searchQuery = url.queryParameter("search_query") // Get search query

            Log.d("MockInterceptor", "Request Page: $pageQuery, PageSize: $pageSizeQuery, Search: '$searchQuery'")

            // Filter movies if searchQuery is present
            val moviesToPaginate = if (!searchQuery.isNullOrBlank()) {
                fullMoviesList.filter { movieDto ->
                    movieDto.title?.contains(searchQuery, ignoreCase = true) == true ||
                            movieDto.overview?.contains(searchQuery, ignoreCase = true) == true
                    // Add more fields to search if needed (e.g., genres)
                }
            } else {
                fullMoviesList // No search, use all movies
            }
            Log.d("MockInterceptor", "Movies after filtering (search: '$searchQuery'): ${moviesToPaginate.size}")


            val totalFilteredResults = moviesToPaginate.size
            val totalFilteredPages = if (DEFAULT_PAGE_SIZE == 0) 0 else (totalFilteredResults + DEFAULT_PAGE_SIZE - 1) / DEFAULT_PAGE_SIZE

            val startIndex = (pageQuery - 1) * pageSizeQuery
            val endIndex = (startIndex + pageSizeQuery).coerceAtMost(moviesToPaginate.size)

            val pagedMovies = if (startIndex < moviesToPaginate.size && startIndex <= endIndex) {
                moviesToPaginate.subList(startIndex, endIndex)
            } else {
                emptyList()
            }

            Log.d("MockInterceptor", "StartIndex: $startIndex, EndIndex: $endIndex, PagedMovies count: ${pagedMovies.size}")

            val responseDto = MoviesResponseDto(
                page = pageQuery,
                results = pagedMovies,
                totalPages = totalFilteredPages,
                totalResults = totalFilteredResults
            )

            val jsonResponseString = gson.toJson(responseDto)
            // Log.d("MockInterceptor", "Response JSON: $jsonResponseString") // Can be verbose

            return Response.Builder()
                .code(200)
                .message("OK")
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .body(jsonResponseString.toResponseBody("application/json".toMediaTypeOrNull()))
                .addHeader("content-type", "application/json")
                .build()
        }
        return chain.proceed(request)
    }
}
