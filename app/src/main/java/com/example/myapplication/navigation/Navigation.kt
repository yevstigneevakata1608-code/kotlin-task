package com.example.myapplication.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

sealed class BottomDest(val route: String, val label: String) {
    data object Books : BottomDest("books_root", "Books")
    data object Characters : BottomDest("characters_root", "Characters")
    data object Houses : BottomDest("houses_root", "Houses")
    data object Spells : BottomDest("spells_root", "Spells")
}

object Routes {
    const val BOOKS_LIST = "books/list"
    const val BOOKS_DETAIL = "books/detail/{id}"
    const val CHAR_LIST = "characters/list"
    const val CHAR_DETAIL = "characters/detail/{id}"
    const val HOUSES_LIST = "houses/list"
    const val HOUSES_DETAIL = "houses/detail/{id}"
    const val SPELLS_LIST = "spells/list"
    const val SPELLS_DETAIL = "spells/detail/{id}"
}

object RootNav {
    @Composable
    fun BooksNav() {
        val navController = rememberNavController()
        NavHost(
            navController = navController,
            startDestination = Routes.BOOKS_LIST
        ) {
            composable(Routes.BOOKS_LIST) {
                com.example.myapplication.ui.screens.books.BooksListScreen(
                    onOpen = { id -> navController.navigate("books/detail/$id") }
                )
            }
            composable(Routes.BOOKS_DETAIL) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id") ?: ""
                com.example.myapplication.ui.screens.books.BookDetailScreen(id, onBack = { navController.popBackStack() })
            }
        }
    }

    @Composable
    fun CharactersNav() {
        val navController = rememberNavController()
        NavHost(
            navController = navController,
            startDestination = Routes.CHAR_LIST
        ) {
            composable(Routes.CHAR_LIST) {
                com.example.myapplication.ui.screens.characters.CharactersListScreen(
                    onOpen = { id -> navController.navigate("characters/detail/$id") }
                )
            }
            composable(Routes.CHAR_DETAIL) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id") ?: ""
                com.example.myapplication.ui.screens.characters.CharacterDetailScreen(id, onBack = { navController.popBackStack() })
            }
        }
    }

    @Composable
    fun HousesNav() {
        val navController = rememberNavController()
        NavHost(
            navController = navController,
            startDestination = Routes.HOUSES_LIST
        ) {
            composable(Routes.HOUSES_LIST) {
                com.example.myapplication.ui.screens.houses.HousesListScreen(
                    onOpen = { id -> navController.navigate("houses/detail/$id") }
                )
            }
            composable(Routes.HOUSES_DETAIL) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id") ?: ""
                com.example.myapplication.ui.screens.houses.HouseDetailScreen(id, onBack = { navController.popBackStack() })
            }
        }
    }

    @Composable
    fun SpellsNav() {
        val navController = rememberNavController()
        NavHost(
            navController = navController,
            startDestination = Routes.SPELLS_LIST
        ) {
            composable(Routes.SPELLS_LIST) {
                com.example.myapplication.ui.screens.spells.SpellsListScreen(
                    onOpen = { id -> navController.navigate("spells/detail/$id") }
                )
            }
            composable(Routes.SPELLS_DETAIL) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id") ?: ""
                com.example.myapplication.ui.screens.spells.SpellDetailScreen(id, onBack = { navController.popBackStack() })
            }
        }
    }
}


