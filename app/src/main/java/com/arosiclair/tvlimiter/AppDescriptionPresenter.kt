package com.arosiclair.tvlimiter

import androidx.leanback.widget.AbstractDetailsDescriptionPresenter
import com.arosiclair.tvlimiter.data.model.AppInfo
import com.arosiclair.tvlimiter.util.TimeFormatter

class AppDescriptionPresenter : AbstractDetailsDescriptionPresenter() {

    override fun onBindDescription(viewHolder: ViewHolder, item: Any) {
        val appInfo = item as AppInfo

        viewHolder.title.text = appInfo.appName
        viewHolder.subtitle.text = appInfo.packageName

        val usageText = "Today's usage: ${TimeFormatter.formatDuration(appInfo.usageTimeMs)}"
        val limitText = if (appInfo.hasTimeLimit) {
            val remaining = appInfo.remainingTimeMs ?: 0
            "\nTime limit: ${TimeFormatter.formatDuration(appInfo.timeLimitMs!!)}" +
                    "\nRemaining: ${TimeFormatter.formatDuration(remaining)}"
        } else {
            "\nNo time limit set"
        }

        viewHolder.body.text = usageText + limitText
    }
}
