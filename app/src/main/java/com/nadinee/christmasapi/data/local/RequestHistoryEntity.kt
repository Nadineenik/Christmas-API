package com.nadinee.christmasapi.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "request_history")
data class RequestHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val method: String,
    val url: String,
    val headersJson: String,
    val body: String,
    val statusCode: Int?,
    val errorKind: String?,
    val durationMs: Long,
    val sizeBytes: Long,
    val isBookmarked: Boolean = false,
    val timestampMillis: Long = System.currentTimeMillis()
)
