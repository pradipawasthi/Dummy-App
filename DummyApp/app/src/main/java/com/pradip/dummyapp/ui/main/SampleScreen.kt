        package com.pradip.dummyapp.ui.main

        import androidx.compose.foundation.layout.*
        import androidx.compose.foundation.lazy.LazyColumn
        import androidx.compose.foundation.lazy.items
        import androidx.compose.material3.*
        import androidx.compose.runtime.Composable
        import androidx.compose.runtime.collectAsState
        import androidx.compose.runtime.getValue
        import androidx.compose.ui.Alignment
        import androidx.compose.ui.Modifier
        import androidx.compose.ui.layout.ContentScale
        import androidx.compose.ui.platform.LocalContext
        import androidx.compose.ui.text.font.FontWeight
        import androidx.compose.ui.unit.dp
        import androidx.compose.ui.unit.sp
        import androidx.hilt.navigation.compose.hiltViewModel
        import coil.compose.AsyncImage
        import coil.request.ImageRequest
        import com.pradip.dummyapp.domain.SampleItem

        @OptIn(ExperimentalMaterial3Api::class)
        @Composable
        fun SampleScreen(viewModel: SampleViewModel = hiltViewModel()) {
            val uiState by viewModel.uiState.collectAsState()

            Scaffold(
                topBar = {
                    TopAppBar(title = { Text("Sample App") })
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    when (val state = uiState) {
                        is UiState.Loading -> CircularProgressIndicator()
                        is UiState.Success -> SampleItemList(items = state.data)
                        is UiState.Error -> Text("Error: ${state.message}", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        @Composable
        fun SampleItemList(items: List<SampleItem>) {
            if (items.isEmpty()) {
                Text("No items to display.")
                return
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(items) { item ->
                    SampleItemRow(item = item)
                }
            }
        }

        @Composable
        fun SampleItemRow(item: SampleItem) {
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
                        contentDescription = item.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(80.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = item.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = item.description, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        