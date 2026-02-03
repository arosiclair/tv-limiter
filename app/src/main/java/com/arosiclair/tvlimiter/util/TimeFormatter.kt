package com.arosiclair.tvlimiter.util

import java.util.concurrent.TimeUnit

object TimeFormatter {

    fun formatDuration(ms: Long): String {
        if (ms < 0) return "0m"

        val hours = TimeUnit.MILLISECONDS.toHours(ms)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(ms) % 60

        return when {
            hours > 0 && minutes > 0 -> "${hours}h ${minutes}m"
            hours > 0 -> "${hours}h"
            minutes > 0 -> "${minutes}m"
            ms > 0 -> "<1m"
            else -> "0m"
        }
    }

    fun formatDurationShort(ms: Long): String {
        if (ms < 0) return "0m"

        val hours = TimeUnit.MILLISECONDS.toHours(ms)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(ms) % 60

        return when {
            hours > 0 -> "${hours}h ${minutes}m"
            minutes > 0 -> "${minutes}m"
            ms > 0 -> "<1m"
            else -> "0m"
        }
    }

    fun hoursToMs(hours: Float): Long {
        return (hours * 60 * 60 * 1000).toLong()
    }

    fun msToHours(ms: Long): Float {
        return ms / (60f * 60f * 1000f)
    }
}
