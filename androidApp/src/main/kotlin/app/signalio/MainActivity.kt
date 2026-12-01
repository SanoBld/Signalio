/*
 * Signalio
 * Copyright (C) 2026 Signalio Contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Portions derived from WiFiAnalyzer (VREM Software Development, GPL-3.0+)
 * and Metrolist (GPL-3.0). See THIRD_PARTY_LICENSES.md.
 */
package app.signalio

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import app.signalio.data.map.TileCache
import app.signalio.data.repository.ScanRepository
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    private val scanRepo: ScanRepository by inject()
    private val tiles: TileCache by inject()
    private val permissions = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val perms =
            buildList {
                add(Manifest.permission.ACCESS_FINE_LOCATION)
                if (Build.VERSION.SDK_INT >= 33) {
                    add(Manifest.permission.NEARBY_WIFI_DEVICES)
                    add(Manifest.permission.POST_NOTIFICATIONS) // update notifications
                }
            }
        permissions.launch(perms.toTypedArray())
        setContent { App() }
    }

    // Scanning stops while the app is not visible: Android throttles background scans anyway, so it would only burn battery.
    override fun onStart() {
        super.onStart()
        scanRepo.setForeground(true)
    }

    override fun onStop() {
        scanRepo.setForeground(false)
        super.onStop()
    }

    // The system asks for memory back (app in the background or device short of RAM): drop cached map tiles,
    // they are fetched again when the heatmap is shown.
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= android.content.ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) tiles.trim()
    }
}
