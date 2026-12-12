package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "downloaded_poems")
data class DownloadedPoem(
    @PrimaryKey val id: String,
    val title: String,
    val poem: String,
    val author: String,
    val date: String,
    val fontStyle: String = "Serif",
    val userId: String = "admin",
    val downloadedAt: Long = System.currentTimeMillis()
)

data class Poem(
    val id: String,
    val title: String,
    val poem: String,
    val author: String,
    val date: String,
    val fontStyle: String = "Serif",
    val userId: String = "admin",
    val isDownloaded: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

fun DownloadedPoem.toPoem(): Poem = Poem(
    id = id,
    title = title,
    poem = poem,
    author = author,
    date = date,
    fontStyle = fontStyle,
    userId = userId,
    isDownloaded = true,
    createdAt = downloadedAt
)

fun Poem.toDownloadedPoem(): DownloadedPoem = DownloadedPoem(
    id = id,
    title = title,
    poem = poem,
    author = author,
    date = date,
    fontStyle = fontStyle,
    userId = userId,
    downloadedAt = System.currentTimeMillis()
)
