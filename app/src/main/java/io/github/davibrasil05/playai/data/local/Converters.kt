package io.github.davibrasil05.playai.data.local

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json

// SQLite has no list column type, so genres are stored as a JSON array string
class Converters {

    @TypeConverter
    fun fromStringList(value: List<String>): String = Json.encodeToString(value)

    @TypeConverter
    fun toStringList(value: String): List<String> = Json.decodeFromString(value)
}
