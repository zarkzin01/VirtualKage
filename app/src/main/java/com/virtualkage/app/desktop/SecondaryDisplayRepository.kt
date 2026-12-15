package com.virtualkage.app.desktop

import android.app.Activity
import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.display.DisplayManager
import android.view.Display

data class DisplayInfo(
    val id: Int,
    val name: String,
    val isPrimary: Boolean,
    val state: Int
)

sealed class DisplayLaunchResult {
    data class Started(val displayId: Int) : DisplayLaunchResult()
    data class Rejected(val reason: String) : DisplayLaunchResult()
}

class SecondaryDisplayRepository(context: Context) {
    private val appContext = context.applicationContext
    private val displayManager =
        context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager

    fun supportsSecondaryActivities(): Boolean =
        appContext.packageManager.hasSystemFeature(
            PackageManager.FEATURE_ACTIVITIES_ON_SECONDARY_DISPLAYS
        )

    fun listDisplays(): List<DisplayInfo> =
        displayManager.displays.map { display ->
            DisplayInfo(
                id = display.displayId,
                name = display.name ?: "Display ${display.displayId}",
                isPrimary = display.displayId == Display.DEFAULT_DISPLAY,
                state = display.state
            )
        }

    fun launchOnDisplay(activity: Activity, packageName: String, displayId: Int): DisplayLaunchResult {
        if (displayId == Display.DEFAULT_DISPLAY) {
            return DisplayLaunchResult.Rejected("Escolha um display secundário.")
        }
        if (!supportsSecondaryActivities()) {
            return DisplayLaunchResult.Rejected(
                "Este aparelho não declara suporte a Activities em displays secundários."
            )
        }
        val display = displayManager.getDisplay(displayId)
            ?: return DisplayLaunchResult.Rejected("O display selecionado não está mais disponível.")
        if (display.state != Display.STATE_ON) {
            return DisplayLaunchResult.Rejected("O display selecionado não está ligado.")
        }
        val intent: Intent = activity.packageManager.getLaunchIntentForPackage(packageName)
            ?: return DisplayLaunchResult.Rejected("O aplicativo não possui uma Activity de inicialização.")
        return try {
            val options = ActivityOptions.makeBasic().setLaunchDisplayId(displayId)
            activity.startActivity(intent, options.toBundle())
            DisplayLaunchResult.Started(displayId)
        } catch (error: SecurityException) {
            DisplayLaunchResult.Rejected(
                "Android/fabricante bloqueou o lançamento neste display: ${error.message ?: "sem detalhes"}"
            )
        } catch (error: Throwable) {
            DisplayLaunchResult.Rejected(
                "Não foi possível abrir no display: ${error.javaClass.simpleName}"
            )
        }
    }
}
