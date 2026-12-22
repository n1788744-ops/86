package com.example.game.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.game.audio.MusicMode
import com.example.game.audio.SfxType
import com.example.game.audio.Ww1AudioEngine
import com.example.game.data.GamePreferencesRepository
import com.example.game.data.PlayerProfileState
import com.example.game.engine.BattleOutcome
import com.example.game.engine.BattleSimulation
import com.example.game.engine.HudSnapshot
import com.example.game.model.CampaignChapter
import com.example.game.model.Faction
import com.example.game.model.GameCatalog
import com.example.game.model.GameScreen
import com.example.game.model.HistoricalCharacter
import com.example.game.model.ShopConsumable
import com.example.game.model.SoldierClass
import com.example.game.model.UniformStyle
import com.example.game.model.WeaponSpec
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = GamePreferencesRepository(application)
    val audio = Ww1AudioEngine()

    val profile: StateFlow<PlayerProfileState> = repo.profileFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = PlayerProfileState()
        )

    private val _currentScreen = MutableStateFlow(GameScreen.MAIN_MENU)
    val currentScreen: StateFlow<GameScreen> = _currentScreen.asStateFlow()

    private val _selectedChapter = MutableStateFlow(GameCatalog.chapters.last()) // Default to new Izmir chapter!
    val selectedChapter: StateFlow<CampaignChapter> = _selectedChapter.asStateFlow()

    private val _hudSnapshot = MutableStateFlow(HudSnapshot())
    val hudSnapshot: StateFlow<HudSnapshot> = _hudSnapshot.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _activeSimulation = MutableStateFlow<BattleSimulation?>(null)
    val activeSimulation: StateFlow<BattleSimulation?> = _activeSimulation.asStateFlow()

    private val _shopNotice = MutableStateFlow<String?>(null)
    val shopNotice: StateFlow<String?> = _shopNotice.asStateFlow()

    private var rewardRecordedForCurrentBattle = false
    private var checkedFirstLaunch = false

    init {
        audio.start()
        viewModelScope.launch {
            val initial = repo.profileFlow.first()
            if (!checkedFirstLaunch) {
                checkedFirstLaunch = true
                if (!initial.hasSelectedFaction) {
                    _currentScreen.value = GameScreen.FACTION_SELECT
                }
            }
            profile.collect { state ->
                audio.musicVolume = state.musicVolume
                audio.sfxVolume = state.sfxVolume
                _activeSimulation.value?.let { sim ->
                    sim.lookSensitivity = state.lookSensitivity
                    sim.aimAssistEnabled = state.aimAssistEnabled
                    sim.invertY = state.invertY
                    sim.bloodEffectsEnabled = state.bloodEffectsEnabled
                }
            }
        }
    }

    fun onAppResume() {
        audio.resume()
    }

    fun onAppPause() {
        audio.pause()
        if (_currentScreen.value == GameScreen.BATTLE && _hudSnapshot.value.outcome == BattleOutcome.PLAYING) {
            _isPaused.value = true
        }
    }

    fun navigateTo(screen: GameScreen) {
        audio.playSfx(SfxType.UI_CLICK)
        _shopNotice.value = null
        _currentScreen.value = screen
        audio.musicMode = when (screen) {
            GameScreen.BATTLE -> MusicMode.COMBAT
            else -> MusicMode.MENU
        }
    }

    fun chooseFaction(faction: Faction) {
        audio.playSfx(SfxType.WHISTLE)
        viewModelScope.launch {
            repo.selectFaction(faction)
            _currentScreen.value = GameScreen.MAIN_MENU
        }
    }

    fun selectHero(hero: HistoricalCharacter) {
        audio.playSfx(SfxType.UI_CLICK)
        viewModelScope.launch {
            repo.selectHero(hero.id)
        }
    }

    fun selectChapter(chapter: CampaignChapter) {
        audio.playSfx(SfxType.UI_CLICK)
        _selectedChapter.value = chapter
    }

    fun saveLoadout(
        soldierClass: SoldierClass,
        weapon: WeaponSpec,
        uniform: UniformStyle,
        perkId: String
    ) {
        audio.playSfx(SfxType.UI_CLICK)
        viewModelScope.launch {
            repo.saveLoadout(soldierClass.id, weapon.id, uniform.id, perkId)
        }
    }

    fun updateSettings(
        musicVolume: Float,
        sfxVolume: Float,
        lookSensitivity: Float,
        aimAssist: Boolean,
        invertY: Boolean,
        bloodEffects: Boolean
    ) {
        audio.musicVolume = musicVolume
        audio.sfxVolume = sfxVolume
        viewModelScope.launch {
            repo.updateSettings(musicVolume, sfxVolume, lookSensitivity, aimAssist, invertY, bloodEffects)
        }
    }

    fun buyWeapon(weapon: WeaponSpec) {
        viewModelScope.launch {
            val ok = repo.purchaseUnlockable(weapon.id, weapon.priceStars)
            if (ok) {
                audio.playSfx(SfxType.RELOAD)
                _shopNotice.value = "Куплено: ${weapon.nameRu}"
            } else {
                audio.playSfx(SfxType.UI_CLICK)
                _shopNotice.value = "Недостаточно звёзд ★"
            }
        }
    }

    fun equipWeaponFromShop(weapon: WeaponSpec) {
        audio.playSfx(SfxType.UI_CLICK)
        val prof = profile.value
        val matchingClass = SoldierClass.entries.find {
            it.defaultWeaponId == weapon.id || it.altWeaponId == weapon.id || it.extraWeaponIds.contains(weapon.id)
        } ?: SoldierClass.entries.find { it.id == prof.selectedClassId } ?: SoldierClass.RIFLEMAN
        viewModelScope.launch {
            repo.saveLoadout(matchingClass.id, weapon.id, prof.selectedUniformId, prof.selectedPerkId)
            _shopNotice.value = "Экипировано: ${weapon.nameRu} (${matchingClass.titleRu})"
        }
    }

    fun buyUniform(uniform: UniformStyle) {
        viewModelScope.launch {
            val ok = repo.purchaseUnlockable(uniform.id, uniform.priceStars)
            if (ok) {
                audio.playSfx(SfxType.RELOAD)
                val prof = profile.value
                repo.saveLoadout(prof.selectedClassId, prof.selectedWeaponId, uniform.id, prof.selectedPerkId)
                _shopNotice.value = "Куплено и надето: ${uniform.titleRu}"
            } else {
                audio.playSfx(SfxType.UI_CLICK)
                _shopNotice.value = "Недостаточно звёзд ★"
            }
        }
    }

    fun equipUniformFromShop(uniform: UniformStyle) {
        audio.playSfx(SfxType.UI_CLICK)
        val prof = profile.value
        viewModelScope.launch {
            repo.saveLoadout(prof.selectedClassId, prof.selectedWeaponId, uniform.id, prof.selectedPerkId)
            _shopNotice.value = "Надето: ${uniform.titleRu}"
        }
    }

    fun buyConsumable(item: ShopConsumable) {
        viewModelScope.launch {
            val ok = repo.purchaseConsumable(item)
            if (ok) {
                audio.playSfx(SfxType.RELOAD)
                _shopNotice.value = "Добавлено в снаряжение: ${item.titleRu}"
            } else {
                audio.playSfx(SfxType.UI_CLICK)
                _shopNotice.value = "Недостаточно звёзд ★"
            }
        }
    }

    fun startBattle(chapter: CampaignChapter = _selectedChapter.value) {
        audio.playSfx(SfxType.WHISTLE)
        _selectedChapter.value = chapter
        val prof = profile.value
        val faction = prof.activeFaction
        val hero = GameCatalog.heroById(prof.selectedHeroId)
        val sClass = SoldierClass.entries.find { it.id == prof.selectedClassId } ?: SoldierClass.RIFLEMAN
        val weapon = GameCatalog.weapons[prof.selectedWeaponId]
            ?.takeIf { prof.unlockedItemIds.contains(it.id) }
            ?: GameCatalog.weapons[sClass.defaultWeaponId]!!
        val uniform = UniformStyle.entries.find { it.id == prof.selectedUniformId }
            ?.takeIf { prof.unlockedItemIds.contains(it.id) }
            ?: UniformStyle.entries.find { it.id == faction.defaultUniformId }
            ?: sClass.defaultUniform

        viewModelScope.launch {
            val (usedArmor, usedOrdnance) = repo.consumePreBattleBuffs()
            val sim = BattleSimulation(
                chapter = chapter,
                soldierClass = sClass,
                weapon = weapon,
                uniform = uniform,
                perkId = prof.selectedPerkId,
                playerFaction = faction,
                activeHero = hero,
                initialMedkits = prof.medkitCount,
                armorBonusHp = if (usedArmor) 40 else 0,
                extraOrdnance = usedOrdnance,
                bloodEffectsEnabled = prof.bloodEffectsEnabled,
                onMedkitConsumed = { remaining ->
                    viewModelScope.launch {
                        repo.setMedkitCount(remaining)
                    }
                },
                audio = audio
            ).apply {
                lookSensitivity = prof.lookSensitivity
                aimAssistEnabled = prof.aimAssistEnabled
                invertY = prof.invertY
            }

            rewardRecordedForCurrentBattle = false
            _isPaused.value = false
            _activeSimulation.value = sim
            _hudSnapshot.value = sim.snapshot()
            _currentScreen.value = GameScreen.BATTLE
            audio.musicMode = MusicMode.COMBAT
        }
    }

    fun togglePause() {
        audio.playSfx(SfxType.UI_CLICK)
        _isPaused.value = !_isPaused.value
    }

    fun exitBattleToMenu(target: GameScreen = GameScreen.MAIN_MENU) {
        audio.playSfx(SfxType.UI_CLICK)
        _isPaused.value = false
        _activeSimulation.value = null
        _currentScreen.value = target
        audio.musicMode = MusicMode.MENU
    }

    fun onHudSnapshotFromRenderer(snapshot: HudSnapshot) {
        _hudSnapshot.value = snapshot
        if (snapshot.outcome != BattleOutcome.PLAYING && !rewardRecordedForCurrentBattle) {
            rewardRecordedForCurrentBattle = true
            if (snapshot.outcome == BattleOutcome.VICTORY) {
                audio.musicMode = MusicMode.VICTORY
            }
            val wonIndex = if (snapshot.outcome == BattleOutcome.VICTORY) _selectedChapter.value.index else null
            viewModelScope.launch {
                repo.recordBattleReward(
                    earnedXp = snapshot.earnedXp,
                    earnedStars = snapshot.earnedStars,
                    prisonersCaptured = snapshot.prisonersCaptured,
                    chapterCompletedIndex = wonIndex
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        audio.stop()
    }
}
