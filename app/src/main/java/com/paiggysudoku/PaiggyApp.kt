package com.paiggysudoku

import android.app.Application
import com.paiggysudoku.ui.AppThemeController

class PaiggyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Set night mode before the first Activity so the starting window
        // can follow the in-app theme instead of only the system theme.
        AppThemeController.init(this)
        AppThemeController.applyLaunchNightMode(this)
    }
}
