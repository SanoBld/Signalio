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

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import app.signalio.core.util.APP_VERSION
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.core.context.GlobalContext
import java.net.HttpURLConnection
import java.net.URL

actual fun createUpdatePlatform(): UpdatePlatform = AndroidUpdatePlatform

private object AndroidUpdatePlatform : UpdatePlatform {
    private const val CHANNEL_ID = "updates"
    private const val NOTIFICATION_ID = 4201

    private val context: Context get() = GlobalContext.get().get()

    override val target: UpdateTarget = UpdateTarget.Android(Build.SUPPORTED_ABIS.toList())

    override val platformName: String = "Android"

    override suspend fun get(url: String): HttpText =
        withContext(Dispatchers.IO) {
            try {
                val c = URL(url).openConnection() as HttpURLConnection
                c.connectTimeout = 10_000
                c.readTimeout = 10_000
                c.setRequestProperty("Accept", "application/vnd.github+json")
                c.setRequestProperty("User-Agent", "Signalio/$APP_VERSION")
                val code = c.responseCode
                val stream = if (code in 200..299) c.inputStream else c.errorStream
                val body = stream?.use { it.readBytes().decodeToString() }.orEmpty()
                c.disconnect()
                HttpText(code, body)
            } catch (_: Exception) {
                HttpText(-1, "")
            }
        }

    override fun notify(
        title: String,
        text: String,
        url: String,
    ) {
        runCatching {
            val ctx = context
            if (Build.VERSION.SDK_INT >= 33 &&
                ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
            val nm = ctx.getSystemService(NotificationManager::class.java) ?: return
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Updates", NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = "New Signalio versions"
                },
            )
            val open =
                PendingIntent.getActivity(
                    ctx,
                    0,
                    Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
                )
            val n =
                Notification
                    .Builder(ctx, CHANNEL_ID)
                    .setSmallIcon(android.R.drawable.stat_sys_download_done)
                    .setContentTitle(title)
                    .setContentText(text)
                    .setStyle(Notification.BigTextStyle().bigText(text))
                    .setContentIntent(open)
                    .setAutoCancel(true)
                    .build()
            nm.notify(NOTIFICATION_ID, n)
        }
    }
}
