package com.pradip.dummyapp.ui.main

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear // For TextField trailing icon
import androidx.compose.material.icons.filled.Close // For closing the search bar itself
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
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
    val currentSearchText by viewModel.internalSearchQuery.collectAsState()

    var showSearchBar by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (showSearchBar) {
                        TextField(
                            value = currentSearchText,
                            onValueChange = { newText ->
                                viewModel.setSearchQuery(newText)
                            },
                            placeholder = { Text("Search movies...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = {
                                keyboardController?.hide()
                                focusManager.clearFocus()
                            }),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            trailingIcon = { // Single "Clear Text" icon within the TextField
                                if (currentSearchText.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.setSearchQuery("") /* Clear query */ }) {
                                        Icon(Icons.Filled.Clear, contentDescription = "Clear text")
                                    }
                                }
                            }
                        )
                        LaunchedEffect(Unit) {
                            focusRequester.requestFocus()
                        }
                    } else {
                        Text("Movies")
                    }
                },
                actions = {
                    // This single action button toggles search bar visibility
                    // and handles clearing the search if the bar is closed while active.
                    IconButton(onClick = {
                        val newShowSearchBarState = !showSearchBar
                        showSearchBar = newShowSearchBarState

                        if (newShowSearchBarState) {
                            // If opening search bar, do nothing extra here, focus is handled by LaunchedEffect
                        } else {
                            // If closing search bar:
                            keyboardController?.hide()
                            focusManager.clearFocus()
                            if (currentSearchText.isNotEmpty()) {
                                // If there was text, clear the search in ViewModel to show all items
                                viewModel.setSearchQuery("")
                            }
                        }
                    }) {
                        Icon(
                            imageVector = if (showSearchBar) Icons.Filled.Close else Icons.Filled.Search,
                            contentDescription = if (showSearchBar) "Close Search Bar" else "Open Search Bar"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            when (val currentState = screenUiState) {
                is ScreenUiState.Loading -> FullScreenLoadingIndicator()
                is ScreenUiState.Success -> MoviesListContent(moviesPagerFlow = currentState.moviesPager)
                is ScreenUiState.Error -> ErrorStateItem(
                    message = "Error: ${currentState.message}",
                    onRetry = { viewModel.retryCurrentOperation() },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

// Ensure MoviesListContent, MovieItemRow, and other helpers are defined as before
// ... (paste the helper Composables here)
@Composable
fun MoviesListContent(moviesPagerFlow: Flow<PagingData<Movie>>) {
    val movies: LazyPagingItems<Movie> = moviesPagerFlow.collectAsLazyPagingItems()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (movies.loadState.refresh is LoadState.NotLoading && movies.itemCount == 0 && movies.loadState.append.endOfPaginationReached) {
            item {
                Box(modifier = Modifier
                    .fillParentMaxSize()
                    .padding(16.dp), contentAlignment = Alignment.Center) {
                    Text("No movies found matching your criteria.")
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
        }

        movies.loadState.apply {
            when {
                append is LoadState.Loading -> {
                    item { LoadingNextPageIndicator(modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)) }
                }
                refresh is LoadState.Error -> {
                    val e = refresh as LoadState.Error
                    item {
                        ErrorStateItem(
                            message = "Error refreshing list: ${e.error.localizedMessage ?: "Unknown error"}",
                            onRetry = { movies.retry() },
                            modifier = Modifier.fillParentMaxSize()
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
                model = item.imageUrl,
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
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Score: ${item.userScorePercentage}%", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                if (item.genres.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Genres: ${item.genres.joinToString(", ")}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun FullScreenLoadingIndicator(modifier: Modifier = Modifier) {
    Box(modifier = modifier.padding(16.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun LoadingNextPageIndicator(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        CircularProgressIndicator(modifier = Modifier.size(32.dp))
    }
}

@Composable
fun ErrorStateItem(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(16.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = message, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(bottom = 8.dp))
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}
