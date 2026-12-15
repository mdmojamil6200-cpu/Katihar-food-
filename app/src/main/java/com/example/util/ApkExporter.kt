package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object ApkExporter {
    fun getInstalledApkSizeLabel(context: Context): String {
        return try {
            val path = context.applicationInfo?.sourceDir ?: return "Ready"
            val apkFile = File(path)
            if (!apkFile.exists()) return "Ready"
            val mb = apkFile.length() / (1024.0 * 1024.0)
            String.format("%.1f MB", mb)
        } catch (_: Exception) {
            "Ready"
        }
    }

    suspend fun copyInstalledApkToUri(context: Context, destinationUri: Uri): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val path = context.applicationInfo?.sourceDir
                    ?: error("Installed APK path unavailable")
                val sourceApk = File(path)
                require(sourceApk.exists()) { "Installed APK source not found on device" }
                val outStream = context.contentResolver.openOutputStream(destinationUri)
                    ?: error("Could not open destination file for saving APK")
                outStream.use { output ->
                    sourceApk.inputStream().use { input ->
                        input.copyTo(output)
                    }
                }
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun createShareApkIntent(context: Context): Result<Intent> =
        withContext(Dispatchers.IO) {
            try {
                val path = context.applicationInfo?.sourceDir
                    ?: error("Installed APK path unavailable")
                val sourceApk = File(path)
                require(sourceApk.exists()) { "Installed APK source not found on device" }
                val shareDir = File(context.cacheDir, "apks").apply { mkdirs() }
                val destApk = File(shareDir, "KatiharFood-v1.0.apk")
                sourceApk.inputStream().use { input ->
                    destApk.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                val contentUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    destApk
                )
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/vnd.android.package-archive"
                    putExtra(Intent.EXTRA_STREAM, contentUri)
                    putExtra(Intent.EXTRA_SUBJECT, "Katihar Food App (APK)")
                    putExtra(Intent.EXTRA_TEXT, "Install Katihar Food APK on your Android device.")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                Result.success(Intent.createChooser(shareIntent, "Share Katihar Food APK"))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}
