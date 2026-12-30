package com.rootedrun.ttafhub.data

import android.content.Context

object RecentGamesStore {
    private const val PREFS_NAME = "ttaf_hub_prefs"
    private const val KEY_RECENT_IDS = "recent_game_ids"
    private const val DEFAULT_MAX_ITEMS = 6

    fun recordPlayed(
        context: Context,
        gameId: String,
        maxItems: Int = DEFAULT_MAX_ITEMS
    ) {
        if (gameId.isBlank()) return
        val updated = buildList {
            add(gameId)
            addAll(getRecentIds(context).filterNot { it == gameId })
        }.take(maxItems)

        context
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_RECENT_IDS, updated.joinToString(","))
            .apply()
    }

    fun getRecentIds(context: Context): List<String> {
        val raw = context
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_RECENT_IDS, "")
            .orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.split(",").filter { it.isNotBlank() }
    }

    fun getRecentGames(
        context: Context,
        catalogGames: List<CatalogGame>
    ): List<CatalogGame> {
        val byId = catalogGames.associateBy { it.id }
        return getRecentIds(context).mapNotNull { id -> byId[id] }
    }

    fun clear(context: Context) {
        context
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_RECENT_IDS)
            .apply()
    }
}
