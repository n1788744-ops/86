package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.data.PlayerProfileState
import com.example.game.model.Faction
import com.example.game.model.GameCatalog
import com.example.game.model.SoldierClass
import com.example.game.model.UniformStyle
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
fun MainMenuScreen(
    profile: PlayerProfileState,
    onOpenFactionSelect: () -> Unit,
    onOpenCampaign: () -> Unit,
    onOpenIzmirBattle: () -> Unit,
    onOpenClasses: () -> Unit,
    onOpenHeroes: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val faction = profile.activeFaction
    val activeHero = GameCatalog.heroById(profile.selectedHeroId)
    val activeClass = SoldierClass.entries.find { it.id == profile.selectedClassId } ?: SoldierClass.RIFLEMAN
    val activeWeapon = GameCatalog.weapons[profile.selectedWeaponId]?.nameRu ?: "SMLE Mk III"
    val activeUniform = UniformStyle.entries.find { it.id == profile.selectedUniformId } ?: activeClass.defaultUniform
    val totalArmorHp = activeClass.maxHealth + activeUniform.armorHpBonus

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        TrenchBlack.copy(alpha = 0.78f),
                        Color(faction.accentColorHex).copy(alpha = 0.16f),
                        TrenchBlack.copy(alpha = 0.90f)
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            RankHeaderBar(
                title = faction.armyHeaderRu,
                profile = profile
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .align(Alignment.Start),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 3-Nation War Room Banner
                Surface(
                    color = GunmetalDark.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, BrassMuted.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FactionFlagBadge(Faction.TURKEY, Modifier.width(24.dp).height(16.dp))
                            FactionFlagBadge(Faction.GREAT_BRITAIN, Modifier.width(24.dp).height(16.dp))
                            FactionFlagBadge(Faction.GREECE, Modifier.width(24.dp).height(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "ТУРЦИЯ • БРИТАНИЯ • ГРЕЦИЯ",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrassGold,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(SlatePanel)
                                .border(1.dp, BrassGold.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                                .testTag("menu_switch_faction_button")
                                .clickable(onClick = onOpenFactionSelect)
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.SwapHoriz, contentDescription = "Сменить сторону", tint = BrassGold, modifier = Modifier.size(16.dp))
                            Text("СТОРОНА", style = MaterialTheme.typography.labelSmall, color = ParchmentIvory, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Title Block
                Column {
                    Text(
                        text = "ФРОНТ ЧЕСТИ: 1916–1922",
                        style = MaterialTheme.typography.displayLarge,
                        color = ParchmentIvory
                    )
                    Text(
                        text = "Галлиполи, Газа, Цитадель Мегиддо и новый город Измир. Стрельба из полевых пушек, бронедоспехи, полководцы и захват пленных с белым флагом.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ParchmentIvory.copy(alpha = 0.88f)
                    )
                }

                // Active Commander & Loadout War-Room Card
                Surface(
                    color = GunmetalDark.copy(alpha = 0.90f),
                    border = BorderStroke(1.5.dp, Color(faction.accentColorHex).copy(alpha = 0.75f)),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                FactionFlagBadge(
                                    faction = faction,
                                    modifier = Modifier.width(42.dp).height(28.dp)
                                )
                                Column {
                                    Text(
                                        text = "${faction.shortRu} • ${activeHero.nameRu}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = BrassGold,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = activeHero.bonusRu,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = HorizonBlue,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MenuStatPill(
                                label = "КЛАСС",
                                value = activeClass.titleRu,
                                modifier = Modifier.weight(1f)
                            )
                            MenuStatPill(
                                label = "ОЗ / БРОНЯ",
                                value = "$totalArmorHp",
                                modifier = Modifier.weight(0.75f)
                            )
                            MenuStatPill(
                                label = "ПЛЕННЫЕ",
                                value = "${profile.prisonersCapturedTotal}",
                                accent = TacticalGreen,
                                modifier = Modifier.weight(0.75f)
                            )
                            MenuStatPill(
                                label = "ГЛАВЫ",
                                value = "${profile.completedChaptersCount}/${GameCatalog.chapters.size}",
                                modifier = Modifier.weight(0.7f)
                            )
                        }

                        Text(
                            text = "Оружие: $activeWeapon • Форма: ${activeUniform.titleRu}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AshGrey,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Primary Actions
                Ww1CommandButton(
                    text = "ИЗМИР: НАБЕРЕЖНАЯ КОРДОН (В БОЙ)",
                    icon = Icons.Filled.LocationCity,
                    isPrimary = true,
                    onClick = onOpenIzmirBattle,
                    testTag = "menu_izmir_battle_button",
                    modifier = Modifier.fillMaxWidth()
                )

                Ww1CommandButton(
                    text = "СЮЖЕТНАЯ КАМПАНИЯ (${GameCatalog.chapters.size} ГЛАВ)",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    isPrimary = false,
                    onClick = onOpenCampaign,
                    testTag = "menu_campaign_button",
                    modifier = Modifier.fillMaxWidth()
                )

                // Organized 2x2 Tactical Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Ww1CommandButton(
                        text = "КЛАССЫ И БРОНЯ",
                        icon = Icons.Filled.Shield,
                        onClick = onOpenClasses,
                        testTag = "menu_classes_button",
                        modifier = Modifier.weight(1f)
                    )
                    Ww1CommandButton(
                        text = "ПОЛКОВОДЦЫ",
                        icon = Icons.Filled.MilitaryTech,
                        onClick = onOpenHeroes,
                        testTag = "menu_heroes_button",
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Ww1CommandButton(
                        text = "МАГАЗИН",
                        icon = Icons.Filled.ShoppingCart,
                        onClick = onOpenShop,
                        testTag = "menu_shop_button",
                        modifier = Modifier.weight(1f)
                    )
                    Ww1CommandButton(
                        text = "НАСТРОЙКИ",
                        icon = Icons.Filled.Settings,
                        onClick = onOpenSettings,
                        testTag = "menu_settings_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.Flag, contentDescription = null, tint = BrassMuted, modifier = Modifier.size(14.dp))
                Text(
                    text = "3 державы • 16 моделей оружия • Полевые пушки • Белый флаг и пленные",
                    style = MaterialTheme.typography.labelSmall,
                    color = AshGrey.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun MenuStatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: Color = BrassGold
) {
    Column(
        modifier = modifier
            .background(TrenchBlack.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
            .border(1.dp, SlateBorder, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = AshGrey,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = accent,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
