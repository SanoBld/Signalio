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
package app.signalio.ui.screens.networks

import app.signalio.core.model.WifiBand
import app.signalio.core.model.WifiNetwork
import app.signalio.data.prefs.AppSettings
import app.signalio.data.prefs.NetworkSort
import app.signalio.data.prefs.favoriteKey
import app.signalio.data.repository.ScanRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

private data class Criteria(
    val band: WifiBand?,
    val favoritesOnly: Boolean,
    val query: String,
    val sort: NetworkSort,
    val security: String?,
    val minRssi: Int?,
)

/** Coarse security family of a network, used by the security filter. */
fun securityFamily(n: WifiNetwork): String {
    val u = (n.security + " " + n.capabilities).uppercase()
    return when {
        "WPA3" in u || "SAE" in u -> "WPA3"
        "WPA2" in u -> "WPA2"
        "WPA" in u -> "WPA"
        "WEP" in u -> "WEP"
        n.security.isBlank() || "OPEN" in u || "OWE" in u -> "Open"
        else -> "Other"
    }
}

class NetworksState(
    private val repo: ScanRepository,
    scope: CoroutineScope,
    private val settings: AppSettings,
) {
    val bandFilter = MutableStateFlow<WifiBand?>(null)
    val favoritesOnly = MutableStateFlow(false)
    val query = MutableStateFlow("")
    val security = MutableStateFlow<String?>(null)
    val minRssi = MutableStateFlow<Int?>(null)

    val allNetworks: StateFlow<List<WifiNetwork>> =
        repo.latest.map { it.networks }.stateIn(scope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val connection: StateFlow<app.signalio.core.model.ConnectionInfo?> =
        repo.latest.map { it.connection }.stateIn(scope, SharingStarted.WhileSubscribed(5_000), null)

    val connected: StateFlow<String?> =
        repo.latest.map { it.connectedBssid }.stateIn(scope, SharingStarted.WhileSubscribed(5_000), null)

    private val criteria =
        combine(
            bandFilter,
            favoritesOnly,
            query,
            settings.networkSort.state,
            combine(security, minRssi) { a, b ->
                a to
                    b
            },
        ) { b, f, q, s, sm ->
            Criteria(b, f, q.trim().lowercase(), s, sm.first, sm.second)
        }

    val networks: StateFlow<List<WifiNetwork>> =
        combine(repo.latest, criteria, settings.showHidden.state, settings.favorites.state) { snap, c, hidden, favs ->
            snap.networks
                .filter { n ->
                    (c.band == null || n.band == c.band) &&
                        (hidden || n.ssid.isNotBlank()) &&
                        (!c.favoritesOnly || favoriteKey(n) in favs) &&
                        (c.query.isEmpty() || n.matches(c.query)) &&
                        (c.security == null || securityFamily(n) == c.security) &&
                        (c.minRssi == null || n.rssi >= c.minRssi)
                }.sortedWith(comparatorFor(c.sort))
        }.stateIn(scope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun start() = repo.start()

    fun stop() = repo.stop()

    fun setBand(band: WifiBand?) {
        bandFilter.value = band
    }

    fun setFavoritesOnly(v: Boolean) {
        favoritesOnly.value = v
    }

    fun setQuery(v: String) {
        query.value = v
    }

    fun setSecurity(v: String?) {
        security.value = v
    }

    fun setMinRssi(v: Int?) {
        minRssi.value = v
    }

    fun setSort(v: NetworkSort) {
        settings.networkSort.value = v
    }
}

private fun WifiNetwork.matches(q: String): Boolean =
    ssid.lowercase().contains(q) ||
        bssid.lowercase().contains(q) ||
        vendor.lowercase().contains(q) ||
        security.lowercase().contains(q) ||
        "$channel" == q

private fun comparatorFor(sort: NetworkSort): Comparator<WifiNetwork> =
    when (sort) {
        NetworkSort.SIGNAL_DESC -> compareByDescending<WifiNetwork> { it.rssi }.thenBy { it.bssid }
        NetworkSort.SIGNAL_ASC -> compareBy<WifiNetwork> { it.rssi }.thenBy { it.bssid }
        NetworkSort.NAME ->
            compareBy<WifiNetwork> {
                it.ssid.isBlank()
            }.thenBy { it.ssid.lowercase() }.thenByDescending { it.rssi }.thenBy { it.bssid }
        NetworkSort.CHANNEL ->
            compareBy<WifiNetwork> {
                it.band.ordinal
            }.thenBy { it.channel }.thenByDescending { it.rssi }.thenBy { it.bssid }
        NetworkSort.BAND -> compareBy<WifiNetwork> { it.band.ordinal }.thenByDescending { it.rssi }.thenBy { it.bssid }
    }
