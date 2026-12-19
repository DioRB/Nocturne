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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private enum class LibraryCategory {
    SONGS,
    ALBUMS,
    ARTISTS
}

@Composable
fun LibraryScreen() {

    var selectedCategory by remember {
        mutableStateOf(LibraryCategory.SONGS)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {

        Text(
            text = "BIBLIOTECA",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Tu colección",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Categorías
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CategoryTab(
                label = "Canciones",
                selected = selectedCategory == LibraryCategory.SONGS,
                modifier = Modifier.weight(1f)
            ) {
                selectedCategory = LibraryCategory.SONGS
            }

            CategoryTab(
                label = "Álbumes",
                selected = selectedCategory == LibraryCategory.ALBUMS,
                modifier = Modifier.weight(1f)
            ) {
                selectedCategory = LibraryCategory.ALBUMS
            }

            CategoryTab(
                label = "Artistas",
                selected = selectedCategory == LibraryCategory.ARTISTS,
                modifier = Modifier.weight(1f)
            ) {
                selectedCategory = LibraryCategory.ARTISTS
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Contenido según la categoría
        when (selectedCategory) {
            LibraryCategory.SONGS -> EmptyLibraryCategory(
                title = "No hay canciones",
                description = "Aquí aparecerán las canciones de tu dispositivo."
            )

            LibraryCategory.ALBUMS -> EmptyLibraryCategory(
                title = "No hay álbumes",
                description = "Tus álbumes aparecerán aquí cuando encontremos música."
            )

            LibraryCategory.ARTISTS -> EmptyLibraryCategory(
                title = "No hay artistas",
                description = "Aquí podrás explorar tu colección por artista."
            )
        }
    }
}

@Composable
private fun CategoryTab(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val background = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surface
    }

    val foreground = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = modifier.clickable(onClick = onClick),
        color = background,
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(
                horizontal = 8.dp,
                vertical = 12.dp
            ),
            color = foreground,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun EmptyLibraryCategory(
    title: String,
    description: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "♫",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
