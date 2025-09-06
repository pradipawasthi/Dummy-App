package com.pradip.dummyapp.di

import android.content.Context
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
import kotlin.jvm.java

class MockInterceptor @Inject constructor(
    private val context: Context,
    private val gson: Gson
) : Interceptor {

    companion object {
        const val DEFAULT_PAGE_SIZE = 5 // Ensure this matches MoviePagingSource.NETWORK_PAGE_SIZE
    }

    private var allMockMovies: List<MovieDto> = emptyList()
    private var totalMockResults: Int = 0
    private var totalMockPages: Int = 0

    init {
        loadAllMockMovies()
    }

    private fun loadAllMockMovies() {
        try {
            val jsonString = context.assets.open("paging_sample.json")
                .bufferedReader()
                .use { it.readText() }
            // Use MoviesResponseDto to parse the entire structure
            val fullResponse: MoviesResponseDto? = gson.fromJson(jsonString, MoviesResponseDto::class.java)

            allMockMovies = fullResponse?.results ?: emptyList()
            // Prefer values from JSON if available, otherwise calculate
            totalMockResults = fullResponse?.totalResults ?: allMockMovies.size
            totalMockPages = fullResponse?.totalPages ?: run {
                if (DEFAULT_PAGE_SIZE == 0) 0 else (allMockMovies.size + DEFAULT_PAGE_SIZE - 1) / DEFAULT_PAGE_SIZE // Handles empty list and ensures rounding up
            }

        } catch (e: IOException) {
            e.printStackTrace()
            allMockMovies = emptyList()
            totalMockResults = 0
            totalMockPages = 0
        } catch (e: Exception) { // Catching broader exceptions from Gson parsing
            e.printStackTrace()
            allMockMovies = emptyList()
            totalMockResults = 0
            totalMockPages = 0
        }
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url

        if (url.encodedPath.endsWith("mock/movies_paging")) {
            val pageQuery = url.queryParameter("page")?.toIntOrNull() ?: 1
            val pageSizeQuery = url.queryParameter("page_size")?.toIntOrNull() ?: DEFAULT_PAGE_SIZE

            val startIndex = (pageQuery - 1) * pageSizeQuery
            val endIndex = (startIndex + pageSizeQuery).coerceAtMost(allMockMovies.size)

            val pagedMovies = if (startIndex < allMockMovies.size && startIndex <= endIndex) {
                allMockMovies.subList(startIndex, endIndex)
            } else {
                emptyList()
            }

            // Create the response DTO with the sliced list and pagination info
            val responseDto = MoviesResponseDto(
                page = pageQuery,
                results = pagedMovies,
                totalPages = totalMockPages,
                totalResults = totalMockResults
            )

            val jsonResponseString = gson.toJson(responseDto)

            return Response.Builder()
                .code(200)
                .message("OK") // Standard HTTP message for 200
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .body(jsonResponseString.toResponseBody("application/json".toMediaTypeOrNull()))
                .addHeader("content-type", "application/json")
                .build()
        }
        // For other requests, proceed as normal
        return chain.proceed(request)
    }
}
