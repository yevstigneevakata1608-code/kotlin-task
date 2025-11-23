package com.example.myapplication.ui.screens.books

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.myapplication.ui.vm.FavoritesViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete

@Composable
fun FavoritesScreen(vm: FavoritesViewModel = viewModel()) {
    val items by vm.favorites.collectAsState()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items, key = { it.id }) { fav ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                ConstraintLayout(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                    val (coverRef, titleRef, deleteRef) = createRefs()
                    Image(
                        painter = rememberAsyncImagePainter(model = fav.cover),
                        contentDescription = null,
                        modifier = Modifier.constrainAs(coverRef) {
                            top.linkTo(parent.top)
                            start.linkTo(parent.start)
                        }.fillMaxWidth(),
                        contentScale = ContentScale.Crop
                    )
                    Text(
                        text = fav.title,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.constrainAs(titleRef) {
                            top.linkTo(coverRef.bottom, margin = 8.dp)
                            start.linkTo(parent.start)
                        }
                    )
                    IconButton(onClick = { vm.remove(fav.id) }, modifier = Modifier.constrainAs(deleteRef) {
                        top.linkTo(parent.top)
                        end.linkTo(parent.end)
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                    }
                }
            }
        }
    }
}


