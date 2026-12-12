package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface KobitanjoliDao {
    @Query("SELECT * FROM downloaded_poems ORDER BY downloadedAt DESC")
    fun getAllDownloadedPoems(): Flow<List<DownloadedPoem>>

    @Query("SELECT * FROM downloaded_poems WHERE id = :id")
    fun getDownloadedPoemById(id: String): Flow<DownloadedPoem?>

    @Query("SELECT * FROM downloaded_poems WHERE id = :id")
    suspend fun getDownloadedPoemDirect(id: String): DownloadedPoem?

    @Query("SELECT EXISTS(SELECT 1 FROM downloaded_poems WHERE id = :id)")
    fun isPoemDownloaded(id: String): Flow<Boolean>

    @Query("SELECT id FROM downloaded_poems")
    fun getAllDownloadedIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownloadedPoem(poem: DownloadedPoem)

    @Query("DELETE FROM downloaded_poems WHERE id = :id")
    suspend fun deleteDownloadedPoemById(id: String)

    @Query("DELETE FROM downloaded_poems")
    suspend fun deleteAllDownloadedPoems()
}
