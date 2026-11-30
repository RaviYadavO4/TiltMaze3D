package com.dev.tiltmaze3d.model

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object LevelSerializer {
    private val jsonFormat = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    fun toJson(level: MazeLevel): String {
        return jsonFormat.encodeToString(level)
    }

    fun fromJson(jsonString: String): Result<MazeLevel> {
        return try {
            val level = jsonFormat.decodeFromString<MazeLevel>(jsonString)
            Result.success(level)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
