package com.rootedrun.ttafhub.data

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

const val CATALOG_URL =
    "https://" + "raw.githubusercontent.com" +
        "/RootedRun/ttaf-game-hub-catalog/refs/heads/main/catalog.json"

data class GameCatalog(
    val schemaVersion: Int,
    val hubMinVersionCode: Int,
    val updatedAt: String,
    val games: List<CatalogGame>
)

data class CatalogGame(
    val id: String,
    val title: String,
    val packageName: String,
    val versionCode: Int,
    val versionName: String,
    val source: String,
    val enabled: Boolean,
    val mode: String,
    val abis: List<String>,
    val icon: String,
    val apkUrl: String,
    val sha256: String,
    val notes: String
)

object CatalogFetcher {
    fun fetch(urlString: String = CATALOG_URL): GameCatalog {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 10_000
        }
        try {
            val code = connection.responseCode
            if (code !in 200..299) {
                error("Catalog request failed with HTTP $code")
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            return parse(body)
        } finally {
            connection.disconnect()
        }
    }

    fun parse(rawJson: String): GameCatalog {
        val root = JSONObject(rawJson)
        val gamesArray = root.getJSONArray("games")
        val parsedGames = buildList {
            for (i in 0 until gamesArray.length()) {
                val item = gamesArray.getJSONObject(i)
                val abisArray = item.optJSONArray("abis")
                val abiList = buildList {
                    if (abisArray != null) {
                        for (j in 0 until abisArray.length()) {
                            add(abisArray.getString(j))
                        }
                    }
                }
                add(
                    CatalogGame(
                        id = item.getString("id"),
                        title = item.getString("title"),
                        packageName = item.optString("packageName", ""),
                        versionCode = item.optInt("versionCode", 0),
                        versionName = item.optString("versionName", ""),
                        source = item.optString("source", "reserved"),
                        enabled = item.optBoolean("enabled", false),
                        mode = item.optString("mode", "tbd"),
                        abis = abiList,
                        icon = item.optString("icon", ""),
                        apkUrl = item.optString("apkUrl", ""),
                        sha256 = item.optString("sha256", ""),
                        notes = item.optString("notes", "")
                    )
                )
            }
        }
        return GameCatalog(
            schemaVersion = root.getInt("schemaVersion"),
            hubMinVersionCode = root.optInt("hubMinVersionCode", 1),
            updatedAt = root.optString("updatedAt", ""),
            games = parsedGames
        )
    }
}
