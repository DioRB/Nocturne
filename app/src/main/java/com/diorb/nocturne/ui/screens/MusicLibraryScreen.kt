package com.diorb.nocturne.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.diorb.nocturne.domain.model.Song
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.produceState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.material3.FilterChip
import androidx.compose.material3.TextButton
import androidx.activity.compose.BackHandler

private enum class LibraryCategory {
    SONGS,
    ALBUMS,
    ARTISTS
}

private data class AlbumSummary(
    val key: String,
    val name: String,
    val artist: String,
    val artworkUri: android.net.Uri?,
    val songCount: Int,
    val songs: List<Song>
)

private data class ArtistSummary(
    val name: String,
    val songCount: Int,
    val albumCount: Int
)

@Composable
fun MusicLibraryScreen(
    songs: List<Song>,
    isLoading: Boolean,
    error: String?,
    hasPermission: Boolean,
    onRequestPermission: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()
        .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        var selectedCategory by remember {
            mutableStateOf(LibraryCategory.SONGS)
        }

        var selectedAlbum by remember {
            mutableStateOf<AlbumSummary?>(null)
        }

        var selectedArtist by remember {
            mutableStateOf<ArtistSummary?>(null)
        }

        BackHandler(
            enabled = selectedAlbum != null || selectedArtist != null
        ) {
            when {
                selectedAlbum != null -> {
                    selectedAlbum = null
                }

                selectedArtist != null -> {
                    selectedArtist = null
                }
            }
        }

        val albums = remember(songs) {
            songs.groupBy {
                Triple(
                    it.albumId,
                    it.album.trim().lowercase(),
                    it.artist.trim().lowercase()
                )
            }.map { (key, albumSongs) ->

                AlbumSummary(
                    key = "${key.first}-${key.second}-${key.third}",
                    name = albumSongs.first().album,
                    artist = albumSongs.first().artist,
                    artworkUri = albumSongs.firstNotNullOfOrNull {
                        it.artworkUri
                    },
                    songCount = albumSongs.size,
                    songs = albumSongs
                )

            }.sortedBy { it.name.lowercase() }
        }

        val artists = remember(songs) {
            songs.groupBy {
                it.artist.trim().lowercase()
            }.map { (_, artistSongs) ->

                ArtistSummary(
                    name = artistSongs.first().artist,
                    songCount = artistSongs.size,
                    albumCount = artistSongs
                        .map { it.album.trim().lowercase() }
                        .distinct()
                        .size
                )

            }.sortedBy { it.name.lowercase() }
        }

        Text(
            text = "Biblioteca",
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelMedium,
        )

        Text(
            text = "Mis canciones",
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.headlineLarge
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedCategory == LibraryCategory.SONGS,
                onClick = { selectedCategory = LibraryCategory.SONGS },
                label = { Text("Canciones") }
            )

            FilterChip(
                selected = selectedCategory == LibraryCategory.ALBUMS,
                onClick = { selectedCategory = LibraryCategory.ALBUMS },
                label = { Text("Álbumes") }
            )

            FilterChip(
                selected = selectedCategory == LibraryCategory.ARTISTS,
                onClick = { selectedCategory = LibraryCategory.ARTISTS },
                label = { Text("Artistas") }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        when {
            !hasPermission -> {
                EmptyMessage(
                    title = "Acceso a la música",
                    description = "Necesito permisos para acceder acceder a la música"
                )
                Spacer(modifier = Modifier.height(20.dp))

                Surface(
                    modifier = Modifier
                        .fillMaxWidth().clickable(onClick = onRequestPermission),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Text(
                        text = "Conceder permiso",
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            error != null -> {
                EmptyMessage(
                    title = "Hubo un error y no se cargó la music",
                    description = error
                )
            }

            songs.isEmpty() -> {
                EmptyMessage(
                    title = "No se encontraron canciones",
                    description = "Seguramente no hay archivos en el telefono. Si hay aparecerán aquí"
                )
            }

            else -> {
                Text(
                    text = "${songs.size} canciones",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )

                Spacer(modifier = Modifier.height(12.dp))

                when {
                    // 1. Si seleccionamos un álbum, mostramos sus canciones
                    selectedAlbum != null -> {
                        AlbumDetailScreen(
                            album = selectedAlbum!!,
                            onBack = {
                                selectedAlbum = null
                            }
                        )
                    }

                    // 2. Si seleccionamos un artista, mostramos sus álbumes
                    selectedArtist != null -> {
                        ArtistDetailScreen(
                            artist = selectedArtist!!,
                            albums = albums.filter {
                                it.artist.trim().equals(
                                    selectedArtist!!.name.trim(),
                                    ignoreCase = true
                                )
                            },
                            onBack = {
                                selectedArtist = null
                            },
                            onAlbumClick = { album ->
                                selectedAlbum = album
                                selectedArtist = null
                            }
                        )
                    }

                    // 3. Si no hay ningún detalle seleccionado, mostramos la categoría
                    else -> {
                        when (selectedCategory) {
                            LibraryCategory.SONGS -> {
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(
                                        items = songs,
                                        key = { it.id }
                                    ) { song ->
                                        SongItem(song)
                                    }
                                }
                            }

                            LibraryCategory.ALBUMS -> {
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(
                                        items = albums,
                                        key = { it.key }
                                    ) { album ->
                                        AlbumItem(album = album) {
                                            selectedAlbum = album
                                        }
                                    }
                                }
                            }

                            LibraryCategory.ARTISTS -> {
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(
                                        items = artists,
                                        key = { it.name }
                                    ) { artist ->
                                        ArtistItem(artist = artist) {
                                            selectedArtist = artist
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Muestra las canciones en la biblioteca
@Composable
private fun SongItem(song: Song) {
    Row(modifier = Modifier.fillMaxWidth()
        .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AlbumArtwork(
            artworkUri = song.artworkUri
        )

        Column(
            modifier = Modifier
                .weight(1f).padding(start = 14.dp)
        ) {
            Text(
                text = song.title,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
            )

            Text (
                text = "${song.artist} ☆ ${song.album}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
            )
        }
    }
}

// Espacio para Mensajes
@Composable
private fun EmptyMessage(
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
            text = title,
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = description,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

// Para mostrar las portadas
@Composable
private fun AlbumArtwork(
    artworkUri: android.net.Uri?
) {
    val context = androidx.compose.ui.platform.LocalContext.current

    val bitmap by produceState<Bitmap ?>(
        initialValue = null,
        key1 = artworkUri
    ) {
        value = if (artworkUri != null) {
            try {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(artworkUri)?.use { input -> BitmapFactory.decodeStream(input) }
                }
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
    }

    Box(
        modifier = Modifier.size(56.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!.asImageBitmap(),
                contentDescription = "Portada del albúm",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(
                text = "♫",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}

@Composable
private fun AlbumItem(album: AlbumSummary, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AlbumArtwork(
            artworkUri = album.artworkUri
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 14.dp)
        ) {
            Text(
                text = album.name,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1
            )

            Text(
                text = album.artist,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = "${album.songCount} canciones",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun ArtistItem(artist: ArtistSummary, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(56.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "♫",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 14.dp)
        ) {
            Text(
                text = artist.name,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "${artist.albumCount} álbumes · ${artist.songCount} canciones",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun AlbumDetailScreen(
    album: AlbumSummary,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 8.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("Volver")
        }

        Spacer(modifier = Modifier.height(16.dp))

        AlbumArtwork(artworkUri = album.artworkUri)

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = album.name,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = album.artist,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = "${album.songCount} canciones",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(
                items = album.songs,
                key = {it.id}
            ) { song ->
                SongItem(song)
            }
        }

    }
}

@Composable
private fun ArtistDetailScreen(
    artist: ArtistSummary,
    albums: List<AlbumSummary>,
    onBack: () -> Unit,
    onAlbumClick: (AlbumSummary) -> Unit
){
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 8.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("Volver")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = artist.name,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = "${artist.albumCount} álbumes - ${artist.songCount} canciones",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Álbumes",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(
                items = albums,
                key = {it.key}
            ) {album ->
                AlbumItem(album=album) {
                    onAlbumClick(album)
                }
            }
        }
    }
}