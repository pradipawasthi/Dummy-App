package com.pradip.dummyapp.ui.main

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import coil.compose.AsyncImage
import com.pradip.dummyapp.domain.Movie
import kotlinx.coroutines.flow.Flow


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SampleScreen(viewModel: SampleViewModel = hiltViewModel()) {
    val screenUiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Movies (UiState)") })
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            when (val currentState = screenUiState) {
                is ScreenUiState.Loading -> {
                    FullScreenLoadingIndicator() // Use your existing or the one below
                }
                is ScreenUiState.Success -> {
                    // Now, collect the PagingData flow from the Success state
                    MoviesListContent(moviesPagerFlow = currentState.moviesPager)
                }
                is ScreenUiState.Error -> {
                    // This error is for the overall screen setup, e.g., if the Pager couldn't be initialized.
                    // Individual page load errors are handled within MoviesListContent.
                    ErrorStateItem( // Use your existing or the one below
                        message = "Screen Error: ${currentState.message}",
                        onRetry = { viewModel.retryLoadMovies() }, // Retry mechanism in ViewModel
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
fun MoviesListContent(moviesPagerFlow: Flow<PagingData<Movie>>) {
    val movies: LazyPagingItems<Movie> = moviesPagerFlow.collectAsLazyPagingItems()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Handle case where the list is empty after initial load (and not due to an error shown by loadState)
        if (movies.loadState.refresh is LoadState.NotLoading && movies.itemCount == 0 && movies.loadState.append.endOfPaginationReached) {
            item {
                Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No movies found.")
                }
            }
        }

        items(
            count = movies.itemCount,
            key = movies.itemKey { movie -> movie.id },
            contentType = movies.itemContentType { "movieItemType" }
        ) { index ->
            val movie = movies[index]
            if (movie != null) {
                MovieItemRow(item = movie)
            }
            // else: Optional placeholder for Paging 3 if enabled (usually not needed with enablePlaceholders=false)
        }

        // Handle Paging LoadStates for append and refresh (within the list itself)
        movies.loadState.apply {
            when {
                refresh is LoadState.Loading -> {
                    // This state is usually covered by ScreenUiState.Loading for initial full screen
                    // But if you trigger a manual refresh (movies.refresh()), it might show here.
                    // For simplicity with the ScreenUiState.Loading, we might not need a duplicate here.
                    // item { FullScreenLoadingIndicator(modifier = Modifier.fillParentMaxSize()) }
                }
                append is LoadState.Loading -> {
                    item { LoadingNextPageIndicator(modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)) }
                }
                refresh is LoadState.Error -> {
                    // This is an error during a refresh operation of the PagingData itself.
                    // The overall ScreenUiState might still be Success if the Pager was initialized.
                    val e = refresh as LoadState.Error
                    item {
                        ErrorStateItem(
                            message = "Error refreshing list: ${e.error.localizedMessage ?: "Unknown error"}",
                            onRetry = { movies.retry() },
                            modifier = Modifier.fillParentMaxSize() // Or smaller, inline error
                        )
                    }
                }
                append is LoadState.Error -> {
                    val e = append as LoadState.Error
                    item {
                        ErrorStateItem(
                            message = "Error loading more: ${e.error.localizedMessage ?: "Unknown error"}",
                            onRetry = { movies.retry() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        )
                    }
                }
            }
        }
    }
}


// MovieItemRow, FullScreenLoadingIndicator, LoadingNextPageIndicator, ErrorStateItem
// remain the same as in the previous example. Make sure they are defined.
// (You provided MovieItemRow in your previous code snippet, ensure it's compatible with the Movie model)

// Example MovieItemRow (ensure it matches your Movie model)
@Composable
fun MovieItemRow(item: Movie) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = item.imageUrl, // From Movie domain model
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(100.dp, 150.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Year: ${item.releaseYear}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = item.overview, style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
                // ... other fields like score, genres
            }
        }
    }
}

// Ensure these helpers are also available (from previous response or your code)
@Composable
fun FullScreenLoadingIndicator(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
fun LoadingNextPageIndicator(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(modifier = Modifier.size(32.dp))
    }
}

@Composable
fun ErrorStateItem(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = message, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(bottom = 8.dp))
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}
