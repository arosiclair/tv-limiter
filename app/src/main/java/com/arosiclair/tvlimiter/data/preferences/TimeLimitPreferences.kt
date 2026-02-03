package com.arosiclair.tvlimiter.data.preferences

import android.content.Context
import android.content.SharedPreferences

class TimeLimitPreferences(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun setTimeLimit(packageName: String, limitMs: Long) {
        prefs.edit().putLong(packageName, limitMs).apply()
    }

    fun getTimeLimit(packageName: String): Long? {
        return if (prefs.contains(packageName)) {
            prefs.getLong(packageName, 0)
        } else {
            null
        }
    }

    fun removeTimeLimit(packageName: String) {
        prefs.edit().remove(packageName).apply()
    }

    fun getAllTimeLimits(): Map<String, Long> {
        return prefs.all.mapNotNull { (key, value) ->
            if (value is Long) key to value else null
        }.toMap()
    }

    fun hasTimeLimit(packageName: String): Boolean {
        return prefs.contains(packageName)
    }

    companion object {
        private const val PREFS_NAME = "time_limits"
    }
}
