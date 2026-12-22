package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.game.model.Faction
import com.example.game.model.GameCatalog
import com.example.ui.components.FactionFlagBadge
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
fun FactionSelectScreen(
    initialFaction: Faction,
    allowBack: Boolean,
    onConfirmFaction: (Faction) -> Unit,
    onBack: () -> Unit
) {
    if (allowBack) {
        BackHandler(onBack = onBack)
    }

    var selectedFaction by remember(initialFaction) { mutableStateOf(initialFaction) }
    val selectedAccent = Color(selectedFaction.accentColorHex)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0E1216),
                        selectedAccent.copy(alpha = 0.22f),
                        TrenchBlack
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Subtle diagonal tactical grid backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 68f
            val lineCol = BrassMuted.copy(alpha = 0.06f)
            var x = 0f
            while (x < size.width) {
                drawLine(lineCol, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(lineCol, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                y += step
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (allowBack) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .border(1.dp, SlateBorder, RoundedCornerShape(4.dp))
                            .testTag("faction_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = ParchmentIvory
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(48.dp))
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Flag, contentDescription = null, tint = BrassGold, modifier = Modifier.size(16.dp))
                        Text(
                            text = "ФРОНТ ЧЕСТИ: 1916–1922",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrassGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "ВЫБЕРИТЕ СТОРОНУ",
                        style = MaterialTheme.typography.headlineLarge,
                        color = ParchmentIvory,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.size(48.dp))
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "При первом входе выберите державу. Вы сможете сменить сторону позже в главном меню.",
                style = MaterialTheme.typography.bodyMedium,
                color = AshGrey,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 560.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val isWide = maxWidth >= 720.dp
                val scrollState = rememberScrollState()

                if (isWide) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Faction.entries.forEach { faction ->
                            FactionChoiceCard(
                                faction = faction,
                                isSelected = faction == selectedFaction,
                                onClick = { selectedFaction = faction },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Faction.entries.forEach { faction ->
                            FactionChoiceCard(
                                faction = faction,
                                isSelected = faction == selectedFaction,
                                onClick = { selectedFaction = faction },
                                modifier = Modifier
                                    .widthIn(max = 560.dp)
                                    .fillMaxWidth()
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                color = TrenchBlack.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, BrassMuted.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            FactionFlagBadge(
                                faction = selectedFaction,
                                modifier = Modifier.width(34.dp).height(22.dp)
                            )
                            Column {
                                Text(
                                    text = "ВЫБРАНО: ${selectedFaction.shortRu}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BrassGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Противник по умолчанию: ${selectedFaction.defaultOpponent().shortRu}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AshGrey
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Ww1CommandButton(
                        text = "ВСТУПИТЬ В БОЙ ЗА ${selectedFaction.shortRu}",
                        icon = Icons.Filled.PlayArrow,
                        isPrimary = true,
                        onClick = { onConfirmFaction(selectedFaction) },
                        testTag = "faction_confirm_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun FactionChoiceCard(
    faction: Faction,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(faction.accentColorHex)
    val defaultHero = GameCatalog.heroById(faction.defaultHeroId)
    val isNewGreece = faction == Faction.GREECE

    Surface(
        color = if (isSelected) SlatePanel else GunmetalDark.copy(alpha = 0.88f),
        border = BorderStroke(
            width = if (isSelected) 2.5.dp else 1.dp,
            color = if (isSelected) BrassGold else SlateBorder
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
            .testTag("faction_card_${faction.id}")
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .border(1.dp, BrassMuted.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                ) {
                    FactionFlagBadge(
                        faction = faction,
                        modifier = Modifier
                            .width(84.dp)
                            .height(54.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (isNewGreece) {
                        Text(
                            text = "НОВОЕ",
                            style = MaterialTheme.typography.labelSmall,
                            color = TrenchBlack,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .background(BrassGold, RoundedCornerShape(3.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (isSelected) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .background(TacticalGreen.copy(alpha = 0.25f), RoundedCornerShape(3.dp))
                                .border(1.dp, TacticalGreen, RoundedCornerShape(3.dp))
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Выбрано",
                                tint = TacticalGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Text("ВЫБРАНО", style = MaterialTheme.typography.labelSmall, color = ParchmentIvory)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = faction.titleRu,
                style = MaterialTheme.typography.titleLarge,
                color = if (isSelected) BrassGold else ParchmentIvory,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = faction.subtitleRu,
                style = MaterialTheme.typography.labelSmall,
                color = HorizonBlue
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = faction.descriptionRu,
                style = MaterialTheme.typography.bodyMedium,
                color = ParchmentIvory.copy(alpha = 0.86f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                color = TrenchBlack.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.MilitaryTech,
                        contentDescription = null,
                        tint = BrassGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "Лидер: ${defaultHero.nameRu}",
                            style = MaterialTheme.typography.labelLarge,
                            color = ParchmentIvory,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = defaultHero.bonusRu,
                            style = MaterialTheme.typography.labelSmall,
                            color = BrassGold
                        )
                    }
                }
            }
        }
    }
}
