package com.example.melody.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SongMetadataOverrideDao {

    @Query("SELECT * FROM song_metadata_overrides")
    fun getAllOverrides(): Flow<List<SongMetadataOverrideEntity>>

    @Query("SELECT * FROM song_metadata_overrides WHERE songId = :songId LIMIT 1")
    suspend fun getOverrideForSong(songId: Long): SongMetadataOverrideEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOverride(overrideEntity: SongMetadataOverrideEntity)

    @Query("DELETE FROM song_metadata_overrides WHERE songId = :songId")
    suspend fun deleteOverrideForSong(songId: Long)
}
