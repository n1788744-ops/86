package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.game.audio.Ww1AudioEngine
import com.example.game.engine.BattleSimulation
import com.example.game.model.Faction
import com.example.game.model.GameCatalog
import com.example.game.model.SoldierClass
import com.example.game.model.TheatreBiome
import com.example.game.model.UniformStyle
import com.example.game.render3d.BattlefieldSceneBuilder
import com.example.game.render3d.Math3D
import com.example.game.render3d.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Фронт 1916", appName)
    }

    @Test
    fun `catalog contains 3 factions, 9 historical characters, 5 chapters with Izmir, and 16 weapons`() {
        assertEquals(3, Faction.entries.size)
        assertTrue(Faction.entries.contains(Faction.TURKEY))
        assertTrue(Faction.entries.contains(Faction.GREAT_BRITAIN))
        assertTrue(Faction.entries.contains(Faction.GREECE))

        assertEquals(9, GameCatalog.historicalCharacters.size)
        assertNotNull(GameCatalog.historicalCharacters.find { it.id == "mustafa_kemal" })
        assertEquals(3, GameCatalog.heroesForFaction(Faction.TURKEY).size)
        assertEquals(3, GameCatalog.heroesForFaction(Faction.GREAT_BRITAIN).size)
        assertEquals(3, GameCatalog.heroesForFaction(Faction.GREECE).size)

        assertEquals(6, SoldierClass.entries.size)
        assertEquals(5, GameCatalog.chapters.size)
        assertEquals(TheatreBiome.IZMIR_CITY, GameCatalog.chapters.last().theatre)
        assertEquals(16, GameCatalog.weapons.size)
        assertTrue(UniformStyle.entries.any { it.armorHpBonus >= 45 })

        SoldierClass.entries.forEach { sc ->
            assertTrue("Missing default weapon for ${sc.id}", GameCatalog.weapons.containsKey(sc.defaultWeaponId))
            assertTrue("Missing alt weapon for ${sc.id}", GameCatalog.weapons.containsKey(sc.altWeaponId))
            sc.extraWeaponIds.forEach { extraId ->
                assertTrue("Missing extra weapon $extraId for ${sc.id}", GameCatalog.weapons.containsKey(extraId))
            }
        }
    }

    @Test
    fun `ray sphere hit detection, Izmir city colliders, and cannons work`() {
        val hitDist = Math3D.raySphereDistance(
            origin = Vec3(0f, 1.5f, 10f),
            dir = Vec3(0f, 0f, -1f),
            center = Vec3(0f, 1.5f, 0f),
            radius = 0.5f
        )
        assertTrue(hitDist in 9.4f..9.6f)

        val trenchY = Math3D.terrainHeightAt(0f, 18f, TheatreBiome.GALLIPOLI_COAST)
        val parapetY = Math3D.terrainHeightAt(0f, 14f, TheatreBiome.GALLIPOLI_COAST)
        assertTrue("Trench floor ($trenchY) should be lower than parapet ($parapetY)", trenchY < parapetY)

        val gazaMeta = BattlefieldSceneBuilder.buildMetadata(TheatreBiome.GAZA_CITY, 3)
        assertTrue("Gaza city should have building colliders", gazaMeta.colliders.size >= 16)
        assertEquals(3, gazaMeta.sectors.size)
        assertTrue("Gaza should have cannons", gazaMeta.cannons.isNotEmpty())

        val izmirMeta = BattlefieldSceneBuilder.buildMetadata(TheatreBiome.IZMIR_CITY, 3)
        assertTrue("Izmir city should have building colliders", izmirMeta.colliders.size >= 12)
        assertEquals(3, izmirMeta.sectors.size)
        assertEquals(3, izmirMeta.cannons.size)
    }

    @Test
    fun `battle simulation supports armor bonus, cannon firing, and white-flag prisoner capture`() {
        val audio = Ww1AudioEngine()
        val izmirChapter = GameCatalog.chapters.last()
        val rifleman = SoldierClass.RIFLEMAN
        val weapon = GameCatalog.weapons["mannlicher_1903"]!!
        val hero = GameCatalog.heroById("mustafa_kemal")

        val sim = BattleSimulation(
            chapter = izmirChapter,
            soldierClass = rifleman,
            weapon = weapon,
            uniform = UniformStyle.OTTOMAN_HEAVY_ARMOR,
            perkId = "hardened",
            playerFaction = Faction.TURKEY,
            activeHero = hero,
            initialMedkits = 2,
            bloodEffectsEnabled = true,
            audio = audio
        )

        assertTrue("Heavy armor should boost maxHealth", sim.maxHealth >= rifleman.maxHealth + 45)
        assertEquals(Faction.TURKEY, sim.playerFaction)
        assertEquals(Faction.GREECE, sim.enemyFaction)

        // Shooting & medkit
        val initialAmmo = sim.ammoInMag
        sim.triggerSingleShot()
        assertEquals(initialAmmo - 1, sim.ammoInMag)

        sim.health = 50f
        sim.useMedkit()
        assertEquals(95f, sim.health, 0.01f)
        assertEquals(1, sim.medkitsRemaining)

        // Move player right next to first cannon and fire
        val cannon = sim.cannons.first()
        sim.playerX = cannon.spot.x
        sim.playerZ = cannon.spot.z + 1.5f
        val shellsBefore = cannon.shellsRemaining
        assertTrue("Should be able to fire nearest cannon", sim.fireNearestCannon())
        assertEquals(shellsBefore - 1, cannon.shellsRemaining)

        // Force an enemy to surrender near the player and capture them
        val enemy = sim.soldiers.first { !it.isAlly && !it.isDead }
        enemy.isSurrendering = true
        enemy.x = sim.playerX + 1.5f
        enemy.z = sim.playerZ
        assertTrue("Should capture nearby surrendering enemy", sim.captureNearestPrisoner())
        assertEquals(1, sim.prisonersCaptured)
        assertTrue("Captured enemy should be marked dead/removed from combat", enemy.isDead)
    }
}
