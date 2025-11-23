package com.example.myapplication.ui.screens.books

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.myapplication.di.AppDI
import com.example.myapplication.ui.vm.BooksViewModel
import com.example.myapplication.data.repository.FavoritesRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BooksListScreen(
    onOpen: (String) -> Unit,
    onOpenFilters: () -> Unit,
    onOpenFavorites: () -> Unit,
    vm: BooksViewModel = viewModel()
) {
    val state by vm.uiState.collectAsState()
    val scope = rememberCoroutineScope()
    Scaffold(
        topBar = {
            val showBadge = AppDI.badgeCache.showFiltersBadge
            TopAppBar(
                title = { Text("Книги") },
                actions = {
                    IconButton(onClick = onOpenFilters, modifier = if (showBadge) Modifier.drawBehind {
                        drawCircle(Color.Red, radius = 8f, center = Offset(size.width - 6f, 6f))
                    } else Modifier) {
                        Icon(Icons.Default.FilterList, contentDescription = null)
                    }
                    IconButton(onClick = onOpenFavorites) {
                        Icon(Icons.Default.Favorite, contentDescription = null)
                    }
                }
            )
        }
    ) { innerPadding ->
        if (state.loading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.books, key = { it.id }) { book ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpen(book.id) },
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        ConstraintLayout(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                            val (coverRef, titleRef, subtitleRef, favRef) = createRefs()
                            Image(
                                painter = rememberAsyncImagePainter(model = book.cover),
                                contentDescription = null,
                                modifier = Modifier.constrainAs(coverRef) {
                                    top.linkTo(parent.top)
                                    start.linkTo(parent.start)
                                }.fillMaxWidth(),
                                contentScale = ContentScale.Crop
                            )
                            Text(
                                text = "${book.number}. ${book.title}",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.constrainAs(titleRef) {
                                    top.linkTo(coverRef.bottom, margin = 8.dp)
                                    start.linkTo(parent.start)
                                }
                            )
                            Text(
                                text = book.originalTitle,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.constrainAs(subtitleRef) {
                                    top.linkTo(titleRef.bottom, margin = 4.dp)
                                    start.linkTo(parent.start)
                                }
                            )
                            IconButton(onClick = {
                                scope.launch {
                                    FavoritesRepository().addFavorite(book.id, book.title, book.cover)
                                }
                            }, modifier = Modifier.constrainAs(favRef) {
                                top.linkTo(parent.top)
                                end.linkTo(parent.end)
                            }) {
                                Icon(Icons.Default.Favorite, contentDescription = null)
                            }
                        }
                    }
                }
            }
        }
        if (state.showErrorDialog) {
            AlertDialog(
                onDismissRequest = { vm.dismissErrorDialog() },
                title = { Text("Ошибка") },
                text = { Text(state.error ?: "Возникла ошибка") },
                confirmButton = {
                    Button(onClick = { vm.dismissErrorDialog() }) {
                        Text("OK")
                    }
                }
            )
        }
    }
}

@Composable
fun BookDetailScreen(id: String, onBack: () -> Unit, vm: BooksViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    val book = state.books.firstOrNull { it.id == id }
    if (book == null) {
        Text("Not found", modifier = Modifier.padding(16.dp))
        return
    }
    ConstraintLayout(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        val (coverRef, titleRef, metaRef, descRef) = createRefs()
        Image(
            painter = rememberAsyncImagePainter(model = book.cover),
            contentDescription = null,
            modifier = Modifier.constrainAs(coverRef) {
                top.linkTo(parent.top)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
            },
            contentScale = ContentScale.FillWidth
        )
        Text(
            text = book.title,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.constrainAs(titleRef) {
                top.linkTo(coverRef.bottom, margin = 16.dp)
                start.linkTo(parent.start)
            }
        )
        Text(
            text = "${book.originalTitle} • ${book.releaseDate} • ${book.pages} pp",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.constrainAs(metaRef) {
                top.linkTo(titleRef.bottom, margin = 8.dp)
                start.linkTo(parent.start)
            }
        )
        Text(
            text = book.description,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.constrainAs(descRef) {
                top.linkTo(metaRef.bottom, margin = 12.dp)
                start.linkTo(parent.start)
            }
        )
    }
}


