package com.example.myapplication.data.local

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class BooksFilters(
    val search: String = "",
    val minPages: Int = 0
)

class FiltersDataStore(private val context: Context) {
    private val Context.dataStore by preferencesDataStore(name = "filters")

    private object Keys {
        val SEARCH: Preferences.Key<String> = stringPreferencesKey("books_search")
        val MIN_PAGES: Preferences.Key<Int> = intPreferencesKey("books_min_pages")
    }

    val booksFilters: Flow<BooksFilters> = context.dataStore.data.map { prefs ->
        BooksFilters(
            search = prefs[Keys.SEARCH] ?: "",
            minPages = prefs[Keys.MIN_PAGES] ?: 0
        )
    }

    suspend fun updateBooksFilters(update: BooksFilters) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SEARCH] = update.search
            prefs[Keys.MIN_PAGES] = update.minPages
        }
    }
}


