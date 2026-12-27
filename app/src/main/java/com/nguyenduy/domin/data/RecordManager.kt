package com.nguyenduy.domin.data

import android.content.Context
import com.nguyenduy.domin.model.Difficulty

class RecordManager(context: Context) {

    private val prefs = context.getSharedPreferences("domin_records", Context.MODE_PRIVATE)

    fun getBestTime(difficulty: Difficulty): Int? {
        val value = prefs.getInt(difficulty.prefKey, -1)
        return if (value >= 0) value else null
    }

    fun updateBestTimeIfFaster(difficulty: Difficulty, seconds: Int): Boolean {
        val currentBest = getBestTime(difficulty)
        if (currentBest == null || seconds < currentBest) {
            prefs.edit().putInt(difficulty.prefKey, seconds).apply()
            return true
        }
        return false
    }
}
