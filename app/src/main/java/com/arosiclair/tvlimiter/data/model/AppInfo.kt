package com.arosiclair.tvlimiter.data.model

import android.graphics.drawable.Drawable
import java.io.Serializable

data class AppInfo(
    val packageName: String,
    val appName: String,
    val icon: Drawable?,
    val usageTimeMs: Long = 0,
    val timeLimitMs: Long? = null,
    val isSystemApp: Boolean = false
) : Serializable {
    companion object {
        private const val serialVersionUID = 1L
    }

    val hasTimeLimit: Boolean
        get() = timeLimitMs != null

    val remainingTimeMs: Long?
        get() = timeLimitMs?.let { limit -> (limit - usageTimeMs).coerceAtLeast(0) }

    val usagePercentage: Float
        get() = timeLimitMs?.let { limit ->
            if (limit > 0) (usageTimeMs.toFloat() / limit * 100f).coerceIn(0f, 100f)
            else 0f
        } ?: 0f
}
