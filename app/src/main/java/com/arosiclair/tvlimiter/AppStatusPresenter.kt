package com.arosiclair.tvlimiter

import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.TextView
import androidx.leanback.widget.Presenter
import com.arosiclair.tvlimiter.data.model.AppInfo
import com.arosiclair.tvlimiter.util.TimeFormatter

class AppStatusPresenter : Presenter() {

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder {
        val view = TextView(parent.context)
        view.layoutParams = ViewGroup.LayoutParams(ITEM_WIDTH, ITEM_HEIGHT)
        view.isFocusable = true
        view.isFocusableInTouchMode = true
        view.setBackgroundColor(Color.parseColor("#3d3d3d"))
        view.setTextColor(Color.WHITE)
        view.gravity = Gravity.CENTER
        view.setPadding(16, 16, 16, 16)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(viewHolder: ViewHolder, item: Any?) {
        val appInfo = item as AppInfo
        val textView = viewHolder.view as TextView

        val statusText = buildString {
            append("Used today: ${TimeFormatter.formatDuration(appInfo.usageTimeMs)}")
            if (appInfo.hasTimeLimit) {
                val remaining = appInfo.remainingTimeMs ?: 0
                append("\nLimit: ${TimeFormatter.formatDuration(appInfo.timeLimitMs!!)}")
                append("\nRemaining: ${TimeFormatter.formatDuration(remaining)}")
                append("\n${appInfo.usagePercentage.toInt()}% used")
            }
        }
        textView.text = statusText

        // Color based on usage
        val backgroundColor = if (appInfo.hasTimeLimit) {
            when {
                appInfo.usagePercentage >= 100f -> Color.parseColor("#C62828")
                appInfo.usagePercentage >= 80f -> Color.parseColor("#EF6C00")
                appInfo.usagePercentage >= 50f -> Color.parseColor("#F9A825")
                else -> Color.parseColor("#2E7D32")
            }
        } else {
            Color.parseColor("#3d3d3d")
        }
        textView.setBackgroundColor(backgroundColor)
    }

    override fun onUnbindViewHolder(viewHolder: ViewHolder) {
        // Nothing to unbind
    }

    companion object {
        private const val ITEM_WIDTH = 300
        private const val ITEM_HEIGHT = 150
    }
}
