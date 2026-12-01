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
package app.signalio.data.scanner

import android.Manifest
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.wifi.ScanResult
import android.net.wifi.SupplicantState
import android.net.wifi.WifiManager
import android.os.Build
import androidx.core.content.ContextCompat
import app.signalio.core.model.ConnectionInfo
import app.signalio.core.model.ScanSnapshot
import app.signalio.core.model.WifiNetwork
import app.signalio.core.util.Channels
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class AndroidWifiScanner(
    private val context: Context,
) : WifiScanner {
    private val wifi = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager

    override val isSupported: Boolean = true

    override suspend fun requestPermissions(): Boolean = hasPermission()

    private fun hasPermission(): Boolean {
        val perm =
            if (Build.VERSION.SDK_INT >=
                33
            ) {
                Manifest.permission.NEARBY_WIFI_DEVICES
            } else {
                Manifest.permission.ACCESS_FINE_LOCATION
            }
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        return ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED ||
            fine == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    override fun scans(intervalMs: Long): Flow<ScanSnapshot> =
        callbackFlow {
            fun publish() {
                if (!hasPermission()) return
                val now = System.currentTimeMillis()
                val nets =
                    try {
                        wifi.scanResults.map { it.toNetwork(now) }
                    } catch (_: SecurityException) {
                        return
                    }
                val conn =
                    connection()?.let { c ->
                        val m = nets.firstOrNull { it.bssid.equals(c.bssid, true) }
                        if (m ==
                            null
                        ) {
                            c
                        } else {
                            c.copy(
                                security = m.security,
                                channel = m.channel,
                                standard = c.standard.ifBlank { m.standard },
                            )
                        }
                    }
                trySend(ScanSnapshot(nets, now, conn?.bssid?.ifBlank { null }, conn))
            }
            val receiver =
                object : BroadcastReceiver() {
                    override fun onReceive(
                        c: Context?,
                        i: Intent?,
                    ) = publish()
                }
            ContextCompat.registerReceiver(
                context,
                receiver,
                IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION),
                ContextCompat.RECEIVER_NOT_EXPORTED,
            )
            launch {
                while (isActive) {
                    if (hasPermission()) {
                        @Suppress("DEPRECATION")
                        wifi.startScan()
                        publish()
                    }
                    delay(intervalMs.coerceAtLeast(MIN_SCAN_GAP_MS))
                }
            }
            awaitClose { context.unregisterReceiver(receiver) }
        }

    private fun ScanResult.toNetwork(now: Long): WifiNetwork {
        val ssidText = if (Build.VERSION.SDK_INT >= 33) wifiSsid?.toString()?.trim('"').orEmpty() else legacySsid()
        return WifiNetwork(
            ssid = ssidText,
            bssid = BSSID.orEmpty(),
            rssi = level,
            frequencyMhz = frequency,
            channel = Channels.channelOf(frequency),
            band = Channels.bandOf(frequency),
            width =
                when (channelWidth) {
                    ScanResult.CHANNEL_WIDTH_40MHZ -> app.signalio.core.model.ChannelWidth.MHZ_40
                    ScanResult.CHANNEL_WIDTH_80MHZ -> app.signalio.core.model.ChannelWidth.MHZ_80
                    ScanResult.CHANNEL_WIDTH_160MHZ, ScanResult.CHANNEL_WIDTH_80MHZ_PLUS_MHZ -> app.signalio.core.model.ChannelWidth.MHZ_160
                    else -> app.signalio.core.model.ChannelWidth.MHZ_20
                },
            security = securityOf(capabilities.orEmpty()),
            timestampMs = now,
            capabilities = capabilities.orEmpty(),
            standard = standardName(),
            centerFreq0 = centerFreq0,
            centerFreq1 = centerFreq1,
        )
    }

    @Suppress("DEPRECATION")
    private fun ScanResult.legacySsid(): String = SSID.orEmpty()

    @Suppress("DEPRECATION")
    private fun connectedBssid(): String? =
        try {
            wifi.connectionInfo
                ?.bssid
                ?.takeIf { it != "02:00:00:00:00:00" }
                ?.lowercase()
        } catch (_: Exception) {
            null
        }

    @Suppress("DEPRECATION")
    private fun connection(): ConnectionInfo? =
        try {
            val wi = wifi.connectionInfo
            if (wi == null || wi.supplicantState != SupplicantState.COMPLETED) {
                null
            } else {
                val dhcp = wifi.dhcpInfo
                val freq = wi.frequency.takeIf { it > 0 }
                ConnectionInfo(
                    ssid =
                        wi.ssid
                            .orEmpty()
                            .trim('"')
                            .let { if (it == "<unknown ssid>") "" else it },
                    bssid =
                        wi.bssid
                            ?.takeIf { it != "02:00:00:00:00:00" }
                            ?.lowercase()
                            .orEmpty(),
                    rssi = wi.rssi.takeIf { it > -127 },
                    frequencyMhz = freq,
                    channel = freq?.let { Channels.channelOf(it) },
                    linkSpeedMbps = wi.linkSpeed.takeIf { it > 0 },
                    txMbps = if (Build.VERSION.SDK_INT >= 29) wi.txLinkSpeedMbps.takeIf { it > 0 } else null,
                    rxMbps = if (Build.VERSION.SDK_INT >= 29) wi.rxLinkSpeedMbps.takeIf { it > 0 } else null,
                    standard = if (Build.VERSION.SDK_INT >= 30) standardLabel(wi.wifiStandard) else "",
                    ip = ipString(wi.ipAddress),
                    gateway = ipString(dhcp?.gateway ?: 0),
                    dns = ipString(dhcp?.dns1 ?: 0),
                )
            }
        } catch (_: Exception) {
            null
        }

    private fun ipString(i: Int): String =
        if (i == 0) "" else "${i and 255}.${i shr 8 and 255}.${i shr 16 and 255}.${i shr 24 and 255}"

    private fun ScanResult.standardName(): String {
        if (Build.VERSION.SDK_INT < 30) return ""
        return standardLabel(wifiStandard)
    }

    private fun standardLabel(code: Int): String =
        when (code) {
            1 -> "Legacy (802.11a/b/g)"
            4 -> "802.11n (Wi-Fi 4)"
            5 -> "802.11ac (Wi-Fi 5)"
            6 -> "802.11ax (Wi-Fi 6)"
            7 -> "802.11ad"
            8 -> "802.11be (Wi-Fi 7)"
            else -> ""
        }

    private fun securityOf(caps: String) =
        when {
            "SAE" in caps -> "WPA3"
            "WPA2" in caps -> "WPA2"
            "WPA" in caps -> "WPA"
            "WEP" in caps -> "WEP"
            else -> "Open"
        }
}
