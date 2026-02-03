package com.arosiclair.tvlimiter

import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.leanback.app.DetailsSupportFragment
import androidx.leanback.widget.Action
import androidx.leanback.widget.ArrayObjectAdapter
import androidx.leanback.widget.ClassPresenterSelector
import androidx.leanback.widget.DetailsOverviewRow
import androidx.leanback.widget.FullWidthDetailsOverviewRowPresenter
import androidx.leanback.widget.FullWidthDetailsOverviewSharedElementHelper
import androidx.leanback.widget.HeaderItem
import androidx.leanback.widget.ListRow
import androidx.leanback.widget.ListRowPresenter
import androidx.leanback.widget.OnActionClickedListener
import androidx.leanback.widget.SparseArrayObjectAdapter
import com.arosiclair.tvlimiter.data.model.AppInfo
import com.arosiclair.tvlimiter.data.repository.AppRepository
import com.arosiclair.tvlimiter.util.TimeFormatter

class AppDetailsFragment : DetailsSupportFragment() {

    private var packageName: String? = null
    private var appInfo: AppInfo? = null
    private lateinit var appRepository: AppRepository
    private lateinit var detailsOverviewRow: DetailsOverviewRow
    private lateinit var actionAdapter: SparseArrayObjectAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        Log.d(TAG, "onCreate")
        super.onCreate(savedInstanceState)

        appRepository = AppRepository(requireContext())
        packageName = requireActivity().intent.getStringExtra(DetailsActivity.APP_PACKAGE)

        if (packageName == null) {
            Log.e(TAG, "No package name provided")
            requireActivity().finish()
            return
        }

        appInfo = appRepository.getAppInfo(packageName!!)
        if (appInfo == null) {
            Log.e(TAG, "App not found: $packageName")
            requireActivity().finish()
            return
        }

        setupDetailsOverviewRow()
        setupDetailsOverviewRowPresenter()
    }

    private fun setupDetailsOverviewRow() {
        Log.d(TAG, "setupDetailsOverviewRow")
        val app = appInfo ?: return

        detailsOverviewRow = DetailsOverviewRow(app)

        // Set app icon
        val icon = app.icon ?: ContextCompat.getDrawable(requireContext(), R.drawable.app_icon_your_company)
        detailsOverviewRow.imageDrawable = icon

        // Setup actions
        actionAdapter = SparseArrayObjectAdapter()

        // Time limit options (in hours)
        val timeLimitOptions = listOf(0.5f, 1f, 1.5f, 2f, 3f, 4f, 5f, 6f)

        timeLimitOptions.forEachIndexed { index, hours ->
            val label = if (hours < 1f) "${(hours * 60).toInt()}m" else "${hours.toInt()}h"
            actionAdapter.set(
                index,
                Action(
                    ACTION_TIME_LIMIT_BASE + index.toLong(),
                    label,
                    "Set limit"
                )
            )
        }

        // No Limit action
        actionAdapter.set(
            timeLimitOptions.size,
            Action(ACTION_NO_LIMIT, getString(R.string.no_limit), "Remove limit")
        )

        // Launch App action
        actionAdapter.set(
            timeLimitOptions.size + 1,
            Action(ACTION_LAUNCH_APP, getString(R.string.launch_app), "Open app")
        )

        detailsOverviewRow.actionsAdapter = actionAdapter

        val presenterSelector = ClassPresenterSelector()
        val detailsPresenter = FullWidthDetailsOverviewRowPresenter(AppDescriptionPresenter())

        val sharedElementHelper = FullWidthDetailsOverviewSharedElementHelper()
        sharedElementHelper.setSharedElementEnterTransition(
            requireActivity(),
            DetailsActivity.SHARED_ELEMENT_NAME
        )
        detailsPresenter.setListener(sharedElementHelper)
        detailsPresenter.isParticipatingEntranceTransition = true

        detailsPresenter.onActionClickedListener = OnActionClickedListener { action ->
            handleAction(action)
        }

        presenterSelector.addClassPresenter(DetailsOverviewRow::class.java, detailsPresenter)
        presenterSelector.addClassPresenter(ListRow::class.java, ListRowPresenter())

        val adapter = ArrayObjectAdapter(presenterSelector)
        adapter.add(detailsOverviewRow)

        // Add current status row
        val statusHeader = HeaderItem(0, getString(R.string.current_status))
        val statusPresenter = AppStatusPresenter()
        val statusAdapter = ArrayObjectAdapter(statusPresenter)
        statusAdapter.add(app)
        adapter.add(ListRow(statusHeader, statusAdapter))

        setAdapter(adapter)
    }

    private fun handleAction(action: Action) {
        val app = appInfo ?: return
        val timeLimitOptions = listOf(0.5f, 1f, 1.5f, 2f, 3f, 4f, 5f, 6f)

        when (action.id) {
            ACTION_NO_LIMIT -> {
                appRepository.removeTimeLimit(app.packageName)
                Toast.makeText(requireContext(), "Time limit removed", Toast.LENGTH_SHORT).show()
                requireActivity().finish()
            }
            ACTION_LAUNCH_APP -> {
                launchApp(app.packageName)
            }
            else -> {
                // Time limit action
                val index = (action.id - ACTION_TIME_LIMIT_BASE).toInt()
                if (index in timeLimitOptions.indices) {
                    val hours = timeLimitOptions[index]
                    val limitMs = TimeFormatter.hoursToMs(hours)
                    appRepository.setTimeLimit(app.packageName, limitMs)
                    val label = if (hours < 1f) "${(hours * 60).toInt()} minutes" else "${hours.toInt()} hours"
                    Toast.makeText(requireContext(), "Time limit set: $label", Toast.LENGTH_SHORT).show()
                    requireActivity().finish()
                }
            }
        }
    }

    private fun launchApp(packageName: String) {
        val launchIntent = requireContext().packageManager.getLeanbackLaunchIntentForPackage(packageName)
            ?: requireContext().packageManager.getLaunchIntentForPackage(packageName)

        if (launchIntent != null) {
            startActivity(launchIntent)
        } else {
            Toast.makeText(requireContext(), "Cannot launch app", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupDetailsOverviewRowPresenter() {
        // Additional setup if needed
    }

    companion object {
        private const val TAG = "AppDetailsFragment"
        private const val ACTION_TIME_LIMIT_BASE = 100L
        private const val ACTION_NO_LIMIT = 200L
        private const val ACTION_LAUNCH_APP = 201L
    }
}
