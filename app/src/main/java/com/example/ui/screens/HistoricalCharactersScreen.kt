package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.data.PlayerProfileState
import com.example.game.model.Faction
import com.example.game.model.GameCatalog
import com.example.game.model.HistoricalCharacter
import com.example.ui.components.FactionFlagBadge
import com.example.ui.components.RankHeaderBar
import com.example.ui.components.Ww1CommandButton
import com.example.ui.theme.AshGrey
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassMuted
import com.example.ui.theme.GunmetalDark
import com.example.ui.theme.HorizonBlue
import com.example.ui.theme.ParchmentIvory
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlatePanel
import com.example.ui.theme.TacticalGreen
import com.example.ui.theme.TrenchBlack

@Composable
fun HistoricalCharactersScreen(
    profile: PlayerProfileState,
    onSelectHero: (HistoricalCharacter) -> Unit,
    onDeployBattle: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var filterFaction by remember(profile.selectedFactionId) {
        mutableStateOf<Faction?>(profile.activeFaction)
    }

    val visibleHeroes = remember(filterFaction) {
        val target = filterFaction
        if (target == null) GameCatalog.historicalCharacters else GameCatalog.heroesForFaction(target)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(TrenchBlack, GunmetalDark, TrenchBlack)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        RankHeaderBar(title = "ИСТОРИЧЕСКИЕ ПОЛКОВОДЦЫ", profile = profile)

        // Faction Filter Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(null to "ВСЕ", Faction.TURKEY to "ТУРЦИЯ", Faction.GREAT_BRITAIN to "БРИТАНИЯ", Faction.GREECE to "ГРЕЦИЯ")
                .forEach { (faction, label) ->
                    val active = filterFaction == faction
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (active) BrassGold else SlatePanel)
                            .border(1.dp, if (active) BrassGold else SlateBorder, RoundedCornerShape(4.dp))
                            .testTag("hero_filter_${faction?.id ?: "all"}")
                            .clickable { filterFaction = faction },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (faction != null) {
                            FactionFlagBadge(
                                faction = faction,
                                modifier = Modifier.width(16.dp).height(11.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) TrenchBlack else ParchmentIvory,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(visibleHeroes, key = { it.id }) { hero ->
                val isSelected = profile.selectedHeroId == hero.id
                Surface(
                    color = if (isSelected) SlatePanel else GunmetalDark.copy(alpha = 0.9f),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) BrassGold else SlateBorder
                    ),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hero_card_${hero.id}")
                        .clickable { onSelectHero(hero) }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HeroPortraitMedallion(
                                hero = hero,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    FactionFlagBadge(
                                        faction = hero.faction,
                                        modifier = Modifier.width(22.dp).height(14.dp)
                                    )
                                    Text(
                                        text = hero.frontRu,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = HorizonBlue
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = hero.nameRu,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (isSelected) BrassGold else ParchmentIvory,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = hero.rankRu,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AshGrey
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Активный командир",
                                    tint = TacticalGreen,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = hero.quoteRu,
                            style = MaterialTheme.typography.bodyMedium,
                            fontStyle = FontStyle.Italic,
                            color = BrassGold.copy(alpha = 0.92f)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = hero.bioRu,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ParchmentIvory.copy(alpha = 0.86f)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Surface(
                            color = TrenchBlack.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, BrassMuted.copy(alpha = 0.55f)),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MilitaryTech,
                                    contentDescription = null,
                                    tint = BrassGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "БОНУС: ${hero.bonusRu}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ParchmentIvory,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Ww1CommandButton(
                            text = if (isSelected) "КОМАНДИР НАЗНАЧЕН" else "НАЗНАЧИТЬ КОМАНДИРОМ",
                            icon = if (isSelected) Icons.Filled.CheckCircle else Icons.Filled.MilitaryTech,
                            isPrimary = !isSelected,
                            onClick = { onSelectHero(hero) },
                            testTag = "hero_select_${hero.id}",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(10.dp)) }
        }

        Surface(
            color = TrenchBlack,
            border = BorderStroke(1.dp, BrassMuted.copy(alpha = 0.45f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .border(1.dp, SlateBorder, RoundedCornerShape(4.dp))
                        .testTag("heroes_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Назад",
                        tint = ParchmentIvory
                    )
                }
                Ww1CommandButton(
                    text = "В БОЙ С КОМАНДИРОМ",
                    icon = Icons.Filled.PlayArrow,
                    isPrimary = true,
                    onClick = onDeployBattle,
                    testTag = "heroes_deploy_button",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun HeroPortraitMedallion(
    hero: HistoricalCharacter,
    modifier: Modifier = Modifier
) {
    val accent = Color(hero.faction.accentColorHex)
    val coat = Color(hero.faction.coatColorHex)

    Box(
        modifier = modifier
            .clip(CircleShape)
            .border(2.dp, BrassGold, CircleShape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.85f), Color(0xFF1A1E24))
                )
            )
            // Shoulders / uniform coat
            drawOval(
                color = coat,
                topLeft = Offset(w * 0.14f, h * 0.64f),
                size = Size(w * 0.72f, h * 0.56f)
            )
            // Gold epaulettes
            drawRect(BrassGold, Offset(w * 0.18f, h * 0.67f), Size(w * 0.15f, h * 0.08f))
            drawRect(BrassGold, Offset(w * 0.67f, h * 0.67f), Size(w * 0.15f, h * 0.08f))
            // Collar sash for Pasha / leaders
            drawLine(accent, Offset(w * 0.42f, h * 0.66f), Offset(w * 0.58f, h * 0.96f), strokeWidth = w * 0.08f)
            // Head
            drawCircle(Color(0xFFD5B18C), radius = w * 0.19f, center = Offset(w * 0.5f, h * 0.44f))
            // Classic mustache
            val mustache = Path().apply {
                moveTo(w * 0.39f, h * 0.49f)
                quadraticTo(w * 0.5f, h * 0.45f, w * 0.61f, h * 0.49f)
                quadraticTo(w * 0.5f, h * 0.53f, w * 0.39f, h * 0.49f)
                close()
            }
            drawPath(mustache, Color(0xFF3E3024))

            // Iconic WW1 headwear per faction
            when (hero.faction) {
                Faction.TURKEY -> {
                    // Tall Karakul Kalpak hat (signature Mustafa Kemal Pasha look!)
                    drawRoundRect(
                        color = Color(0xFF2B241E),
                        topLeft = Offset(w * 0.29f, h * 0.13f),
                        size = Size(w * 0.42f, h * 0.21f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
                    )
                    drawLine(BrassGold, Offset(w * 0.31f, h * 0.33f), Offset(w * 0.69f, h * 0.33f), strokeWidth = 2.5f)
                }
                Faction.GREAT_BRITAIN -> {
                    // Peaked officer service cap
                    drawOval(Color(0xFF5A523B), Offset(w * 0.24f, h * 0.17f), Size(w * 0.52f, h * 0.16f))
                    drawRect(Color(0xFF3A3425), Offset(w * 0.29f, h * 0.29f), Size(w * 0.42f, h * 0.06f))
                    drawCircle(BrassGold, radius = w * 0.035f, center = Offset(w * 0.5f, h * 0.24f))
                }
                Faction.GREECE -> {
                    // Blue-grey Adrian steel helmet with crest
                    drawArc(
                        color = Color(0xFF3B5168),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(w * 0.26f, h * 0.16f),
                        size = Size(w * 0.48f, h * 0.30f)
                    )
                    drawLine(Color(0xFF2A3A4A), Offset(w * 0.21f, h * 0.31f), Offset(w * 0.79f, h * 0.31f), strokeWidth = 4f)
                    drawRect(Color(0xFF5B758F), Offset(w * 0.47f, h * 0.13f), Size(w * 0.06f, h * 0.10f))
                }
            }

            drawCircle(BrassGold.copy(alpha = 0.7f), style = Stroke(width = 2f))
        }
    }
}
