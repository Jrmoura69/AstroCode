package com.ide.astrocode

import android.app.Application
import com.ide.astrocode.plugins.PluginManager

class AstroCodeApp : Application() {
    override fun onCreate() {
        super.onCreate()
        PluginManager.init(this)
    }
}
