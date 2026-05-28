package com.ide.astrocode.core.permissions

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat

object PermissionManager {

    // =========================
    // CHECKS
    // =========================

    fun hasFileAccess(): Boolean {

        return try {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Environment.isExternalStorageManager()
            } else {
                true
            }

        } catch (_: Exception) {
            false
        }
    }

    fun canInstallApks(context: Context): Boolean {

        return try {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.packageManager.canRequestPackageInstalls()
            } else {
                true
            }

        } catch (_: Exception) {
            false
        }
    }

    fun canDrawOverlay(context: Context): Boolean {

        return try {

            Settings.canDrawOverlays(context)

        } catch (_: Exception) {
            false
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {

        return try {

            NotificationManagerCompat.from(context).areNotificationsEnabled()

        } catch (_: Exception) {
            false
        }
    }

    // =========================
    // INTENTS
    // =========================

    fun openFilesPermission(context: Context) {

        try {

            val intent = Intent(
                Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                Uri.parse("package:${context.packageName}")
            )

            context.startActivity(intent)

        } catch (_: Exception) {

            try {

                val intent = Intent(
                    Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION
                )

                context.startActivity(intent)

            } catch (_: Exception) {
            }
        }
    }

    fun openNotificationPermission(context: Context) {

        try {

            val intent = Intent(
                Settings.ACTION_APP_NOTIFICATION_SETTINGS
            ).apply {

                putExtra(
                    Settings.EXTRA_APP_PACKAGE,
                    context.packageName
                )
            }

            context.startActivity(intent)

        } catch (_: Exception) {
        }
    }

    fun openInstallApkPermission(context: Context) {

        try {

            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            )

            context.startActivity(intent)

        } catch (_: Exception) {
        }
    }

    fun openOverlayPermission(context: Context) {

        try {

            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}")
            )

            context.startActivity(intent)

        } catch (_: Exception) {
        }
    }
}
