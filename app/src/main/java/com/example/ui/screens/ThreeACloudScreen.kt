package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Launch
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.launch.RealCloudServer
import com.example.data.launch.RealCloudServerCatalog
import com.example.data.model.GameEntity
import com.example.ui.components.PlayVerseArtworkImage

private val ThreeALime = Color(0xFFB5F22B)
private val ThreeADarkLime = Color(0xFF6B8E23)
private val ThreeABg = Color(0xFF050805)
private val ThreeACard = Color(0xFF0E140E)

/**
 * Dedicated 3A Cloud Gaming (3A云游) hub inside Play Verse.
 * Styled to match the dark geometric 3A云游 launcher while connecting strictly
 * to the real Android client (com.sayx.sagame), official WeChat app, and the
 * official 3ayx.net web portal (with persistent on-device cookies).
 */
@Composable
fun ThreeACloudScreen(
    allGames: List<GameEntity>,
    isThreeAInstalled: Boolean,
    isWeChatInstalled: Boolean,
    onLaunchThreeAApp: () -> Unit,
    onLaunchWeChat: () -> Unit,
    onOpenThreeAWeb: (RealCloudServer) -> Unit,
    onOpenOpenNowApp: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val threeAGames = remember(allGames) {
        val priority = listOf(
            "forza_horizon_5",
            "gta_v",
            "rdr2",
            "cyberpunk_2077",
            "minecraft_java_bedrock",
            "upcoming_ananta",
            "nte_neverness_to_everness"
        )
        val prioritized = priority.mapNotNull { id -> allGames.firstOrNull { it.id == id } }
        val others = allGames
            .filter { g -> prioritized.none { it.id == g.id } && !g.title.contains("GTA VI", true) }
            .take(10)
        prioritized + others
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ThreeABg)
            .testTag("three_a_cloud_root")
    ) {
        // Subtle geometric cube lines matching the 3A云游 launcher look
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(ThreeALime.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(w * 0.55f, h * 0.25f),
                    radius = w * 0.85f
                )
            )
            val stroke = Stroke(width = 2.dp.toPx())
            val cube1 = Path().apply {
                moveTo(w * 0.62f, h * 0.08f)
                lineTo(w * 0.90f, h * 0.15f)
                lineTo(w * 0.86f, h * 0.34f)
                lineTo(w * 0.58f, h * 0.28f)
                close()
            }
            drawPath(cube1, color = ThreeALime.copy(alpha = 0.18f), style = stroke)
            val cube2 = Path().apply {
                moveTo(w * 0.14f, h * 0.18f)
                lineTo(w * 0.46f, h * 0.12f)
                lineTo(w * 0.52f, h * 0.30f)
                lineTo(w * 0.22f, h * 0.36f)
                close()
            }
            drawPath(cube2, color = ThreeALime.copy(alpha = 0.10f), style = stroke)
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("three_a_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    ThreeALogoBadge(size = 40.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "3A云游",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "3A Cloud Gaming • Real App & In-App Portal",
                            color = ThreeALime.copy(alpha = 0.85f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isThreeAInstalled) Color(0xFF143D12) else Color(0xFF2B220B),
                        border = BorderStroke(
                            1.dp,
                            if (isThreeAInstalled) ThreeALime.copy(alpha = 0.8f) else Color(0xFFF59E0B)
                        )
                    ) {
                        Text(
                            text = if (isThreeAInstalled) "INSTALLED" else "WEB READY",
                            color = if (isThreeAInstalled) ThreeALime else Color(0xFFFCD34D),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Primary Hero Launcher Card matching user's 3A云游 screenshot
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ThreeACard.copy(alpha = 0.94f),
                    border = BorderStroke(1.2.dp, ThreeALime.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ThreeALogoBadge(size = 54.dp)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "3A Cloud Gaming Hub",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Package: com.sayx.sagame • Official: 3ayx.net",
                                    color = Color.White.copy(alpha = 0.65f),
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = if (isWeChatInstalled) Color(0xFF4ADE80) else Color(0xFFFBBF24),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = if (isWeChatInstalled) "WeChat installed for sign-in" else "Install WeChat for 3A app sign-in",
                                        color = if (isWeChatInstalled) Color(0xFF86EFAC) else Color(0xFFFDE68A),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        // Primary green Launch button (like screenshot) + WeChat Login button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onLaunchThreeAApp,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ThreeALime,
                                    contentColor = Color(0xFF0A1403)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("three_a_launch_app_btn")
                            ) {
                                Icon(Icons.Rounded.Launch, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isThreeAInstalled) "Launch 3A App" else "Open 3A App",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    maxLines = 1
                                )
                            }

                            OutlinedButton(
                                onClick = onLaunchWeChat,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFF07C160)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF4ADE80)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("three_a_wechat_btn")
                            ) {
                                Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("WeChat", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }

                        // Secondary actions: open inside Play Verse WebView + OpenNOW alternative
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val base = RealCloudServerCatalog.servers.first { it.id == "three_a_cloud" }
                                    onOpenThreeAWeb(base)
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ThreeALime.copy(alpha = 0.55f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ThreeALime),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("three_a_open_web_btn")
                            ) {
                                Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("3A In-App Web", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                            }

                            OutlinedButton(
                                onClick = onOpenOpenNowApp,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.55f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF7DD3FC)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("three_a_opennow_btn")
                            ) {
                                Icon(Icons.Rounded.Cloud, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("OpenNOW", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }

                        // Honest security & Android platform note
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF101910),
                            border = BorderStroke(0.7.dp, ThreeALime.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Security,
                                    contentDescription = null,
                                    tint = ThreeALime,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Sign in once with your own WeChat account inside the official 3A云游 app or the 3A In-App Web portal. Play Verse saves cookies on your device so you stay signed in — it never stores or shares personal passwords.",
                                    color = Color.White.copy(alpha = 0.72f),
                                    fontSize = 10.sp,
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            // Library section header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "3A Cloud Gaming Library",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${threeAGames.size} titles",
                        color = ThreeALime.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Game cards (Forza Horizon 5 first!)
            items(threeAGames, key = { "three_a_${it.id}" }) { game ->
                ThreeAGameRowCard(
                    game = game,
                    isThreeAInstalled = isThreeAInstalled,
                    onPlayApp = onLaunchThreeAApp,
                    onPlayWeb = {
                        onOpenThreeAWeb(RealCloudServerCatalog.threeAForGame(game))
                    }
                )
            }
        }
    }
}

@Composable
private fun ThreeAGameRowCard(
    game: GameEntity,
    isThreeAInstalled: Boolean,
    onPlayApp: () -> Unit,
    onPlayWeb: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ThreeACard,
        border = BorderStroke(
            width = 0.9.dp,
            color = if (game.id == "forza_horizon_5") ThreeALime.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.14f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = if (isThreeAInstalled) onPlayApp else onPlayWeb)
            .testTag("three_a_game_${game.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(60.dp)
                    .clip(RoundedCornerShape(10.dp))
            ) {
                PlayVerseArtworkImage(
                    drawableRes = game.drawableRes,
                    imageUrl = game.steamCoverUrl,
                    contentDescription = game.title,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = game.title,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = game.subtitle,
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ThreeADarkLime.copy(alpha = 0.35f)
                    ) {
                        Text(
                            text = if (game.id == "forza_horizon_5") "FEATURED • 3A云游" else "3A云游",
                            color = ThreeALime,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.45f),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = if (isThreeAInstalled) "Opens 3A App" else "Opens 3A Web",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 9.sp
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ThreeALime,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = if (isThreeAInstalled) onPlayApp else onPlayWeb)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play ${game.title}",
                        tint = Color(0xFF0A1403),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "PLAY",
                        color = Color(0xFF0A1403),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
private fun ThreeALogoBadge(size: androidx.compose.ui.unit.Dp) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF0D1405),
        border = BorderStroke(1.2.dp, ThreeALime.copy(alpha = 0.8f)),
        modifier = Modifier.size(size)
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(7.dp)) {
            val w = this.size.width
            val h = this.size.height
            val apex = Path().apply {
                moveTo(w * 0.5f, h * 0.08f)
                lineTo(w * 0.92f, h * 0.90f)
                lineTo(w * 0.68f, h * 0.90f)
                lineTo(w * 0.50f, h * 0.52f)
                lineTo(w * 0.32f, h * 0.90f)
                lineTo(w * 0.08f, h * 0.90f)
                close()
            }
            drawPath(apex, color = ThreeALime)
        }
    }
}
