package com.virtualkage.app.apps

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.os.Build

data class LaunchableApp(
    val label: String,
    val packageName: String,
    val isSystem: Boolean
)

class LauncherRepository(private val context: Context) {
    @Suppress("DEPRECATION")
    fun loadLaunchableApps(): List<LaunchableApp> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val activities = if (Build.VERSION.SDK_INT >= 33) {
            context.packageManager.queryIntentActivities(
                intent, android.content.pm.PackageManager.ResolveInfoFlags.of(0)
            )
        } else {
            context.packageManager.queryIntentActivities(intent, 0)
        }
        return activities.mapNotNull { info ->
            val activityInfo = info.activityInfo ?: return@mapNotNull null
            LaunchableApp(
                label = info.loadLabel(context.packageManager).toString(),
                packageName = activityInfo.packageName,
                isSystem = (activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            )
        }.distinctBy { it.packageName }.sortedBy { it.label.lowercase() }
    }
}
