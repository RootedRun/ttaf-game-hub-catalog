package com.rootedrun.ttafhub.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build

enum class GameAction {
    PLAY,
    UPDATE,
    DOWNLOAD,
    OPEN_PLAY_STORE,
    UNSUPPORTED_ABI,
    COMING_SOON
}

object GameLauncher {

    fun isAbiSupported(game: CatalogGame): Boolean {
        if (game.abis.isEmpty()) return true
        return game.abis.any { abi -> abi in Build.SUPPORTED_ABIS }
    }

    fun getInstalledVersionCode(context: Context, packageName: String): Long? {
        if (packageName.isBlank()) return null
        return try {
            val info = context.packageManager.getPackageInfo(packageName, 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                info.versionCode.toLong()
            }
        } catch (_: Exception) {
            null
        }
    }

    fun resolveAction(context: Context, game: CatalogGame): GameAction {
        if (!game.enabled || game.source == "reserved") {
            return GameAction.COMING_SOON
        }

        val installedVersion = getInstalledVersionCode(context, game.packageName)
        if (installedVersion != null) {
            val needsUpdate =
                game.source == "direct" &&
                    game.versionCode > 0 &&
                    installedVersion < game.versionCode.toLong()
            return if (needsUpdate) GameAction.UPDATE else GameAction.PLAY
        }

        if (game.source == "playstore") {
            return GameAction.OPEN_PLAY_STORE
        }

        if (!isAbiSupported(game)) {
            return GameAction.UNSUPPORTED_ABI
        }

        return GameAction.DOWNLOAD
    }

    fun launchOrOpenStore(context: Context, game: CatalogGame): Boolean {
        if (game.packageName.isBlank()) return false

        val launchIntent = context.packageManager.getLaunchIntentForPackage(game.packageName)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
            return true
        }

        if (game.source == "playstore") {
            return openPlayStore(context, game.packageName)
        }

        return false
    }

        fun openPlayStore(context: Context, packageName: String): Boolean {
        val marketIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("market://details?id=$packageName")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        return try {
            context.startActivity(marketIntent)
            true
        } catch (_: ActivityNotFoundException) {
            val host = "play.google" + ".com"
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://$host/store/apps/details?id=$packageName")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(webIntent)
            true
        }
    }
