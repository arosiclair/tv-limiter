package com.arosiclair.tvlimiter

import android.graphics.Color
import android.graphics.drawable.Drawable
import androidx.leanback.widget.ImageCardView
import androidx.leanback.widget.Presenter
import androidx.core.content.ContextCompat
import android.util.Log
import android.view.ViewGroup
import com.arosiclair.tvlimiter.data.model.AppInfo
import com.arosiclair.tvlimiter.util.TimeFormatter

class CardPresenter : Presenter() {
    private var mDefaultCardImage: Drawable? = null
    private var sSelectedBackgroundColor: Int = 0
    private var sDefaultBackgroundColor: Int = 0

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder {
        Log.d(TAG, "onCreateViewHolder")

        sDefaultBackgroundColor = ContextCompat.getColor(parent.context, R.color.default_background)
        sSelectedBackgroundColor = ContextCompat.getColor(parent.context, R.color.selected_background)
        mDefaultCardImage = ContextCompat.getDrawable(parent.context, R.drawable.app_icon_your_company)

        val cardView = object : ImageCardView(parent.context) {
            override fun setSelected(selected: Boolean) {
                updateCardBackgroundColor(this, selected, null)
                super.setSelected(selected)
            }
        }

        cardView.isFocusable = true
        cardView.isFocusableInTouchMode = true
        updateCardBackgroundColor(cardView, false, null)
        return ViewHolder(cardView)
    }

    override fun onBindViewHolder(viewHolder: ViewHolder, item: Any?) {
        val cardView = viewHolder.view as ImageCardView
        Log.d(TAG, "onBindViewHolder")

        when (item) {
            is AppInfo -> bindAppInfo(cardView, item)
            null -> Log.w(TAG, "Item is null")
            else -> Log.w(TAG, "Unknown item type: ${item.javaClass}")
        }
    }

    private fun bindAppInfo(cardView: ImageCardView, appInfo: AppInfo) {
        cardView.titleText = appInfo.appName

        // Set content text based on whether there's a time limit
        cardView.contentText = if (appInfo.hasTimeLimit) {
            val remaining = appInfo.remainingTimeMs ?: 0
            "Remaining: ${TimeFormatter.formatDuration(remaining)}"
        } else {
            "Used: ${TimeFormatter.formatDuration(appInfo.usageTimeMs)}"
        }

        cardView.setMainImageDimensions(CARD_WIDTH, CARD_HEIGHT)

        // Set app icon
        if (appInfo.icon != null) {
            cardView.mainImage = appInfo.icon
        } else {
            cardView.mainImage = mDefaultCardImage
        }

        // Update background color based on usage percentage
        updateCardBackgroundColor(cardView, cardView.isSelected, appInfo)
    }

    override fun onUnbindViewHolder(viewHolder: ViewHolder) {
        Log.d(TAG, "onUnbindViewHolder")
        val cardView = viewHolder.view as ImageCardView
        cardView.badgeImage = null
        cardView.mainImage = null
    }

    private fun updateCardBackgroundColor(view: ImageCardView, selected: Boolean, appInfo: AppInfo?) {
        val color = when {
            selected -> sSelectedBackgroundColor
            appInfo?.hasTimeLimit == true -> getUsageColor(appInfo.usagePercentage)
            else -> sDefaultBackgroundColor
        }
        view.setBackgroundColor(color)
        view.setInfoAreaBackgroundColor(color)
    }

    private fun getUsageColor(percentage: Float): Int {
        return when {
            percentage >= 100f -> Color.parseColor("#C62828") // Red - over limit
            percentage >= 80f -> Color.parseColor("#EF6C00")  // Orange - almost at limit
            percentage >= 50f -> Color.parseColor("#F9A825")  // Yellow - halfway
            else -> Color.parseColor("#2E7D32")               // Green - plenty of time
        }
    }

    companion object {
        private const val TAG = "CardPresenter"
        private const val CARD_WIDTH = 176
        private const val CARD_HEIGHT = 176
    }
}
