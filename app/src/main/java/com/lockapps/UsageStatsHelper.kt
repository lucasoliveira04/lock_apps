package com.lockapps

import android.app.usage.UsageStatsManager
import android.content.Context
import java.util.*

fun getMostUsedApps(context: Context): List<String> {

    val usageStatsManager =
        context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

    val calendar = Calendar.getInstance()
    calendar.add(Calendar.DAY_OF_YEAR, -1)

    val stats = usageStatsManager.queryUsageStats(
        UsageStatsManager.INTERVAL_DAILY,
        calendar.timeInMillis,
        System.currentTimeMillis()
    )

    val packageManager = context.packageManager

    return stats
        .sortedByDescending { it.totalTimeInForeground }
        .take(5)
        .mapNotNull { stat ->
            try {
                val appInfo = packageManager.getApplicationInfo(stat.packageName, 0)
                packageManager.getApplicationLabel(appInfo).toString()
            } catch (e: Exception) {
                null
            }
        }
}

