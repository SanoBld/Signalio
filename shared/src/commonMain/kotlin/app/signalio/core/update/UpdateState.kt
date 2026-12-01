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
package app.signalio.core.update

import app.signalio.core.util.APP_VERSION
import app.signalio.data.prefs.AppSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UpdateStatus {
    data object Idle : UpdateStatus

    data object Checking : UpdateStatus

    data object UpToDate : UpdateStatus

    /** The repository has no published release yet. */
    data object NoRelease : UpdateStatus

    data class Available(
        val release: ReleaseInfo,
        val asset: ReleaseAsset?,
    ) : UpdateStatus

    /** [rateLimited] is true when GitHub refused because of too many requests from this network. */
    data class Failed(
        val rateLimited: Boolean,
    ) : UpdateStatus
}

/**
 * Checks GitHub releases for a newer Signalio. One small request (about 10 KB) per check,
 * at most every [AUTO_INTERVAL_MS] when automatic: no background service, no battery cost.
 */
class UpdateState(
    private val settings: AppSettings,
    private val scope: CoroutineScope,
    private val platform: UpdatePlatform = createUpdatePlatform(),
) {
    private val _status = MutableStateFlow<UpdateStatus>(UpdateStatus.Idle)
    val status: StateFlow<UpdateStatus> = _status

    /** Hidden for this session by "Later" on the banner. */
    private val dismissed = MutableStateFlow<String?>(null)

    val platformName: String get() = platform.platformName

    /** Release to advertise in the banner and as a badge: available, not skipped, not dismissed. */
    val announced: StateFlow<ReleaseInfo?> =
        combine(_status, settings.updateSkipped.state, dismissed) { s, skipped, later ->
            (s as? UpdateStatus.Available)?.release?.takeIf { it.version != skipped && it.version != later }
        }.stateIn(scope, SharingStarted.Eagerly, null)

    /** True while a newer version exists, even if skipped (used for the settings badge). */
    val hasUpdate: StateFlow<Boolean> =
        _status
            .map { it is UpdateStatus.Available }
            .stateIn(scope, SharingStarted.Eagerly, false)

    private var job: Job? = null

    /**
     * Starts a check unless one is running. [notification] builds the (title, text) of the system
     * notification in the user's language; it is only used by automatic checks.
     */
    fun check(
        manual: Boolean,
        notification: ((ReleaseInfo) -> Pair<String, String>)? = null,
    ): Job? {
        if (job?.isActive == true) return job
        job =
            scope.launch {
                _status.value = UpdateStatus.Checking
                val res = platform.get(RELEASES_API)
                _status.value =
                    when {
                        res.code == 200 ->
                            runCatching { parseReleases(res.body) }.fold(
                                onSuccess = { list ->
                                    settings.updateLastCheck.value = nowMs()
                                    val newest = newestRelease(list, settings.updatePrereleases.value)
                                    when {
                                        newest == null -> UpdateStatus.NoRelease
                                        compareVersions(newest.version, APP_VERSION) > 0 ->
                                            UpdateStatus.Available(newest, pickAsset(newest, platform.target))
                                        else -> UpdateStatus.UpToDate
                                    }
                                },
                                onFailure = { UpdateStatus.Failed(false) },
                            )
                        res.code == 404 -> UpdateStatus.NoRelease
                        res.code == 403 || res.code == 429 -> UpdateStatus.Failed(true)
                        else -> UpdateStatus.Failed(false)
                    }
                val s = _status.value
                if (!manual && notification != null && s is UpdateStatus.Available) maybeNotify(s, notification)
            }
        return job
    }

    private fun maybeNotify(
        s: UpdateStatus.Available,
        text: (ReleaseInfo) -> Pair<String, String>,
    ) {
        val v = s.release.version
        if (!settings.updateNotify.value ||
            v == settings.updateSkipped.value ||
            v == settings.updateNotified.value
        ) {
            return
        }
        settings.updateNotified.value = v
        val (title, body) = text(s.release)
        platform.notify(title, body, s.asset?.url ?: s.release.pageUrl)
    }

    /**
     * Automatic checks for the app's lifetime: shortly after launch, then every [AUTO_INTERVAL_MS].
     * Call from a LaunchedEffect.
     */
    suspend fun runAutoChecks(notification: (ReleaseInfo) -> Pair<String, String>) {
        delay(STARTUP_DELAY_MS) // let the first scan and the UI settle first
        while (true) {
            if (settings.updateAutoCheck.value) check(manual = false, notification)?.join()
            delay(AUTO_INTERVAL_MS)
        }
    }

    fun later(release: ReleaseInfo) {
        dismissed.value = release.version
    }

    fun skip(release: ReleaseInfo) {
        settings.updateSkipped.value = release.version
    }

    fun unskip() {
        settings.updateSkipped.value = ""
    }

    private fun nowMs(): Long =
        kotlin.time.Clock.System
            .now()
            .toEpochMilliseconds()

    companion object {
        private const val STARTUP_DELAY_MS = 4_000L
        private const val AUTO_INTERVAL_MS = 12L * 60 * 60 * 1000
    }
}
