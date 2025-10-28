package com.example.myapplication.ui.screens.books

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.local.BooksFilters
import com.example.myapplication.di.AppDI
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@Composable
fun BooksFiltersScreen(onDone: () -> Unit) {
    val ds = AppDI.filtersDataStore
    val filters by ds.booksFilters.collectAsState(initial = BooksFilters())
    val searchState = remember(filters.search) { mutableStateOf(filters.search) }
    val minPagesState = remember(filters.minPages) { mutableStateOf(filters.minPages.toFloat()) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Фильтры книг")
        OutlinedTextField(
            value = searchState.value,
            onValueChange = { searchState.value = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Поиск по названию") }
        )
        Text("Минимум страниц: ${minPagesState.value.toInt()}")
        Slider(
            value = minPagesState.value,
            onValueChange = { minPagesState.value = it },
            valueRange = 0f..1200f
        )
        Button(onClick = {
            scope.launch {
                ds.updateBooksFilters(BooksFilters(search = searchState.value, minPages = minPagesState.value.toInt()))
                val isDefault = searchState.value.isEmpty() && minPagesState.value.toInt() == 0
                AppDI.badgeCache.showFiltersBadge = !isDefault
                onDone()
            }
        }) {
            Text("Готово")
        }
    }
}


