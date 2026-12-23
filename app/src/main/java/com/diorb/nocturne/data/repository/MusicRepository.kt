package com.diorb.nocturne.data.repository

import android.content.ContentResolver
import android.provider.MediaStore
import android.provider.MediaStore.Images.Media
import com.diorb.nocturne.domain.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.content.ContentUris
import android.net.Uri

class MusicRepository(
    private val contentResolver: ContentResolver
) {
    suspend fun getSongs(): List<Song> = withContext(Dispatchers.IO) {
        val songs = mutableListOf<Song>()

        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.ALBUM_ID
        )

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"

        val sortOrder = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"

        contentResolver.query(
            collection,
            projection,
            selection,
            null,
            sortOrder)?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(
                MediaStore.Audio.Media._ID
            )
            val titleColumn = cursor.getColumnIndexOrThrow(
                MediaStore.Audio.Media.TITLE
            )

            val artistColumn = cursor.getColumnIndexOrThrow(
                MediaStore.Audio.Media.ARTIST
            )

            val albumColumn = cursor.getColumnIndexOrThrow(
                MediaStore.Audio.Media.ALBUM
            )

            val durationColumn = cursor.getColumnIndexOrThrow(
                MediaStore.Audio.Media.DURATION
            )

            val mimeTypeColumn = cursor.getColumnIndexOrThrow(
                MediaStore.Audio.Media.MIME_TYPE
            )

            val albumIdColumns = cursor.getColumnIndexOrThrow(
                MediaStore.Audio.Media.ALBUM_ID
            )

            while (cursor.moveToNext()) {

                val id = cursor.getLong(idColumn)

                val contentUri = ContentUris.withAppendedId(
                    collection,
                    id
                ).buildUpon()
                        .appendPath(id.toString())
                        .build()

                val albumId = cursor.getLong(albumIdColumns)

                val artworkUri = if (albumId > 0) {
                    Uri.parse("content://media/external/audio/albumart/$albumId")
                } else {
                    null
                }

                val song = Song(
                    id = id,
                    title = cursor.getString(titleColumn) ?: "Desconocido",
                    artist = cursor.getString(artistColumn) ?: "Artista desconocido",
                    album = cursor.getString(albumColumn) ?: "Álbum desconocido",
                    duration = cursor.getLong(durationColumn),
                    contentUri = contentUri,
                    mimeType = cursor.getString(mimeTypeColumn),
                    albumId = albumId,
                    artworkUri = artworkUri
                )

                songs.add(song)
            }
        }

        songs
    }
}
