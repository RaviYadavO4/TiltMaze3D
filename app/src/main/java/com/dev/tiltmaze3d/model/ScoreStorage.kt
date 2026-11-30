package com.dev.tiltmaze3d.model

import android.content.Context

class ScoreStorage(context: Context) {
    private val prefs = context.getSharedPreferences("tilt_maze_scores", Context.MODE_PRIVATE)

    fun getBestTime(levelName: String): Float? {
        val time = prefs.getFloat("best_$levelName", -1f)
        return if (time > 0f) time else null
    }

    fun saveTimeIfBest(levelName: String, newTimeSeconds: Float): Boolean {
        val currentBest = getBestTime(levelName)
        if (currentBest == null || newTimeSeconds < currentBest) {
            prefs.edit().putFloat("best_$levelName", newTimeSeconds).apply()
            return true
        }
        return false
    }
}
