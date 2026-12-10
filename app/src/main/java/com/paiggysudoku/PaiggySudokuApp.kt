package com.paiggysudoku

import android.app.Application
import com.paiggysudoku.ui.AppThemeController

class PaiggySudokuApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Night mode must be applied before the first Activity splash resolves resources.
        AppThemeController.init(this)
    }
}
