package com.rootedrun.ttafhub.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rootedrun.ttafhub.data.CatalogGame
import com.rootedrun.ttafhub.data.GameAction
import com.rootedrun.ttafhub.data.GameLauncher
import com.rootedrun.ttafhub.data.RecentGamesStore

@Composable
fun HubHomeScreen(
    games: List<CatalogGame>,
    onDownloadRequested: (CatalogGame) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchVisible by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var recentTick by remember { mutableStateOf(0) }

    val recentGames = remember(games, recentTick) {
        RecentGamesStore.getRecentGames(context, games)
    }

    val filteredGames = remember(games, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) games else games.filter { it.title.contains(q, ignoreCase = true) }
    }

    fun handleGameTap(game: CatalogGame) {
        when (GameLauncher.resolveAction(context, game)) {
            GameAction.PLAY,
            GameAction.OPEN_PLAY_STORE -> {
                if (GameLauncher.launchOrOpenStore(context, game)) {
                    RecentGamesStore.recordPlayed(context, game.id)
                    recentTick++
                }
            }
            GameAction.DOWNLOAD,
            GameAction.UPDATE -> onDownloadRequested(game)
            GameAction.UNSUPPORTED_ABI,
            GameAction.COMING_SOON -> Unit
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HubColors.ScreenBg)
    ) {
        // 1. Top bar matching canvas_reference.html
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HubColors.CardWhite)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill(label = "HUB v1", dotColor = HubColors.EmeraldGem)
                StatusPill(label = "${games.size} Games", dotColor = HubColors.BlueDiamond)
            }
            Text(
                text = if (searchVisible) "Close" else "Search",
                color = HubColors.AccentPurpleEnd,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable {
                        searchVisible = !searchVisible
                        if (!searchVisible) searchQuery = ""
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }

        if (searchVisible) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search games (e.g., Gold, Jetski, Pool)...") },
                singleLine = true,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HubColors.CardWhite)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }

        // 2. Promo banner row (1:2 split matching col-span-4 / col-span-8)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(102.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                HubColors.PromoBlueStart,
                                HubColors.PromoBlueMid,
                                HubColors.PromoBlueEnd
                            )
                        )
                    )
                    .padding(10.dp)
            ) {
                Text(
                    text = "DELISTED\nBUILDS",
                    color = Color.White,
                    fontSize = 12.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Box(
                modifier = Modifier
                    .weight(2f)
                    .height(102.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                HubColors.EventNavy,
                                HubColors.EventRoyal,
                                HubColors.EventSky
                            )
                        )
                    )
                    .padding(12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Column {
                    Text(
                        text = "RRPLAYS HUB",
                        color = Color(0xFFE0F2FE),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "TTaF Game\nLauncher",
                        color = Color.White,
                        fontSize = 15.sp,
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // 3. Wide Quest gradient banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            HubColors.QuestCyan,
                            HubColors.QuestYellow,
                            HubColors.QuestOrange
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Fan-made launcher • Not affiliated with Outfit7",
                color = HubColors.TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // 4. Recently Played row
        if (recentGames.isNotEmpty()) {
            Text(
                text = "Recently Played",
                color = HubColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(start = 14.dp, top = 16.dp, bottom = 8.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(recentGames, key = { it.id }) { game ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = HubColors.CardWhite,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .width(96.dp)
                            .clickable { handleGameTap(game) }
                    ) {
                        Text(
                            text = game.title,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = HubColors.TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }

        Text(
            text = "Recommended Games",
            color = HubColors.TextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(start = 14.dp, top = 16.dp, bottom = 8.dp)
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filteredGames, key = { it.id }) { game ->
                val action = remember(game) { GameLauncher.resolveAction(context, game) }
                val badgeText = when (action) {
                    GameAction.PLAY -> "Play"
                    GameAction.UPDATE -> "Update"
                    GameAction.DOWNLOAD -> "Download"
                    GameAction.OPEN_PLAY_STORE -> "Play Store"
                    GameAction.UNSUPPORTED_ABI -> "32-bit"
                    GameAction.COMING_SOON -> "Soon"
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { handleGameTap(game) }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(HubColors.CardWhite)
                            .border(1.dp, HubColors.PillBorder, RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = badgeText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = HubColors.AccentPurpleEnd
                        )
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = game.title,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = HubColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusPill(label: String, dotColor: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(CircleShape)
            .background(HubColors.PillSurface)
            .border(1.dp, HubColors.PillBorder, CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = HubColors.TextPrimary
        )
    }
}
