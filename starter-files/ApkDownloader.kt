package com.rootedrun.ttafhub.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

sealed class DownloadResult {
    data class ReadyToInstall(val apkFile: File) : DownloadResult()
    data class Failed(val reason: String) : DownloadResult()
}

object ApkDownloader {
    private const val DOWNLOAD_DIR = "apks"

    fun downloadAndVerify(
        context: Context,
        game: CatalogGame,
        onProgress: (percent: Int) -> Unit = {}
    ): DownloadResult {
        if (game.apkUrl.isBlank()) {
            return DownloadResult.Failed("Missing apkUrl in catalog.json")
        }
        if (game.sha256.isBlank()) {
            return DownloadResult.Failed("Missing sha256 checksum in catalog.json")
        }

        val targetDir = File(context.cacheDir, DOWNLOAD_DIR).apply { mkdirs() }
        val tempFile = File(targetDir, "${game.id}.apk.part")
        val finalFile = File(targetDir, "${game.id}.apk")
        if (tempFile.exists()) tempFile.delete()

        val connection = (URL(game.apkUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = true
            connectTimeout = 15_000
            readTimeout = 30_000
        }

        try {
            val code = connection.responseCode
            if (code !in 200..299) {
                return DownloadResult.Failed("Download failed with HTTP $code")
            }

            val totalBytes = connection.contentLengthLong
            val digest = MessageDigest.getInstance("SHA-256")
            var downloadedBytes = 0L
            var lastReported = -1

            connection.inputStream.use { input ->
                tempFile.outputStream().use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        digest.update(buffer, 0, read)
                        downloadedBytes += read
                        if (totalBytes > 0L) {
                            val percent = ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100)
                            if (percent != lastReported) {
                                lastReported = percent
                                onProgress(percent)
                            }
                        }
                    }
                }
            }

            val actualHash = digest.digest().joinToString("") { "%02x".format(it) }
            val expectedHash = game.sha256.trim().lowercase()
            if (actualHash != expectedHash) {
                tempFile.delete()
                return DownloadResult.Failed("SHA-256 mismatch (file corrupted or replaced)")
            }

            if (finalFile.exists()) finalFile.delete()
            if (!tempFile.renameTo(finalFile)) {
                return DownloadResult.Failed("Could not finalize downloaded APK")
            }

            return DownloadResult.ReadyToInstall(finalFile)
        } catch (e: Exception) {
            tempFile.delete()
            return DownloadResult.Failed(e.message ?: "Unexpected download error")
        } finally {
            connection.disconnect()
        }
    }

    fun launchInstaller(context: Context, apkFile: File): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(settingsIntent)
            return false
        }

        val authority = "${context.packageName}.fileprovider"
        val apkUri = FileProvider.getUriForFile(context, authority, apkFile)
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(installIntent)
        return true
    }
}
