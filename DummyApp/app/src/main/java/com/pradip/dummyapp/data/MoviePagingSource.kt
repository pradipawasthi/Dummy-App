package com.pradip.dummyapp.data

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.pradip.dummyapp.data.mapper.toDomain
import com.pradip.dummyapp.domain.Movie
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject


class MoviePagingSource @Inject constructor(
    private val apiService: ApiService
    // You can pass query parameters here if your API needs them for the initial search/filter
) : PagingSource<Int, Movie>() { // Key type is Int (page number), Value type is Movie

    companion object {
        const val STARTING_PAGE_INDEX = 1
        const val NETWORK_PAGE_SIZE = 5 // Should match what ApiService expects or defines
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Movie> {
        val page = params.key ?: STARTING_PAGE_INDEX
        return try {
            // val query = "some search query if needed" // Pass query if you have one
            val response = apiService.getMovies(page = page, pageSize = NETWORK_PAGE_SIZE)
            val movies = response.results.map { it.toDomain() } // Use your complex mapper

            // Use totalPages from the response if available
            val nextKey = if (movies.isEmpty()) {
                null
            } else if (response.totalPages != null && page >= response.totalPages) {
                null // Reached the last page according to the API/mock
            } else {
                page + 1 // Simply increment the page number
            }
            // The (params.loadSize / NETWORK_PAGE_SIZE) part can be tricky if loadSize varies unexpectedly.
            // For most standard append operations, loadSize will be NETWORK_PAGE_SIZE, so page + 1 works well.

            LoadResult.Page(
                data = movies,
                prevKey = if (page == STARTING_PAGE_INDEX) null else page - 1,
                nextKey = nextKey
            )
        } catch (exception: IOException) {
            // IOException for network failures.
            LoadResult.Error(exception)
        } catch (exception: HttpException) {
            // HttpException for any non-2xx HTTP status codes.
            LoadResult.Error(exception)
        }  catch (exception: Exception) {
            // Catch any other exceptions, including from mapping
            LoadResult.Error(exception)
        }
    }

    // getRefreshKey() is used when Paging 3 needs to refresh the data.
    // It provides the key (e.g., page number) that should be passed to the load() method
    // to refresh the data around the PagingState.anchorPosition.
    override fun getRefreshKey(state: PagingState<Int, Movie>): Int? {
        // Try to find the page key of the closest page to anchorPosition, from
        // either the prevKey or the nextKey, but you need to handle nullability
        // here: prevKey == null means we're at the start, nextKey == null means we're at the end.
        //
        // This simple implementation attempts to reload around the last accessed item.
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }
}
