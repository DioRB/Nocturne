
package com.diorb.nocturne.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private enum class MainDestination {
    HOME,
    SEARCH,
    SETTINGS
}

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier
) {
    var selectedDestination by remember {
        mutableStateOf(MainDestination.HOME)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            BottomNavigation(
                selectedDestination = selectedDestination,
                onDestinationSelected = {
                    selectedDestination = it
                }
            )
        }
    ) { innerPadding ->

        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            when (selectedDestination) {
                MainDestination.HOME -> LibraryScreen()
                MainDestination.SEARCH -> SearchScreen()
                MainDestination.SETTINGS -> SettingsScreen()
            }
        }
    }
}

@Composable
private fun BottomNavigation(
    selectedDestination: MainDestination,
    onDestinationSelected: (MainDestination) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(76.dp)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavigationItem(
                symbol = "♫",
                label = "Biblioteca",
                selected = selectedDestination == MainDestination.HOME,
                onClick = {
                    onDestinationSelected(MainDestination.HOME)
                }
            )

            NavigationItem(
                symbol = "⌕",
                label = "Buscar",
                selected = selectedDestination == MainDestination.SEARCH,
                onClick = {
                    onDestinationSelected(MainDestination.SEARCH)
                }
            )

            NavigationItem(
                symbol = "⚙",
                label = "Ajustes",
                selected = selectedDestination == MainDestination.SETTINGS,
                onClick = {
                    onDestinationSelected(MainDestination.SETTINGS)
                }
            )
        }
    }
}

@Composable
private fun NavigationItem(
    symbol: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val color = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = symbol,
            color = color,
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = label,
            color = color,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
private fun SearchScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = "BUSCAR",
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Encuentra tu música",
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Próximamente podrás buscar canciones, álbumes y artistas.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun SettingsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = "AJUSTES",
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Personaliza Nocturne",
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Aquí configuraremos el aspecto, la reproducción y la biblioteca.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
