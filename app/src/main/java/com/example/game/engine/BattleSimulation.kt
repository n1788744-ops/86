package com.example.game.engine

import com.example.game.audio.SfxType
import com.example.game.audio.Ww1AudioEngine
import com.example.game.model.CampaignChapter
import com.example.game.model.Faction
import com.example.game.model.GameCatalog
import com.example.game.model.HeroBonusKind
import com.example.game.model.HistoricalCharacter
import com.example.game.model.SoldierClass
import com.example.game.model.TheatreBiome
import com.example.game.model.UniformStyle
import com.example.game.model.WeaponSpec
import com.example.game.model.WeaponType
import com.example.game.render3d.BattlefieldSceneBuilder
import com.example.game.render3d.BoxCollider2D
import com.example.game.render3d.CannonSpot
import com.example.game.render3d.Math3D
import com.example.game.render3d.SectorFlagSpot
import com.example.game.render3d.Vec3
import kotlin.math.atan2
import kotlin.math.sqrt
import kotlin.random.Random

data class SoldierEntity(
    val id: Int,
    val isAlly: Boolean,
    var x: Float,
    var y: Float,
    var z: Float,
    var yawDeg: Float,
    var targetX: Float,
    var targetZ: Float,
    var hp: Float,
    val maxHp: Float,
    var stridePhase: Float = 0f,
    var isMoving: Boolean = false,
    var isCrouching: Boolean = false,
    var isDead: Boolean = false,
    var deathTimer: Float = 0f,
    var fireCooldown: Float = 1.2f,
    var muzzleFlashTimer: Float = 0f,
    var isCommander: Boolean = false,
    val displayNameRu: String = "",
    var isSurrendering: Boolean = false,
    var surrenderTimer: Float = 0f
)

data class CannonState(
    val spot: CannonSpot,
    var yawDeg: Float = spot.yawDeg,
    var cooldown: Float = 0f,
    var recoilOffset: Float = 0f,
    var muzzleFlashTimer: Float = 0f,
    var shellsRemaining: Int = 10
)

data class TracerVfx(
    var x: Float,
    var y: Float,
    var z: Float,
    val vx: Float,
    val vy: Float,
    val vz: Float,
    var life: Float,
    val isEnemy: Boolean,
    val isShell: Boolean = false
)

data class BurstVfx(
    var x: Float,
    var y: Float,
    var z: Float,
    var vx: Float,
    var vy: Float,
    var vz: Float,
    var size: Float,
    var life: Float,
    val maxLife: Float,
    val r: Float,
    val g: Float,
    val b: Float,
    val gravity: Float = 1.4f
)

data class BloodDecal(
    val x: Float,
    val y: Float,
    val z: Float,
    val yawDeg: Float,
    val scale: Float
)

data class SectorState(
    val spot: SectorFlagSpot,
    var captureProgress: Float = 0f,
    var isCaptured: Boolean = false
)

enum class BattleOutcome {
    PLAYING,
    VICTORY,
    DEFEAT
}

data class HudSnapshot(
    val chapterTitle: String = "",
    val objectiveText: String = "",
    val playerFaction: Faction = Faction.TURKEY,
    val enemyFaction: Faction = Faction.GREECE,
    val heroNameRu: String = "",
    val health: Int = 100,
    val maxHealth: Int = 100,
    val ammoInMag: Int = 8,
    val reserveAmmo: Int = 48,
    val isReloading: Boolean = false,
    val reloadProgress: Float = 0f,
    val isAds: Boolean = false,
    val isScoped: Boolean = false,
    val isCrouching: Boolean = false,
    val kills: Int = 0,
    val targetKills: Int = 12,
    val prisonersCaptured: Int = 0,
    val surrenderingEnemiesCount: Int = 0,
    val canCapturePrisoner: Boolean = false,
    val surrenderTargetNameRu: String = "",
    val canFireCannon: Boolean = false,
    val cannonReady: Boolean = false,
    val cannonCooldownSec: Int = 0,
    val cannonShells: Int = 0,
    val sectorsCaptured: Int = 0,
    val totalSectors: Int = 2,
    val activeSectorName: String? = null,
    val activeSectorProgress: Float = 0f,
    val activeSectorOwnedByPlayer: Boolean = false,
    val hitMarkerAlpha: Float = 0f,
    val killMarker: Boolean = false,
    val damageFlashAlpha: Float = 0f,
    val bloodSplatterAlpha: Float = 0f,
    val specialReadyRatio: Float = 1f,
    val specialNameRu: String = "ГРАНАТА",
    val medkitsRemaining: Int = 0,
    val whistleActive: Boolean = false,
    val battleFeedText: String = "",
    val outcome: BattleOutcome = BattleOutcome.PLAYING,
    val elapsedSec: Int = 0,
    val earnedXp: Int = 0,
    val earnedStars: Int = 0
)

class BattleSimulation(
    val chapter: CampaignChapter,
    val soldierClass: SoldierClass,
    val weapon: WeaponSpec,
    val uniform: UniformStyle,
    val perkId: String,
    val playerFaction: Faction = Faction.TURKEY,
    val activeHero: HistoricalCharacter = GameCatalog.heroById(playerFaction.defaultHeroId),
    initialMedkits: Int = 0,
    armorBonusHp: Int = 0,
    extraOrdnance: Boolean = false,
    var bloodEffectsEnabled: Boolean = true,
    private val onMedkitConsumed: ((Int) -> Unit)? = null,
    private val audio: Ww1AudioEngine
) {
    val enemyFaction: Faction = playerFaction.defaultOpponent()
    private val enemyHero: HistoricalCharacter = GameCatalog.heroesForFaction(enemyFaction).first()
    private val rng = Random(System.currentTimeMillis())

    private val colliders: List<BoxCollider2D>

    var playerX = 0f
    var playerY = 0f
    var playerZ = 18.2f
    var playerYaw = 0f
    var playerPitch = -3f

    private val heroBonusHp = if (activeHero.bonusKind == HeroBonusKind.HEALTH_REGEN) 25 else if (activeHero.bonusKind == HeroBonusKind.FAST_RELOAD) 15 else 0
    var maxHealth = (soldierClass.maxHealth + uniform.armorHpBonus + armorBonusHp + heroBonusHp).toFloat()
    var health = maxHealth

    var ammoInMag = weapon.magazineSize
    var reserveAmmo = if (extraOrdnance) (weapon.reserveAmmo * 1.6f).toInt() else weapon.reserveAmmo
    var isReloading = false
    var reloadTimer = 0f
    var fireCooldown = 0f
    var boltAnimTimer = 0f
    private var boltClickPlayed = false
    var recoilOffset = 0f
    var weaponBobPhase = 0f
    var muzzleFlashTimer = 0f

    var isCrouching = false
    var isAds = false
    var isFiringHeld = false
    var moveInputX = 0f
    var moveInputY = 0f

    var specialCooldownRemaining = 0f
    var medkitsRemaining = initialMedkits
    var whistleTimer = 0f
    var hitMarkerTimer = 0f
    var killMarkerFlag = false
    var damageFlashTimer = 0f
    var bloodSplatterAlpha = 0f
    var cameraShake = 0f
    var smokeTimer = 0f
    private var regenCooldown = 0f

    var kills = 0
    var prisonersCaptured = 0
    var elapsedTime = 0f
    var outcome = BattleOutcome.PLAYING
    private var battleFeed = chapter.objectiveTitleRu
    private var feedTimer = 6f
    private var artilleryTimer = 6.5f
    private var shipSmokeTimer = 0f
    private var nextEntityId = 1
    private var enemyRespawnTimer = 1.5f
    private var enemyCommanderSpawned = false

    var lookSensitivity = 1.0f
    var aimAssistEnabled = true
    var invertY = false

    val soldiers = mutableListOf<SoldierEntity>()
    val cannons = mutableListOf<CannonState>()
    val tracers = mutableListOf<TracerVfx>()
    val particles = mutableListOf<BurstVfx>()
    val bloodDecals = mutableListOf<BloodDecal>()
    val sectors = mutableListOf<SectorState>()

    init {
        val builtMeta = BattlefieldSceneBuilder.buildMetadata(chapter.theatre, chapter.sectorsToCapture)
        colliders = builtMeta.colliders

        builtMeta.sectors.forEach { spot ->
            sectors.add(SectorState(spot))
        }
        builtMeta.cannons.forEach { c ->
            cannons.add(
                CannonState(
                    spot = c,
                    yawDeg = c.yawDeg,
                    shellsRemaining = if (extraOrdnance) 16 else 10
                )
            )
        }

        playerY = Math3D.terrainHeightAt(playerX, playerZ, chapter.theatre)

        // Spawn 4 allied squadmates; squadmate 0 is your selected Historical Commander!
        for (i in 0 until 4) {
            val sx = -7.5f + i * 5f
            val sz = 18.0f + (i % 2) * 1.1f
            val resolved = resolveColliders(sx, sz, 0.55f)
            val isCmd = (i == 0)
            soldiers.add(
                SoldierEntity(
                    id = nextEntityId++,
                    isAlly = true,
                    x = resolved.first,
                    y = Math3D.terrainHeightAt(resolved.first, resolved.second, chapter.theatre),
                    z = resolved.second,
                    yawDeg = 180f,
                    targetX = resolved.first,
                    targetZ = 10f,
                    hp = if (isCmd) 190f else 125f,
                    maxHp = if (isCmd) 190f else 125f,
                    isCommander = isCmd,
                    displayNameRu = if (isCmd) activeHero.nameRu else ""
                )
            )
        }

        // Spawn initial enemy defenders (including enemy historical commander!)
        for (i in 0 until 7) {
            spawnEnemy(initialWave = true, idx = i)
        }
    }

    private fun resolveColliders(px: Float, pz: Float, radius: Float): Pair<Float, Float> {
        var rx = px.coerceIn(-28f, 28f)
        var rz = pz.coerceIn(-44f, 23f)
        for (box in colliders) {
            val res = box.pushOut(rx, rz, radius)
            rx = res.first
            rz = res.second
        }
        return rx to rz
    }

    private fun spawnEnemy(initialWave: Boolean = false, idx: Int = 0) {
        val isCity = chapter.theatre == TheatreBiome.GAZA_CITY ||
            chapter.theatre == TheatreBiome.JERUSALEM_CITADEL ||
            chapter.theatre == TheatreBiome.IZMIR_CITY
        val sx = if (isCity) {
            when (idx % 3) {
                0 -> (rng.nextFloat() * 10f) - 5f
                1 -> -17f + (rng.nextFloat() * 3f - 1.5f)
                else -> 17f + (rng.nextFloat() * 3f - 1.5f)
            }
        } else {
            (rng.nextFloat() * 32f) - 16f
        }
        val sz = if (initialWave) {
            if (idx < 3) -2f - rng.nextFloat() * 7f else -19f - rng.nextFloat() * 10f
        } else {
            -22f - rng.nextFloat() * 16f
        }
        val pos = resolveColliders(sx, sz, 0.6f)
        val spawnAsCommander = !enemyCommanderSpawned && (idx == 4 || !initialWave)
        if (spawnAsCommander) enemyCommanderSpawned = true
        val baseHp = if (spawnAsCommander) 185f else if (chapter.index >= 2) 108f else 92f

        soldiers.add(
            SoldierEntity(
                id = nextEntityId++,
                isAlly = false,
                x = pos.first,
                y = Math3D.terrainHeightAt(pos.first, pos.second, chapter.theatre),
                z = pos.second,
                yawDeg = 0f,
                targetX = (pos.first + rng.nextFloat() * 7f - 3.5f).coerceIn(-20f, 20f),
                targetZ = (pos.second + 6f).coerceAtMost(8f),
                hp = baseHp,
                maxHp = baseHp,
                fireCooldown = 1.0f + rng.nextFloat() * 1.5f,
                isCommander = spawnAsCommander,
                displayNameRu = if (spawnAsCommander) enemyHero.nameRu else ""
            )
        )
    }

    fun eyePosition(): Vec3 {
        val eyeHeight = if (isCrouching) 1.12f else 1.62f
        val shakeX = if (cameraShake > 0f) (rng.nextFloat() - 0.5f) * cameraShake * 0.16f else 0f
        val shakeY = if (cameraShake > 0f) (rng.nextFloat() - 0.5f) * cameraShake * 0.16f else 0f
        return Vec3(playerX + shakeX, playerY + eyeHeight + shakeY, playerZ)
    }

    fun applyLookDelta(dxPx: Float, dyPx: Float) {
        val sens = 0.16f * lookSensitivity * (if (isAds) 0.55f else 1f)
        playerYaw = (playerYaw + dxPx * sens) % 360f
        val ySign = if (invertY) 1f else -1f
        playerPitch = (playerPitch + dyPx * sens * ySign).coerceIn(-68f, 68f)
    }

    fun triggerSingleShot() {
        if (outcome != BattleOutcome.PLAYING) return
        if (fireCooldown <= 0f && !isReloading) {
            firePlayerWeapon()
        }
    }

    fun useMedkit() {
        if (outcome != BattleOutcome.PLAYING) return
        if (medkitsRemaining <= 0 || health >= maxHealth) return
        medkitsRemaining -= 1
        health = (health + 45f).coerceAtMost(maxHealth)
        bloodSplatterAlpha = (bloodSplatterAlpha - 0.6f).coerceAtLeast(0f)
        audio.playSfx(SfxType.RELOAD)
        battleFeed = "ПОЛЕВОЙ БИНТ ПРИМЕНЁН (+45 ОЗ)"
        feedTimer = 2.8f
        onMedkitConsumed?.invoke(medkitsRemaining)
    }

    private fun nearestCannon(maxDist: Float = 5.0f): CannonState? {
        var best: CannonState? = null
        var bestD = maxDist
        for (c in cannons) {
            val d = sqrt((playerX - c.spot.x) * (playerX - c.spot.x) + (playerZ - c.spot.z) * (playerZ - c.spot.z))
            if (d < bestD) {
                bestD = d
                best = c
            }
        }
        return best
    }

    fun fireNearestCannon(): Boolean {
        if (outcome != BattleOutcome.PLAYING) return false
        val cannon = nearestCannon() ?: return false
        if (cannon.cooldown > 0f || cannon.shellsRemaining <= 0) return false

        cannon.shellsRemaining -= 1
        val reloadMult = if (activeHero.bonusKind == HeroBonusKind.CANNON_POWER) 0.72f else 1.0f
        cannon.cooldown = 4.0f * reloadMult
        cannon.recoilOffset = 0.72f
        cannon.muzzleFlashTimer = 0.16f
        cannon.yawDeg = playerYaw

        val aim = Math3D.forwardFromYawPitch(playerYaw, playerPitch.coerceIn(-12f, 22f))
        val targetX = (cannon.spot.x + aim.x * 22f).coerceIn(-26f, 26f)
        val targetZ = (cannon.spot.z + aim.z * 22f).coerceIn(-42f, 18f)
        val targetY = Math3D.terrainHeightAt(targetX, targetZ, chapter.theatre)

        // Glowing shell tracer beam from cannon muzzle
        val rad = Math3D.degToRad(cannon.yawDeg)
        val muzzleX = cannon.spot.x - Math.sin(rad.toDouble()).toFloat() * 2.2f
        val muzzleZ = cannon.spot.z - Math.cos(rad.toDouble()).toFloat() * 2.2f
        tracers.add(
            TracerVfx(
                x = muzzleX, y = cannon.spot.y + 0.96f, z = muzzleZ,
                vx = aim.x * 58f, vy = aim.y * 58f + 1.5f, vz = aim.z * 58f,
                life = 0.45f,
                isEnemy = false,
                isShell = true
            )
        )
        spawnSmokeCluster(muzzleX, cannon.spot.y + 1.0f, muzzleZ, 8)
        cameraShake = 1.0f
        audio.playSfx(SfxType.ARTILLERY_BOOM)

        val powerMult = if (activeHero.bonusKind == HeroBonusKind.CANNON_POWER) 1.25f else 1.0f
        detonateExplosion(targetX, targetY, targetZ, radius = 9.0f, maxDmg = 185f * powerMult, isPlayer = true, causeSurrender = true)

        battleFeed = "ВЫСТРЕЛ ИЗ ПУШКИ! Снарядов осталось: ${cannon.shellsRemaining}"
        feedTimer = 3.2f
        return true
    }

    private fun nearestSurrenderingEnemy(maxDist: Float = 5.8f): SoldierEntity? {
        var best: SoldierEntity? = null
        var bestD = maxDist
        for (s in soldiers) {
            if (s.isAlly || s.isDead || !s.isSurrendering) continue
            val d = sqrt((playerX - s.x) * (playerX - s.x) + (playerZ - s.z) * (playerZ - s.z))
            if (d < bestD) {
                bestD = d
                best = s
            }
        }
        return best
    }

    fun captureNearestPrisoner(): Boolean {
        if (outcome != BattleOutcome.PLAYING) return false
        val target = nearestSurrenderingEnemy() ?: return false

        target.isDead = true
        target.isSurrendering = false
        target.deathTimer = 10f // Hide captured prisoner cleanly
        prisonersCaptured += 1
        kills += 1
        audio.playSfx(SfxType.WHISTLE)

        val bonusStars = if (activeHero.bonusKind == HeroBonusKind.PRISONER_REWARD) 58 else 40
        battleFeed = if (target.isCommander) {
            "КОМАНДИР ${target.displayNameRu} ВЗЯТ В ПЛЕН! (+${bonusStars * 2} ★)"
        } else {
            "ПЛЕННЫЙ ВЗЯТ! БЕЛЫЙ ФЛАГ ПРИНЯТ (+$bonusStars ★)"
        }
        feedTimer = 4.0f
        return true
    }

    fun startReload() {
        if (outcome != BattleOutcome.PLAYING || isReloading) return
        if (ammoInMag >= weapon.magazineSize || reserveAmmo <= 0) return
        isReloading = true
        val fastPerk = if (perkId == "fast_bolt") 0.8f else 1.0f
        val heroReload = if (activeHero.bonusKind == HeroBonusKind.FAST_RELOAD) 0.8f else 1.0f
        reloadTimer = weapon.reloadDurationSec * fastPerk * heroReload
        isAds = false
        audio.playSfx(SfxType.RELOAD)
    }

    fun triggerSpecialAbility() {
        if (outcome != BattleOutcome.PLAYING || specialCooldownRemaining > 0f) return
        specialCooldownRemaining = soldierClass.specialCooldownSec

        when (soldierClass) {
            SoldierClass.OFFICER -> {
                audio.playSfx(SfxType.WHISTLE)
                whistleTimer = 6.0f
                val aim = Math3D.forwardFromYawPitch(playerYaw, playerPitch)
                val targetX = (playerX + aim.x * 20f).coerceIn(-25f, 25f)
                val targetZ = (playerZ + aim.z * 20f).coerceIn(-40f, 20f)
                triggerArtilleryStrikeAt(targetX, targetZ, isPlayerCall = true)
                battleFeed = "АРТОБСТРЕЛ НАВЕДЁН! В АТАКУ!"
                feedTimer = 4f
            }
            SoldierClass.ENGINEER -> {
                health = (health + 45f).coerceAtMost(maxHealth)
                bloodSplatterAlpha = 0f
                reserveAmmo += weapon.magazineSize * 2
                audio.playSfx(SfxType.RELOAD)
                battleFeed = "ПОЛЕВОЙ КОМПЛЕКТ: +45 ОЗ И БОЕПРИПАСЫ"
                feedTimer = 3.5f
            }
            SoldierClass.SNIPER -> {
                smokeTimer = 6.5f
                health = (health + 25f).coerceAtMost(maxHealth)
                val p = eyePosition()
                spawnSmokeCluster(p.x, playerY + 0.8f, p.z - 4f, 12)
                audio.playSfx(SfxType.GRENADE_BLAST)
                battleFeed = "ДЫМОВАЯ ЗАВЕСА ПОСТАВЛЕНА"
                feedTimer = 3.5f
            }
            else -> {
                val aim = Math3D.forwardFromYawPitch(playerYaw, playerPitch)
                val gx = (playerX + aim.x * 13f).coerceIn(-28f, 28f)
                val gz = (playerZ + aim.z * 13f).coerceIn(-42f, 24f)
                detonateExplosion(gx, Math3D.terrainHeightAt(gx, gz, chapter.theatre), gz, radius = 6.6f, maxDmg = 135f, isPlayer = true, causeSurrender = true)
                audio.playSfx(SfxType.GRENADE_BLAST)
                battleFeed = "ГРАНАТА БРОШЕНА!"
                feedTimer = 2.5f
            }
        }
    }

    fun step(dt: Float, isMenuPreview: Boolean) {
        if (isMenuPreview) {
            stepAtmosphereOnly(dt)
            return
        }
        if (outcome != BattleOutcome.PLAYING) {
            stepParticles(dt)
            return
        }

        elapsedTime += dt
        if (fireCooldown > 0f) fireCooldown -= dt
        if (muzzleFlashTimer > 0f) muzzleFlashTimer -= dt
        if (specialCooldownRemaining > 0f) specialCooldownRemaining = (specialCooldownRemaining - dt).coerceAtLeast(0f)
        if (whistleTimer > 0f) whistleTimer = (whistleTimer - dt).coerceAtLeast(0f)
        if (hitMarkerTimer > 0f) hitMarkerTimer = (hitMarkerTimer - dt).coerceAtLeast(0f)
        if (damageFlashTimer > 0f) damageFlashTimer = (damageFlashTimer - dt).coerceAtLeast(0f)
        if (bloodSplatterAlpha > 0f) bloodSplatterAlpha = (bloodSplatterAlpha - dt * 0.24f).coerceAtLeast(0f)
        if (cameraShake > 0f) cameraShake = (cameraShake - dt * 2.5f).coerceAtLeast(0f)
        if (smokeTimer > 0f) smokeTimer = (smokeTimer - dt).coerceAtLeast(0f)
        if (feedTimer > 0f) feedTimer -= dt
        if (regenCooldown > 0f) regenCooldown -= dt

        for (c in cannons) {
            if (c.cooldown > 0f) c.cooldown = (c.cooldown - dt).coerceAtLeast(0f)
            if (c.muzzleFlashTimer > 0f) c.muzzleFlashTimer -= dt
            c.recoilOffset *= (1f - (dt * 4.5f).coerceAtMost(0.9f))
        }

        if (boltAnimTimer > 0f) {
            boltAnimTimer = (boltAnimTimer - dt).coerceAtLeast(0f)
            if (!boltClickPlayed && boltAnimTimer < 0.34f) {
                boltClickPlayed = true
                audio.playSfx(SfxType.BOLT_CYCLE)
            }
        }

        recoilOffset *= (1f - (dt * 11f).coerceAtMost(0.95f))

        if (isReloading) {
            reloadTimer -= dt
            if (reloadTimer <= 0f) {
                val needed = weapon.magazineSize - ammoInMag
                val load = needed.coerceAtMost(reserveAmmo)
                ammoInMag += load
                reserveAmmo -= load
                isReloading = false
            }
        } else if (isFiringHeld && weapon.isAutomatic && fireCooldown <= 0f) {
            firePlayerWeapon()
        }

        val perkSpeed = if (perkId == "bayonet_charge") 1.10f else 1.0f
        val heroSpeed = if (activeHero.bonusKind == HeroBonusKind.CAPTURE_SPEED) 1.12f else 1.0f
        val whistleMult = if (whistleTimer > 0f) 1.15f else 1.0f
        val crouchMult = if (isCrouching) 0.56f else if (isAds) 0.72f else 1.0f
        val speed = soldierClass.moveSpeed * perkSpeed * heroSpeed * whistleMult * crouchMult

        val fwd = Math3D.forwardFromYawPitch(playerYaw, 0f)
        val right = Math3D.rightFromYaw(playerYaw)
        val moveVec = Vec3(
            fwd.x * moveInputY + right.x * moveInputX,
            0f,
            fwd.z * moveInputY + right.z * moveInputX
        )
        val moveMag = moveVec.length()
        if (moveMag > 0.05f) {
            val dir = moveVec * (1f / moveMag.coerceAtLeast(1f))
            val next = resolveColliders(
                playerX + dir.x * speed * dt,
                playerZ + dir.z * speed * dt,
                radius = 0.55f
            )
            playerX = next.first
            playerZ = next.second
            weaponBobPhase += dt * (if (isCrouching) 5.5f else 9.2f) * moveMag.coerceAtMost(1f)
        } else {
            weaponBobPhase += dt * 1.4f
        }
        playerY = Math3D.terrainHeightAt(playerX, playerZ, chapter.theatre)

        if (regenCooldown <= 0f && health < maxHealth) {
            val regenRate = if (isCrouching) 8.5f else 2.5f
            val perkBonus = if (perkId == "field_medic") 1.6f else 1.0f
            val heroRegen = if (activeHero.bonusKind == HeroBonusKind.HEALTH_REGEN) 1.45f else 1.0f
            health = (health + regenRate * perkBonus * heroRegen * dt).coerceAtMost(maxHealth)
        }

        stepAtmosphereOnly(dt)
        stepSoldiers(dt)
        stepTracers(dt)
        stepParticles(dt)
        stepSectors(dt)

        val capturedCount = sectors.count { it.isCaptured }
        if (capturedCount >= sectors.size && kills >= chapter.targetKills) {
            outcome = BattleOutcome.VICTORY
            battleFeed = "ПОБЕДА: ${playerFaction.titleRu.uppercase()}!"
        } else if (health <= 0f) {
            health = 0f
            outcome = BattleOutcome.DEFEAT
            battleFeed = "БОЕЦ ПАЛ НА ПОЛЕ БОЯ"
        }
    }

    private fun stepAtmosphereOnly(dt: Float) {
        if (chapter.theatre == TheatreBiome.GALLIPOLI_COAST || chapter.theatre == TheatreBiome.IZMIR_CITY) {
            shipSmokeTimer -= dt
            if (shipSmokeTimer <= 0f) {
                shipSmokeTimer = 0.25f
                val sx = if (chapter.theatre == TheatreBiome.IZMIR_CITY) 12f else -20f
                val sz = if (chapter.theatre == TheatreBiome.IZMIR_CITY) 54f else 66f
                particles.add(
                    BurstVfx(
                        x = sx + rng.nextFloat() * 0.6f, y = 8.2f, z = sz,
                        vx = 0.8f + rng.nextFloat() * 0.6f, vy = 1.9f + rng.nextFloat() * 0.7f, vz = -0.3f,
                        size = 1.3f, life = 4.2f, maxLife = 4.2f,
                        r = 0.28f, g = 0.29f, b = 0.31f, gravity = -0.1f
                    )
                )
            }
        }

        artilleryTimer -= dt
        if (artilleryTimer <= 0f) {
            artilleryTimer = 6.5f + rng.nextFloat() * 5.0f
            val ax = (rng.nextFloat() * 30f) - 15f
            val az = -26f + rng.nextFloat() * 34f
            val ay = Math3D.terrainHeightAt(ax, az, chapter.theatre)
            detonateExplosion(ax, ay, az, radius = 4.5f, maxDmg = 32f, isPlayer = false)
            audio.playSfx(SfxType.ARTILLERY_BOOM)
        }
    }

    private fun triggerArtilleryStrikeAt(tx: Float, tz: Float, isPlayerCall: Boolean) {
        val powerMult = if (activeHero.bonusKind == HeroBonusKind.CANNON_POWER) 1.25f else 1.0f
        for (i in 0 until 3) {
            val ox = tx + (rng.nextFloat() - 0.5f) * 6.5f
            val oz = tz + (rng.nextFloat() - 0.5f) * 6.5f
            val oy = Math3D.terrainHeightAt(ox, oz, chapter.theatre)
            detonateExplosion(ox, oy, oz, radius = 7.4f, maxDmg = 140f * powerMult, isPlayer = isPlayerCall, causeSurrender = true)
        }
        audio.playSfx(SfxType.ARTILLERY_BOOM)
    }

    private fun detonateExplosion(
        ex: Float, ey: Float, ez: Float,
        radius: Float, maxDmg: Float, isPlayer: Boolean,
        causeSurrender: Boolean = false
    ) {
        for (i in 0 until 18) {
            val isFire = i < 7
            particles.add(
                BurstVfx(
                    x = ex + (rng.nextFloat() - 0.5f) * 1.4f,
                    y = ey + 0.3f,
                    z = ez + (rng.nextFloat() - 0.5f) * 1.4f,
                    vx = (rng.nextFloat() - 0.5f) * 6.2f,
                    vy = 2.6f + rng.nextFloat() * 6.8f,
                    vz = (rng.nextFloat() - 0.5f) * 6.2f,
                    size = if (isFire) 1.1f + rng.nextFloat() * 0.9f else 0.75f + rng.nextFloat() * 0.95f,
                    life = if (isFire) 0.58f else 1.7f,
                    maxLife = if (isFire) 0.58f else 1.7f,
                    r = if (isFire) 1.0f else 0.32f,
                    g = if (isFire) 0.52f else 0.27f,
                    b = if (isFire) 0.14f else 0.22f
                )
            )
        }

        val distToPlayer = sqrt((playerX - ex) * (playerX - ex) + (playerZ - ez) * (playerZ - ez))
        if (distToPlayer < radius * 2.2f) {
            cameraShake = (1f - distToPlayer / (radius * 2.2f)).coerceIn(0.25f, 1f)
        }

        for (s in soldiers) {
            if (s.isDead) continue
            val d = sqrt((s.x - ex) * (s.x - ex) + (s.z - ez) * (s.z - ez))
            if (!s.isAlly && d < radius * 1.45f && causeSurrender && !s.isSurrendering && d >= radius * 0.55f) {
                triggerSurrender(s, "Враг оглушён пушкой и поднял БЕЛЫЙ ФЛАГ!")
                continue
            }
            if (d < radius) {
                if (isPlayer && !s.isAlly) {
                    val dmg = maxDmg * (1f - d / radius)
                    damageEnemy(s, dmg, isHeadshot = false)
                } else if (!isPlayer && !s.isAlly && d < radius * 0.4f) {
                    damageEnemy(s, maxDmg * 0.4f, isHeadshot = false)
                }
            }
        }
    }

    private fun triggerSurrender(enemy: SoldierEntity, reason: String) {
        if (enemy.isDead || enemy.isSurrendering) return
        enemy.isSurrendering = true
        enemy.isMoving = false
        enemy.isCrouching = true
        enemy.surrenderTimer = 0f
        battleFeed = reason
        feedTimer = 3.2f
    }

    private fun spawnSmokeCluster(cx: Float, cy: Float, cz: Float, count: Int) {
        for (i in 0 until count) {
            particles.add(
                BurstVfx(
                    x = cx + (rng.nextFloat() - 0.5f) * 3.5f, y = cy, z = cz + (rng.nextFloat() - 0.5f) * 3.5f,
                    vx = (rng.nextFloat() - 0.5f) * 1.4f, vy = 0.6f + rng.nextFloat() * 1.1f, vz = (rng.nextFloat() - 0.5f) * 1.4f,
                    size = 1.8f, life = 4.5f, maxLife = 4.5f,
                    r = 0.72f, g = 0.75f, b = 0.78f, gravity = 0.1f
                )
            )
        }
    }

    private fun spawnBloodSplash(bx: Float, by: Float, bz: Float, heavy: Boolean) {
        if (!bloodEffectsEnabled) return
        val count = if (heavy) 16 else 8
        for (i in 0 until count) {
            particles.add(
                BurstVfx(
                    x = bx + (rng.nextFloat() - 0.5f) * 0.2f, y = by, z = bz + (rng.nextFloat() - 0.5f) * 0.2f,
                    vx = (rng.nextFloat() - 0.5f) * (if (heavy) 4.6f else 3.0f),
                    vy = 0.9f + rng.nextFloat() * (if (heavy) 3.4f else 2.0f),
                    vz = (rng.nextFloat() - 0.5f) * (if (heavy) 4.6f else 3.0f),
                    size = if (heavy) 0.13f + rng.nextFloat() * 0.11f else 0.09f + rng.nextFloat() * 0.08f,
                    life = 0.48f + rng.nextFloat() * 0.24f, maxLife = 0.72f,
                    r = 0.68f + rng.nextFloat() * 0.18f, g = 0.03f, b = 0.04f, gravity = 9.2f
                )
            )
        }
        if (heavy) {
            if (bloodDecals.size > 40) bloodDecals.removeAt(0)
            val groundY = Math3D.terrainHeightAt(bx, bz, chapter.theatre)
            bloodDecals.add(
                BloodDecal(
                    x = bx + (rng.nextFloat() - 0.5f) * 0.35f,
                    y = groundY,
                    z = bz + (rng.nextFloat() - 0.5f) * 0.35f,
                    yawDeg = rng.nextFloat() * 360f,
                    scale = 0.8f + rng.nextFloat() * 0.65f
                )
            )
        }
    }

    private fun firePlayerWeapon() {
        if (ammoInMag <= 0) {
            startReload()
            return
        }

        ammoInMag -= 1
        fireCooldown = weapon.fireIntervalSec
        muzzleFlashTimer = 0.06f

        val steadyMult = if (perkId == "steady_aim") 0.72f else 1.0f
        val heavyRecoil = weapon.type == WeaponType.BOLT_RIFLE || weapon.type == WeaponType.SCOPED_RIFLE ||
            weapon.type == WeaponType.TRENCH_SHOTGUN || weapon.type == WeaponType.ANTI_TANK_RIFLE || weapon.type == WeaponType.MANNLICHER_RIFLE
        recoilOffset = (if (heavyRecoil) 0.15f else 0.06f) * steadyMult
        playerPitch = (playerPitch + (if (weapon.isAutomatic) 0.9f else 2.0f) * steadyMult).coerceAtMost(68f)

        if (heavyRecoil) {
            boltAnimTimer = 0.52f
            boltClickPlayed = false
        }

        val sfx = when (weapon.type) {
            WeaponType.BOLT_RIFLE, WeaponType.MANNLICHER_RIFLE -> SfxType.RIFLE_SHOT
            WeaponType.TRENCH_SMG, WeaponType.LUGER_CARBINE -> SfxType.SMG_SHOT
            WeaponType.LIGHT_MG, WeaponType.STRIP_LMG, WeaponType.HEAVY_BAR -> SfxType.LMG_SHOT
            WeaponType.SCOPED_RIFLE, WeaponType.ANTI_TANK_RIFLE -> SfxType.SNIPER_SHOT
            WeaponType.OFFICER_REVOLVER, WeaponType.MAUSER_PISTOL -> SfxType.REVOLVER_SHOT
            WeaponType.TRENCH_SHOTGUN -> SfxType.SNIPER_SHOT
        }
        audio.playSfx(sfx)

        val origin = eyePosition()
        var dir = Math3D.forwardFromYawPitch(playerYaw, playerPitch)
        if (aimAssistEnabled) {
            dir = applyAimAssist(origin, dir)
        }

        val pellets = weapon.pelletCount.coerceAtLeast(1)
        val spread = weapon.baseSpread * (if (isAds) 0.28f else 1.0f) * (if (isCrouching) 0.65f else 1.0f)
        val dmgBonus = if (activeHero.bonusKind == HeroBonusKind.DAMAGE_AND_SURRENDER) 1.15f else 1.0f

        for (p in 0 until pellets) {
            val shotDir = Vec3(
                dir.x + (rng.nextFloat() - 0.5f) * spread,
                dir.y + (rng.nextFloat() - 0.5f) * spread,
                dir.z + (rng.nextFloat() - 0.5f) * spread
            ).normalized()

            val tracerStart = origin + shotDir * 1.1f + Vec3(0f, -0.06f, 0f)
            tracers.add(
                TracerVfx(
                    x = tracerStart.x, y = tracerStart.y, z = tracerStart.z,
                    vx = shotDir.x * 95f, vy = shotDir.y * 95f, vz = shotDir.z * 95f,
                    life = 0.42f, isEnemy = false
                )
            )

            var bestEnemy: SoldierEntity? = null
            var bestDist = if (weapon.type == WeaponType.TRENCH_SHOTGUN) 28f else 140f
            var bestHeadshot = false

            for (e in soldiers) {
                if (e.isAlly || e.isDead) continue
                val headY = e.y + (if (e.isCrouching) 1.24f else 1.54f)
                val torsoY = e.y + (if (e.isCrouching) 0.85f else 1.08f)

                val dHead = Math3D.raySphereDistance(origin, shotDir, Vec3(e.x, headY, e.z), 0.25f)
                if (dHead > 0f && dHead < bestDist) {
                    bestDist = dHead
                    bestEnemy = e
                    bestHeadshot = true
                }
                val dTorso = Math3D.raySphereDistance(origin, shotDir, Vec3(e.x, torsoY, e.z), 0.46f)
                if (dTorso > 0f && dTorso < bestDist) {
                    bestDist = dTorso
                    bestEnemy = e
                    bestHeadshot = false
                }
            }

            if (bestEnemy != null) {
                val mult = if (bestHeadshot) 2.1f else 1.0f
                damageEnemy(bestEnemy, weapon.damage * mult * dmgBonus, bestHeadshot)
            }
        }

        if (ammoInMag == 0 && reserveAmmo > 0) {
            startReload()
        }
    }

    private fun applyAimAssist(origin: Vec3, dir: Vec3): Vec3 {
        var bestDir = dir
        var bestDot = if (isAds) 0.992f else 0.985f
        for (e in soldiers) {
            if (e.isAlly || e.isDead || e.isSurrendering) continue
            val center = Vec3(e.x, e.y + 1.15f, e.z)
            val toEnemy = center - origin
            val dist = toEnemy.length()
            if (dist > 65f) continue
            val nDir = toEnemy.normalized()
            val dot = dir.dot(nDir)
            if (dot > bestDot) {
                bestDot = dot
                bestDir = Vec3(
                    dir.x * 0.45f + nDir.x * 0.55f,
                    dir.y * 0.45f + nDir.y * 0.55f,
                    dir.z * 0.45f + nDir.z * 0.55f
                ).normalized()
            }
        }
        return bestDir
    }

    private fun damageEnemy(enemy: SoldierEntity, dmg: Float, isHeadshot: Boolean) {
        if (enemy.isDead) return
        enemy.hp -= dmg
        hitMarkerTimer = 0.24f
        audio.playSfx(SfxType.HIT_MARKER)

        val hitHeight = if (isHeadshot) 1.52f else 1.12f
        val fatal = enemy.hp <= 0f
        spawnBloodSplash(enemy.x, enemy.y + hitHeight, enemy.z, heavy = fatal || isHeadshot)

        if (fatal) {
            enemy.hp = 0f
            enemy.isDead = true
            enemy.isSurrendering = false
            enemy.deathTimer = 0f
            kills += 1
            killMarkerFlag = true
            battleFeed = if (enemy.isCommander) {
                "КОМАНДИР ${enemy.displayNameRu.uppercase()} ПОВЕРЖЕН!"
            } else if (isHeadshot) {
                "В ГОЛОВУ! ПРОТИВНИК ПОВЕРЖЕН ($kills/${chapter.targetKills})"
            } else {
                "ПРОТИВНИК ПОВЕРЖЕН ($kills/${chapter.targetKills})"
            }
            feedTimer = 2.6f

            // If enemy commander falls, nearby soldiers may raise white flag!
            if (enemy.isCommander) {
                for (other in soldiers) {
                    if (!other.isAlly && !other.isDead && !other.isSurrendering && rng.nextFloat() < 0.7f) {
                        triggerSurrender(other, "Солдаты без командира подняли БЕЛЫЙ ФЛАГ!")
                    }
                }
            }
        } else {
            killMarkerFlag = false
            // Wounded enemy may raise a white flag to surrender!
            val hpRatio = enemy.hp / enemy.maxHp
            val surrenderChance = if (activeHero.bonusKind == HeroBonusKind.DAMAGE_AND_SURRENDER) 0.55f else 0.36f
            if (!enemy.isSurrendering && hpRatio <= 0.45f && rng.nextFloat() < surrenderChance) {
                triggerSurrender(enemy, "Враг поднял БЕЛЫЙ ФЛАГ! Подойдите и возьмите в плен!")
            }
        }
    }

    private fun stepSoldiers(dt: Float) {
        val activeEnemies = soldiers.count { !it.isAlly && !it.isDead }
        if (activeEnemies < 6 && (kills + activeEnemies) < chapter.targetKills + 4) {
            enemyRespawnTimer -= dt
            if (enemyRespawnTimer <= 0f) {
                enemyRespawnTimer = 2.4f
                spawnEnemy(initialWave = false)
            }
        }

        val iterator = soldiers.iterator()
        while (iterator.hasNext()) {
            val s = iterator.next()
            if (s.muzzleFlashTimer > 0f) s.muzzleFlashTimer -= dt
            if (s.isDead) {
                s.deathTimer += dt * 2.4f
                if (s.deathTimer > 6.0f && !s.isAlly) {
                    iterator.remove()
                }
                continue
            }

            if (!s.isAlly) {
                val dxP = playerX - s.x
                val dzP = playerZ - s.z
                val distPlayer = sqrt(dxP * dxP + dzP * dzP)

                if (s.isSurrendering) {
                    // Stay kneeling and waving white flag toward the player
                    s.isMoving = false
                    s.isCrouching = true
                    s.surrenderTimer += dt
                    s.yawDeg = (atan2(dxP, dzP) * 180f / Math.PI.toFloat())
                    continue
                }

                val dxT = s.targetX - s.x
                val dzT = s.targetZ - s.z
                val distT = sqrt(dxT * dxT + dzT * dzT)
                if (distT > 0.8f) {
                    val spd = 2.35f
                    val nextPos = resolveColliders(s.x + (dxT / distT) * spd * dt, s.z + (dzT / distT) * spd * dt, 0.5f)
                    s.x = nextPos.first
                    s.z = nextPos.second
                    s.stridePhase += dt * 7.5f
                    s.isMoving = true
                    s.isCrouching = false
                } else {
                    s.isMoving = false
                    s.isCrouching = (s.id % 2 == 0)
                    if (rng.nextFloat() < dt * 0.25f) {
                        s.targetX = (s.x + rng.nextFloat() * 10f - 5f).coerceIn(-20f, 20f)
                        s.targetZ = (s.z + rng.nextFloat() * 6f - 2f).coerceIn(-34f, 14f)
                    }
                }
                s.y = Math3D.terrainHeightAt(s.x, s.z, chapter.theatre)
                s.yawDeg = (atan2(dxP, dzP) * 180f / Math.PI.toFloat())

                s.fireCooldown -= dt
                if (s.fireCooldown <= 0f && distPlayer < 48f) {
                    s.fireCooldown = 1.6f + rng.nextFloat() * 1.9f
                    s.muzzleFlashTimer = 0.08f
                    fireEnemyShot(s, distPlayer)
                }
            } else {
                val nextSector = sectors.firstOrNull { !it.isCaptured }?.spot
                val goalZ = (nextSector?.z ?: playerZ) + 2.5f
                val goalX = ((s.id - 2.5f) * 3.8f).coerceIn(-12f, 12f)
                val dx = goalX - s.x
                val dz = goalZ - s.z
                val dist = sqrt(dx * dx + dz * dz)
                if (dist > 2.2f) {
                    val spd = if (whistleTimer > 0f) 3.6f else 2.6f
                    val nextPos = resolveColliders(s.x + (dx / dist) * spd * dt, s.z + (dz / dist) * spd * dt, 0.5f)
                    s.x = nextPos.first
                    s.z = nextPos.second
                    s.stridePhase += dt * 8.0f
                    s.isMoving = true
                    s.yawDeg = (atan2(dx, dz) * 180f / Math.PI.toFloat())
                } else {
                    s.isMoving = false
                    s.yawDeg = 180f
                }
                s.y = Math3D.terrainHeightAt(s.x, s.z, chapter.theatre)

                s.fireCooldown -= dt
                if (s.fireCooldown <= 0f) {
                    val enemy = soldiers.firstOrNull { !it.isAlly && !it.isDead && !it.isSurrendering && absZ(it.z - s.z) < 28f }
                    if (enemy != null) {
                        s.fireCooldown = 1.4f + rng.nextFloat() * 1.4f
                        s.muzzleFlashTimer = 0.07f
                        s.yawDeg = (atan2(enemy.x - s.x, enemy.z - s.z) * 180f / Math.PI.toFloat())
                        tracers.add(
                            TracerVfx(
                                x = s.x, y = s.y + 1.28f, z = s.z,
                                vx = (enemy.x - s.x) * 3.5f, vy = 0.1f, vz = (enemy.z - s.z) * 3.5f,
                                life = 0.25f, isEnemy = false
                            )
                        )
                        if (rng.nextFloat() < 0.24f) {
                            enemy.hp -= 24f
                            spawnBloodSplash(enemy.x, enemy.y + 1.1f, enemy.z, heavy = enemy.hp <= 0f)
                            if (enemy.hp <= 0f) {
                                enemy.isDead = true
                                kills += 1
                            } else if (enemy.hp / enemy.maxHp <= 0.35f && rng.nextFloat() < 0.30f) {
                                triggerSurrender(enemy, "Союзники вынудили врага поднять БЕЛЫЙ ФЛАГ!")
                            }
                        }
                    }
                }
            }
        }
    }

    private fun absZ(v: Float) = if (v < 0f) -v else v

    private fun fireEnemyShot(enemy: SoldierEntity, distPlayer: Float) {
        val eye = eyePosition()
        val toPlayer = (eye - Vec3(enemy.x, enemy.y + 1.3f, enemy.z)).normalized()
        tracers.add(
            TracerVfx(
                x = enemy.x, y = enemy.y + 1.3f, z = enemy.z,
                vx = toPlayer.x * 68f, vy = toPlayer.y * 68f, vz = toPlayer.z * 68f,
                life = 0.5f, isEnemy = true
            )
        )

        var hitChance = (0.34f - distPlayer * 0.0045f).coerceIn(0.08f, 0.34f)
        if (isCrouching) hitChance *= 0.45f
        if (smokeTimer > 0f) hitChance *= 0.28f

        if (rng.nextFloat() < hitChance) {
            val armorMult = if (perkId == "hardened") 0.85f else 1.0f
            val dmg = (8f + rng.nextFloat() * 6f) * armorMult
            health = (health - dmg).coerceAtLeast(0f)
            damageFlashTimer = 0.38f
            if (bloodEffectsEnabled) {
                bloodSplatterAlpha = (bloodSplatterAlpha + 0.55f).coerceIn(0.35f, 1.0f)
            }
            regenCooldown = 4.2f
            audio.playSfx(SfxType.HURT)
        }
    }

    private fun stepTracers(dt: Float) {
        val it = tracers.iterator()
        while (it.hasNext()) {
            val t = it.next()
            t.x += t.vx * dt
            t.y += t.vy * dt
            t.z += t.vz * dt
            t.life -= dt
            if (t.life <= 0f) it.remove()
        }
    }

    private fun stepParticles(dt: Float) {
        val it = particles.iterator()
        while (it.hasNext()) {
            val p = it.next()
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.z += p.vz * dt
            p.vy -= p.gravity * dt
            p.size += dt * 0.35f
            p.life -= dt
            if (p.life <= 0f) it.remove()
        }
    }

    private fun stepSectors(dt: Float) {
        val capMult = if (activeHero.bonusKind == HeroBonusKind.CAPTURE_SPEED) 1.25f else 1.0f
        for (sec in sectors) {
            if (sec.isCaptured) continue
            val dx = playerX - sec.spot.x
            val dz = playerZ - sec.spot.z
            val dPlayer = sqrt(dx * dx + dz * dz)
            if (dPlayer < 7.2f) {
                sec.captureProgress = (sec.captureProgress + dt * 0.22f * capMult).coerceIn(0f, 1f)
                if (sec.captureProgress >= 1f) {
                    sec.isCaptured = true
                    audio.playSfx(SfxType.WHISTLE)
                    battleFeed = "${sec.spot.nameRu} ЗАХВАЧЕН! ПОДНЯТ ФЛАГ: ${playerFaction.shortRu}!"
                    feedTimer = 4.2f
                    // Nearby enemy defenders may surrender when sector falls
                    soldiers.filter {
                        !it.isAlly && !it.isDead && !it.isSurrendering &&
                            sqrt((it.x - sec.spot.x) * (it.x - sec.spot.x) + (it.z - sec.spot.z) * (it.z - sec.spot.z)) < 11f
                    }.forEach { s ->
                        if (rng.nextFloat() < 0.65f) {
                            triggerSurrender(s, "Гарнизон сектора поднял БЕЛЫЙ ФЛАГ!")
                        }
                    }
                }
            }
        }
    }

    fun snapshot(): HudSnapshot {
        val nearbySector = sectors.firstOrNull { sec ->
            !sec.isCaptured &&
                sqrt((playerX - sec.spot.x) * (playerX - sec.spot.x) + (playerZ - sec.spot.z) * (playerZ - sec.spot.z)) < 8.8f
        }
        val nearCannon = nearestCannon()
        val nearSurrender = nearestSurrenderingEnemy()
        val surrenderingCount = soldiers.count { !it.isAlly && !it.isDead && it.isSurrendering }

        val capCount = sectors.count { it.isCaptured }
        val activeObj = if (capCount < sectors.size) {
            "Секторы ($capCount/${sectors.size}) • Враги: $kills/${chapter.targetKills} • Пленных: $prisonersCaptured"
        } else {
            "Подавить гарнизон ($kills/${chapter.targetKills}) • Пленных: $prisonersCaptured"
        }
        val reloadNorm = if (isReloading) {
            val fastPerk = if (perkId == "fast_bolt") 0.8f else 1f
            val heroReload = if (activeHero.bonusKind == HeroBonusKind.FAST_RELOAD) 0.8f else 1f
            val total = weapon.reloadDurationSec * fastPerk * heroReload
            (1f - reloadTimer / total).coerceIn(0f, 1f)
        } else 0f

        val pBonus = if (activeHero.bonusKind == HeroBonusKind.PRISONER_REWARD) 58 else 40
        val xpEarned = (if (outcome == BattleOutcome.VICTORY) 340 else 0) + kills * 20 + prisonersCaptured * 75
        val starsEarned = (if (outcome == BattleOutcome.VICTORY) 150 else 0) + kills * 5 + prisonersCaptured * pBonus

        return HudSnapshot(
            chapterTitle = chapter.titleRu,
            objectiveText = activeObj,
            playerFaction = playerFaction,
            enemyFaction = enemyFaction,
            heroNameRu = activeHero.nameRu,
            health = health.toInt(),
            maxHealth = maxHealth.toInt(),
            ammoInMag = ammoInMag,
            reserveAmmo = reserveAmmo,
            isReloading = isReloading,
            reloadProgress = reloadNorm,
            isAds = isAds,
            isScoped = isAds && (weapon.type == WeaponType.SCOPED_RIFLE || weapon.type == WeaponType.ANTI_TANK_RIFLE),
            isCrouching = isCrouching,
            kills = kills,
            targetKills = chapter.targetKills,
            prisonersCaptured = prisonersCaptured,
            surrenderingEnemiesCount = surrenderingCount,
            canCapturePrisoner = nearSurrender != null,
            surrenderTargetNameRu = nearSurrender?.displayNameRu?.ifBlank { "СОЛДАТ" } ?: "",
            canFireCannon = nearCannon != null,
            cannonReady = nearCannon != null && nearCannon.cooldown <= 0f && nearCannon.shellsRemaining > 0,
            cannonCooldownSec = nearCannon?.cooldown?.toInt()?.plus(1) ?: 0,
            cannonShells = nearCannon?.shellsRemaining ?: 0,
            sectorsCaptured = capCount,
            totalSectors = sectors.size,
            activeSectorName = nearbySector?.spot?.nameRu,
            activeSectorProgress = nearbySector?.captureProgress ?: 0f,
            activeSectorOwnedByPlayer = nearbySector?.isCaptured ?: false,
            hitMarkerAlpha = (hitMarkerTimer / 0.24f).coerceIn(0f, 1f),
            killMarker = killMarkerFlag,
            damageFlashAlpha = (damageFlashTimer / 0.38f).coerceIn(0f, 1f),
            bloodSplatterAlpha = if (bloodEffectsEnabled) bloodSplatterAlpha else 0f,
            specialReadyRatio = (1f - specialCooldownRemaining / soldierClass.specialCooldownSec).coerceIn(0f, 1f),
            specialNameRu = soldierClass.specialAbilityRu,
            medkitsRemaining = medkitsRemaining,
            whistleActive = whistleTimer > 0f,
            battleFeedText = if (feedTimer > 0f) battleFeed else "",
            outcome = outcome,
            elapsedSec = elapsedTime.toInt(),
            earnedXp = xpEarned,
            earnedStars = starsEarned
        )
    }
}
