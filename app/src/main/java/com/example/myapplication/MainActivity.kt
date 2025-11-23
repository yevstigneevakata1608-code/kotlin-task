package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.navigation.BottomDest
import com.example.myapplication.navigation.RootNav
import com.example.myapplication.ui.screens.books.BooksListScreen
import com.example.myapplication.ui.screens.characters.CharactersListScreen
import com.example.myapplication.ui.screens.houses.HousesListScreen
import com.example.myapplication.ui.screens.spells.SpellsListScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val items = listOf(BottomDest.Books, BottomDest.Characters, BottomDest.Houses, BottomDest.Spells, BottomDest.Profile)
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar {
                            val navBackStackEntry by navController.currentBackStackEntryAsState()
                            val currentDestination = navBackStackEntry?.destination?.route
                            items.forEach { dest ->
                                NavigationBarItem(
                                    selected = currentDestination == dest.route,
                                    onClick = {
                                        navController.navigate(dest.route) {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = when (dest) {
                                                BottomDest.Books -> Icons.Default.AutoStories
                                                BottomDest.Characters -> Icons.Default.Groups
                                                BottomDest.Houses -> Icons.Default.Shield
                                                BottomDest.Spells -> Icons.Default.Bolt
                                                BottomDest.Profile -> Icons.Default.Person
                                            },
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label) }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = BottomDest.Books.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(BottomDest.Books.route) { RootNav.BooksNav() }
                        composable(BottomDest.Characters.route) { RootNav.CharactersNav() }
                        composable(BottomDest.Houses.route) { RootNav.HousesNav() }
                        composable(BottomDest.Spells.route) { RootNav.SpellsNav() }
                        composable(BottomDest.Profile.route) { RootNav.ProfileNav() }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MyApplicationTheme {
        Text("Preview")
    }
}