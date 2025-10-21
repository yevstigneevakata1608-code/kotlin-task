package com.example.myapplication.ui.screens.houses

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.vm.HousesViewModel

@Composable
fun HousesListScreen(onOpen: (String) -> Unit, vm: HousesViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    
    Box(modifier = Modifier.fillMaxSize()) {
        if (state.loading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.houses, key = { it.id }) { house ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpen(house.id) },
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        ConstraintLayout(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                            val (titleRef, subtitleRef) = createRefs()
                            Text(
                                text = "${house.emoji} ${house.house}",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.constrainAs(titleRef) {
                                    top.linkTo(parent.top)
                                    start.linkTo(parent.start)
                                }
                            )
                            Text(
                                text = "Founder: ${house.founder} • Colors: ${house.colors.joinToString()} • Animal: ${house.animal}",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.constrainAs(subtitleRef) {
                                    top.linkTo(titleRef.bottom, margin = 4.dp)
                                    start.linkTo(parent.start)
                                }
                            )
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
fun HouseDetailScreen(id: String, onBack: () -> Unit, vm: HousesViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    val house = state.houses.firstOrNull { it.id == id }
    if (house == null) {
        Text("Not found", modifier = Modifier.padding(16.dp))
        return
    }
    ConstraintLayout(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        val (titleRef, metaRef) = createRefs()
        Text(
            text = "${house.emoji} ${house.house}",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.constrainAs(titleRef) {
                top.linkTo(parent.top)
                start.linkTo(parent.start)
            }
        )
        Text(
            text = "Founder: ${house.founder}\nColors: ${house.colors.joinToString()}\nAnimal: ${house.animal}",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.constrainAs(metaRef) {
                top.linkTo(titleRef.bottom, margin = 12.dp)
                start.linkTo(parent.start)
            }
        )
    }
}


