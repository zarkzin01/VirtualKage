package com.virtualkage.app.desktop

import android.content.Context
import android.content.pm.PackageManager

data class DisplayCapability(
    val secondaryActivityFeature: Boolean,
    val androidApi: Int,
    val explanation: String
)

object DisplayCapabilityChecker {
    fun inspect(context: Context): DisplayCapability {
        val supported = context.packageManager.hasSystemFeature(
            PackageManager.FEATURE_ACTIVITIES_ON_SECONDARY_DISPLAYS
        )
        val api = android.os.Build.VERSION.SDK_INT
        val explanation = when {
            api < 29 -> "Android antigo: recursos de displays secundários podem ser limitados."
            !supported -> "O fabricante não declarou suporte a Activities em displays secundários."
            else -> "O sistema declara suporte; cada aplicativo ainda pode recusar o display."
        }
        return DisplayCapability(supported, api, explanation)
    }
}
