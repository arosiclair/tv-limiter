package com.arosiclair.tvlimiter.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.arosiclair.tvlimiter.data.model.AppInfo
import com.arosiclair.tvlimiter.data.preferences.TimeLimitPreferences
import com.arosiclair.tvlimiter.util.UsageStatsHelper

class AppRepository(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager
    private val timeLimitPreferences = TimeLimitPreferences(context)
    private val usageStatsHelper = UsageStatsHelper(context)

    fun getInstalledApps(): List<AppInfo> {
        val apps = mutableListOf<AppInfo>()
        val usageStats = usageStatsHelper.getTodayUsageStats()
        val timeLimits = timeLimitPreferences.getAllTimeLimits()

        // Get apps with LEANBACK_LAUNCHER intent
        val leanbackIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        }
        val leanbackApps = packageManager.queryIntentActivities(leanbackIntent, 0)

        // Get apps with regular LAUNCHER intent
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val launcherApps = packageManager.queryIntentActivities(launcherIntent, 0)

        // Combine and deduplicate
        val allResolveInfo = (leanbackApps + launcherApps).distinctBy { it.activityInfo.packageName }

        for (resolveInfo in allResolveInfo) {
            val packageName = resolveInfo.activityInfo.packageName

            // Skip our own app
            if (packageName == context.packageName) continue

            try {
                val appInfo = packageManager.getApplicationInfo(packageName, 0)
                val isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0

                apps.add(
                    AppInfo(
                        packageName = packageName,
                        appName = packageManager.getApplicationLabel(appInfo).toString(),
                        icon = packageManager.getApplicationIcon(appInfo),
                        usageTimeMs = usageStats[packageName] ?: 0,
                        timeLimitMs = timeLimits[packageName],
                        isSystemApp = isSystemApp
                    )
                )
            } catch (e: PackageManager.NameNotFoundException) {
                // App was uninstalled, skip it
            }
        }

        return apps.sortedBy { it.appName.lowercase() }
    }

    fun getAppsWithLimits(): List<AppInfo> {
        return getInstalledApps().filter { it.hasTimeLimit }
    }

    fun getAppInfo(packageName: String): AppInfo? {
        return getInstalledApps().find { it.packageName == packageName }
    }

    fun setTimeLimit(packageName: String, limitMs: Long) {
        timeLimitPreferences.setTimeLimit(packageName, limitMs)
    }

    fun removeTimeLimit(packageName: String) {
        timeLimitPreferences.removeTimeLimit(packageName)
    }
}
