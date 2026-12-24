package com.example.melody.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "song_metadata_overrides")
data class SongMetadataOverrideEntity(
    @PrimaryKey
    val songId: Long,
    val customTitle: String? = null,
    val customArtist: String? = null,
    val customAlbum: String? = null,
    val updatedAt: Long = System.currentTimeMillis()
)
