package com.pradip.dummyapp.data // Or your data.paging package

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.pradip.dummyapp.data.ApiService // Your ApiService interface
import com.pradip.dummyapp.data.mapper.toDomain // Your DTO to Domain mapper
import com.pradip.dummyapp.domain.Movie
import retrofit2.HttpException
import java.io.IOException

// Note: @Inject is removed from the constructor because this PagingSource
// is now created by a factory lambda in the Repository, which passes the dynamic 'query'.
class MoviePagingSource(
    private val apiService: ApiService,
    private val query: String? // The search query, can be null for no search
) : PagingSource<Int, Movie>() {

    companion object {
        const val STARTING_PAGE_INDEX = 1
        const val NETWORK_PAGE_SIZE = 5 // Ensure this matches your MockInterceptor's DEFAULT_PAGE_SIZE
        // and the page size you intend for your sample.json
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Movie> {
        val page = params.key ?: STARTING_PAGE_INDEX
        return try {
            // Pass the current 'query' (which can be null) to the ApiService method
            val response = apiService.getMovies(
                page = page,
                pageSize = NETWORK_PAGE_SIZE,
                searchQuery = query // Using the query passed to this PagingSource instance
            )
            val movies = response.results.map { it.toDomain() }

            val nextKey = if (movies.isEmpty()) {
                // No more movies for the current query/page, or no movies at all if initial load.
                null
            } else if (response.totalPages != null && page >= response.totalPages) {
                // We've reached or exceeded the total pages reported by the API (or mock) for this query.
                null
            } else {
                // More pages might be available.
                page + 1
            }

            LoadResult.Page(
                data = movies,
                prevKey = if (page == STARTING_PAGE_INDEX) null else page - 1,
                nextKey = nextKey
            )
        } catch (exception: IOException) {
            // Network error
            LoadResult.Error(exception)
        } catch (exception: HttpException) {
            // HTTP error (non-2xx)
            LoadResult.Error(exception)
        }  catch (exception: Exception) {
            // Other errors (e.g., from mapping, unexpected issues)
            LoadResult.Error(exception)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Movie>): Int? {
        // This implementation attempts to reload around the last accessed item's page.
        // It's a common strategy for refresh.
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }
}
