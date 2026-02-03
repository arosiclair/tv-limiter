package com.arosiclair.tvlimiter

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.DisplayMetrics
import android.view.View
import android.util.Log
import android.view.Gravity
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityOptionsCompat
import androidx.core.content.ContextCompat
import androidx.leanback.app.BackgroundManager
import androidx.leanback.app.BrowseSupportFragment
import androidx.leanback.widget.ArrayObjectAdapter
import androidx.leanback.widget.HeaderItem
import androidx.leanback.widget.ImageCardView
import androidx.leanback.widget.ListRow
import androidx.leanback.widget.ListRowPresenter
import androidx.leanback.widget.OnItemViewClickedListener
import androidx.leanback.widget.OnItemViewSelectedListener
import androidx.leanback.widget.Presenter
import androidx.leanback.widget.Row
import androidx.leanback.widget.RowPresenter
import com.arosiclair.tvlimiter.data.model.AppInfo
import com.arosiclair.tvlimiter.data.repository.AppRepository
import com.arosiclair.tvlimiter.util.UsageStatsHelper
import java.util.Timer
import java.util.TimerTask

class MainFragment : BrowseSupportFragment() {

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var backgroundManager: BackgroundManager
    private var defaultBackground: Drawable? = null
    private lateinit var metrics: DisplayMetrics
    private var refreshTimer: Timer? = null

    private lateinit var appRepository: AppRepository
    private lateinit var usageStatsHelper: UsageStatsHelper
    private lateinit var rowsAdapter: ArrayObjectAdapter

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        Log.i(TAG, "onCreate")
        super.onActivityCreated(savedInstanceState)

        appRepository = AppRepository(requireContext())
        usageStatsHelper = UsageStatsHelper(requireContext())

        prepareBackgroundManager()
        setupUIElements()
        loadRows()
        setupEventListeners()
    }

    override fun onResume() {
        super.onResume()
        refreshData()
        startRefreshTimer()
    }

    override fun onPause() {
        super.onPause()
        stopRefreshTimer()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopRefreshTimer()
    }

    private fun prepareBackgroundManager() {
        backgroundManager = BackgroundManager.getInstance(activity)
        backgroundManager.attach(requireActivity().window)
        defaultBackground = ContextCompat.getDrawable(requireContext(), R.drawable.default_background)
        metrics = DisplayMetrics()
        requireActivity().windowManager.defaultDisplay.getMetrics(metrics)
        backgroundManager.drawable = defaultBackground
    }

    private fun setupUIElements() {
        title = getString(R.string.browse_title)
        headersState = HEADERS_ENABLED
        isHeadersTransitionOnBackEnabled = true
        brandColor = ContextCompat.getColor(requireContext(), R.color.fastlane_background)
        searchAffordanceColor = ContextCompat.getColor(requireContext(), R.color.search_opaque)
    }

    private fun loadRows() {
        rowsAdapter = ArrayObjectAdapter(ListRowPresenter())
        adapter = rowsAdapter
        refreshData()
    }

    private fun refreshData() {
        rowsAdapter.clear()

        val cardPresenter = CardPresenter()
        val allApps = appRepository.getInstalledApps()
        val appsWithLimits = allApps.filter { it.hasTimeLimit }

        // Row 1: Apps with Time Limits (only show if there are any)
        if (appsWithLimits.isNotEmpty()) {
            val limitedAppsAdapter = ArrayObjectAdapter(cardPresenter)
            appsWithLimits.forEach { limitedAppsAdapter.add(it) }
            val limitedHeader = HeaderItem(0L, getString(R.string.row_apps_with_limits))
            rowsAdapter.add(ListRow(limitedHeader, limitedAppsAdapter))
        }

        // Row 2: All Apps
        val allAppsAdapter = ArrayObjectAdapter(cardPresenter)
        allApps.forEach { allAppsAdapter.add(it) }
        val allAppsHeader = HeaderItem(1L, getString(R.string.row_all_apps))
        rowsAdapter.add(ListRow(allAppsHeader, allAppsAdapter))

        // Row 3: Settings
        val settingsPresenter = GridItemPresenter()
        val settingsAdapter = ArrayObjectAdapter(settingsPresenter)

        if (!usageStatsHelper.hasPermission()) {
            settingsAdapter.add(getString(R.string.grant_permission))
        }
        settingsAdapter.add(getString(R.string.refresh_apps))

        val settingsHeader = HeaderItem(2L, getString(R.string.row_settings))
        rowsAdapter.add(ListRow(settingsHeader, settingsAdapter))
    }

    private fun setupEventListeners() {
        setOnSearchClickedListener {
            Toast.makeText(requireContext(), "Search not implemented", Toast.LENGTH_SHORT).show()
        }

        onItemViewClickedListener = ItemViewClickedListener()
        onItemViewSelectedListener = ItemViewSelectedListener()
    }

    private fun startRefreshTimer() {
        stopRefreshTimer()
        refreshTimer = Timer()
        refreshTimer?.schedule(object : TimerTask() {
            override fun run() {
                handler.post { refreshData() }
            }
        }, REFRESH_INTERVAL_MS, REFRESH_INTERVAL_MS)
    }

    private fun stopRefreshTimer() {
        refreshTimer?.cancel()
        refreshTimer = null
    }

    private inner class ItemViewClickedListener : OnItemViewClickedListener {
        override fun onItemClicked(
            itemViewHolder: Presenter.ViewHolder,
            item: Any,
            rowViewHolder: RowPresenter.ViewHolder,
            row: Row
        ) {
            when (item) {
                is AppInfo -> {
                    Log.d(TAG, "App clicked: ${item.appName}")
                    val intent = Intent(requireContext(), DetailsActivity::class.java)
                    intent.putExtra(DetailsActivity.APP_PACKAGE, item.packageName)

                    val bundle = ActivityOptionsCompat.makeSceneTransitionAnimation(
                        requireActivity(),
                        (itemViewHolder.view as ImageCardView).mainImageView as View,
                        DetailsActivity.SHARED_ELEMENT_NAME
                    ).toBundle()
                    startActivity(intent, bundle)
                }
                is String -> {
                    when (item) {
                        getString(R.string.grant_permission) -> {
                            usageStatsHelper.openPermissionSettings()
                        }
                        getString(R.string.refresh_apps) -> {
                            refreshData()
                            Toast.makeText(requireContext(), "Refreshed", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    private inner class ItemViewSelectedListener : OnItemViewSelectedListener {
        override fun onItemSelected(
            itemViewHolder: Presenter.ViewHolder?,
            item: Any?,
            rowViewHolder: RowPresenter.ViewHolder,
            row: Row
        ) {
            // Could update background based on selection if desired
        }
    }

    private inner class GridItemPresenter : Presenter() {
        override fun onCreateViewHolder(parent: ViewGroup): ViewHolder {
            val view = TextView(parent.context)
            view.layoutParams = ViewGroup.LayoutParams(GRID_ITEM_WIDTH, GRID_ITEM_HEIGHT)
            view.isFocusable = true
            view.isFocusableInTouchMode = true
            view.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.default_background))
            view.setTextColor(Color.WHITE)
            view.gravity = Gravity.CENTER
            return ViewHolder(view)
        }

        override fun onBindViewHolder(viewHolder: ViewHolder, item: Any?) {
            (viewHolder.view as TextView).text = item as String
        }

        override fun onUnbindViewHolder(viewHolder: ViewHolder) {}
    }

    companion object {
        private const val TAG = "MainFragment"
        private const val GRID_ITEM_WIDTH = 200
        private const val GRID_ITEM_HEIGHT = 200
        private const val REFRESH_INTERVAL_MS = 60000L // Refresh every minute
    }
}
