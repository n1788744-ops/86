package com.example.game.render3d

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Procedural 3D model library built with OpenGL ES 3.0 meshes:
 * - 12 distinct 1st-person WW1 weapons (including T-Gewehr, Luger Artillery, Mannlicher-Schönauer, Browning BAR)
 * - Articulated soldiers with faction helmets (Brodie, Kabalak, Adrian, Officer Peak Cap)
 * - Real 3D Armor overlays (Steel Cuirass, Heavy Breastplate, Officer Epaulettes, Evzone kit)
 * - Authentic 3D Flags: Great Britain (Union Jack), Turkey (Crescent & Star), Greece (Stripes & Cross), White Surrender Flag
 * - Interactive 3D Field Artillery Cannons
 * - Full 3D City Architecture including Izmir Kordon Waterfront Mansions
 */
class ModelCatalog3D {
    // First-person weapons
    val boltRifleBody: GpuMesh
    val boltHandle: GpuMesh
    val smgBody: GpuMesh
    val lmgBody: GpuMesh
    val sniperRifleBody: GpuMesh
    val revolverBody: GpuMesh
    val trenchShotgunBody: GpuMesh
    val mauserC96Body: GpuMesh
    val stripLmgBody: GpuMesh
    val antiTankRifleBody: GpuMesh
    val lugerCarbineBody: GpuMesh
    val mannlicherRifleBody: GpuMesh
    val heavyBarBody: GpuMesh
    val fpArms: GpuMesh

    // Articulated soldier & armor meshes
    val soldierTorso: GpuMesh
    val soldierHeadBrodie: GpuMesh
    val soldierHeadOttoman: GpuMesh
    val soldierHeadGreek: GpuMesh
    val soldierHeadCommander: GpuMesh
    val armorSteelCuirass: GpuMesh
    val armorHeavyBreastplate: GpuMesh
    val armorOfficerCoat: GpuMesh
    val armorEvzoneGear: GpuMesh
    val soldierLeg: GpuMesh
    val soldierArm: GpuMesh
    val worldRifle: GpuMesh

    // Authentic state & surrender flags
    val flagPole: GpuMesh
    val britishFlagCloth: GpuMesh
    val ottomanFlagCloth: GpuMesh
    val greekFlagCloth: GpuMesh
    val whiteFlagHand: GpuMesh

    // Field Artillery Cannon
    val fieldCannonCarriage: GpuMesh
    val fieldCannonBarrel: GpuMesh

    // Battlefield & Whole-City Architecture props
    val sandbagWall: GpuMesh
    val timberWall: GpuMesh
    val barbedWire: GpuMesh
    val stoneRuin: GpuMesh
    val supplyCrate: GpuMesh
    val troopShip: GpuMesh
    val cityHouseLarge: GpuMesh
    val cityHouseBazaar: GpuMesh
    val izmirWaterfrontHouse: GpuMesh
    val cityTower: GpuMesh
    val cityGate: GpuMesh
    val marketStall: GpuMesh
    val palmTree: GpuMesh

    // VFX & Blood decals
    val unitSphere: GpuMesh
    val tracerBeam: GpuMesh
    val bloodDecal: GpuMesh

    init {
        boltRifleBody = buildBoltRifle(withScope = false)
        boltHandle = buildBoltHandle()
        smgBody = buildSmg()
        lmgBody = buildLmg()
        sniperRifleBody = buildBoltRifle(withScope = true)
        revolverBody = buildRevolver()
        trenchShotgunBody = buildTrenchShotgun()
        mauserC96Body = buildMauserC96()
        stripLmgBody = buildStripLmg()
        antiTankRifleBody = buildAntiTankRifle()
        lugerCarbineBody = buildLugerCarbine()
        mannlicherRifleBody = buildMannlicherRifle()
        heavyBarBody = buildHeavyBar()
        fpArms = buildFirstPersonHands()

        soldierTorso = buildSoldierTorso()
        soldierHeadBrodie = buildSoldierHeadBrodie()
        soldierHeadOttoman = buildSoldierHeadOttoman()
        soldierHeadGreek = buildSoldierHeadGreek()
        soldierHeadCommander = buildSoldierHeadCommander()
        armorSteelCuirass = buildArmorSteelCuirass()
        armorHeavyBreastplate = buildArmorHeavyBreastplate()
        armorOfficerCoat = buildArmorOfficerCoat()
        armorEvzoneGear = buildArmorEvzoneGear()
        soldierLeg = buildSoldierLeg()
        soldierArm = buildSoldierArm()
        worldRifle = buildWorldRifle()

        flagPole = buildFlagPole()
        britishFlagCloth = buildBritishUnionJackFlag()
        ottomanFlagCloth = buildOttomanEmpireFlag()
        greekFlagCloth = buildGreekFlag()
        whiteFlagHand = buildWhiteFlagHand()

        fieldCannonCarriage = buildCannonCarriage()
        fieldCannonBarrel = buildCannonBarrel()

        sandbagWall = buildSandbagWall()
        timberWall = buildTimberWall()
        barbedWire = buildBarbedWire()
        stoneRuin = buildStoneRuin()
        supplyCrate = buildSupplyCrate()
        troopShip = buildTroopship()
        cityHouseLarge = buildCityHouseLarge()
        cityHouseBazaar = buildCityHouseBazaar()
        izmirWaterfrontHouse = buildIzmirWaterfrontHouse()
        cityTower = buildCityTower()
        cityGate = buildCityGate()
        marketStall = buildMarketStall()
        palmTree = buildPalmTree()

        unitSphere = buildUnitSphere()
        tracerBeam = buildTracerBeam()
        bloodDecal = buildBloodDecal()
    }

    private fun buildBoltRifle(withScope: Boolean): GpuMesh {
        val m = MeshBuilder(8192)
        val wr = 0.42f; val wg = 0.25f; val wb = 0.14f
        val sr = 0.22f; val sg = 0.24f; val sb = 0.27f
        val br = 0.72f; val bg = 0.58f; val bb = 0.30f

        m.addBox(0f, -0.055f, 0.28f, 0.046f, 0.085f, 0.26f, wr, wg, wb, spec = 0.18f)
        m.addBox(0f, -0.025f, 0.13f, 0.042f, 0.055f, 0.12f, wr * 0.95f, wg * 0.95f, wb * 0.95f, spec = 0.18f)
        m.addBox(0f, -0.055f, 0.415f, 0.047f, 0.088f, 0.015f, br, bg, bb, spec = 0.85f)
        m.addBox(0f, -0.015f, -0.22f, 0.044f, 0.048f, 0.56f, wr, wg, wb, spec = 0.16f)
        m.addBox(0f, 0.012f, -0.20f, 0.036f, 0.024f, 0.44f, wr * 1.06f, wg * 1.06f, wb * 1.06f, spec = 0.16f)
        m.addBox(0f, 0.002f, -0.25f, 0.048f, 0.045f, 0.022f, sr, sg, sb, spec = 0.7f)
        m.addBox(0f, 0.002f, -0.49f, 0.048f, 0.044f, 0.032f, br * 0.85f, bg * 0.85f, bb * 0.85f, spec = 0.8f)

        m.addCylinderZ(0f, 0.018f, 0.02f, 0.020f, 0.020f, 0.16f, 12, sr * 1.25f, sg * 1.25f, sb * 1.25f, spec = 0.78f)
        m.addBox(0f, -0.036f, 0.04f, 0.014f, 0.028f, 0.06f, sr, sg, sb, spec = 0.65f)
        m.addBox(0f, -0.030f, 0.045f, 0.006f, 0.020f, 0.012f, br * 0.8f, bg * 0.8f, bb * 0.8f, spec = 0.8f)
        m.addCylinderZ(0f, 0.020f, -0.38f, 0.011f, 0.015f, 0.68f, 12, sr, sg, sb, spec = 0.82f)
        m.addBox(0f, -0.004f, -0.66f, 0.018f, 0.024f, 0.045f, sr, sg, sb, spec = 0.7f)
        m.addBox(0f, 0.036f, -0.11f, 0.022f, 0.014f, 0.04f, sr * 0.8f, sg * 0.8f, sb * 0.8f, spec = 0.6f)
        m.addBox(0f, 0.036f, -0.69f, 0.006f, 0.016f, 0.012f, sr * 0.8f, sg * 0.8f, sb * 0.8f, spec = 0.6f)

        if (withScope) {
            m.addBox(0f, 0.042f, -0.02f, 0.018f, 0.024f, 0.02f, sr, sg, sb, spec = 0.7f)
            m.addBox(0f, 0.042f, 0.06f, 0.018f, 0.024f, 0.02f, sr, sg, sb, spec = 0.7f)
            m.addCylinderZ(0f, 0.062f, 0.01f, 0.017f, 0.015f, 0.28f, 14, 0.14f, 0.15f, 0.17f, spec = 0.85f)
            m.addCylinderZ(0f, 0.062f, -0.12f, 0.019f, 0.019f, 0.02f, 14, br, bg, bb, spec = 0.9f)
            m.addCylinderZ(0f, 0.062f, 0.14f, 0.017f, 0.017f, 0.02f, 14, br, bg, bb, spec = 0.9f)
        }
        return m.buildGpuMesh()
    }

    private fun buildBoltHandle(): GpuMesh {
        val m = MeshBuilder(1024)
        m.addCylinderZ(0f, 0f, 0f, 0.012f, 0.012f, 0.11f, 10, 0.68f, 0.70f, 0.74f, spec = 0.95f)
        m.addCylinderX(0.028f, 0f, 0.035f, 0.006f, 0.052f, 8, 0.72f, 0.74f, 0.78f, spec = 0.95f)
        m.addSphere(0.058f, -0.006f, 0.035f, 0.015f, 0.015f, 0.015f, 8, 10, 0.78f, 0.80f, 0.84f, spec = 0.98f)
        return m.buildGpuMesh()
    }

    private fun buildSmg(): GpuMesh {
        val m = MeshBuilder(4096)
        val wr = 0.38f; val wg = 0.23f; val wb = 0.13f
        val sr = 0.20f; val sg = 0.22f; val sb = 0.24f

        m.addBox(0f, -0.045f, 0.24f, 0.045f, 0.080f, 0.24f, wr, wg, wb, spec = 0.16f)
        m.addBox(0f, -0.015f, 0.06f, 0.042f, 0.050f, 0.16f, wr, wg, wb, spec = 0.16f)
        m.addCylinderZ(0f, 0.018f, -0.04f, 0.022f, 0.022f, 0.24f, 12, sr, sg, sb, spec = 0.75f)
        m.addCylinderZ(0f, 0.018f, -0.28f, 0.024f, 0.024f, 0.28f, 12, sr * 1.15f, sg * 1.15f, sb * 1.15f, spec = 0.8f)
        m.addCylinderZ(0f, 0.018f, -0.45f, 0.011f, 0.011f, 0.10f, 10, sr * 0.8f, sg * 0.8f, sb * 0.8f, spec = 0.8f)
        m.addBox(-0.085f, 0.012f, -0.07f, 0.14f, 0.024f, 0.036f, sr * 0.85f, sg * 0.85f, sb * 0.85f, spec = 0.65f)
        m.addBox(0f, 0.042f, 0.04f, 0.018f, 0.012f, 0.02f, sr, sg, sb, spec = 0.7f)
        m.addBox(0f, 0.042f, -0.40f, 0.006f, 0.014f, 0.01f, sr, sg, sb, spec = 0.7f)
        return m.buildGpuMesh()
    }

    private fun buildLmg(): GpuMesh {
        val m = MeshBuilder(4096)
        val wr = 0.40f; val wg = 0.24f; val wb = 0.13f
        val sr = 0.21f; val sg = 0.22f; val sb = 0.24f

        m.addBox(0f, -0.045f, 0.25f, 0.052f, 0.092f, 0.25f, wr, wg, wb, spec = 0.15f)
        m.addBox(0f, -0.010f, 0.04f, 0.058f, 0.068f, 0.24f, sr, sg, sb, spec = 0.7f)
        m.addCylinderZ(0f, 0.018f, -0.34f, 0.040f, 0.042f, 0.56f, 14, sr * 0.92f, sg * 0.92f, sb * 0.92f, spec = 0.65f)
        m.addCylinderZ(0f, 0.018f, -0.66f, 0.014f, 0.014f, 0.12f, 10, sr * 0.7f, sg * 0.7f, sb * 0.7f, spec = 0.8f)
        m.addCylinderY(0f, 0.068f, -0.04f, 0.095f, 0.095f, 0.038f, 18, 0.18f, 0.19f, 0.21f, spec = 0.75f)
        m.addCylinderY(0f, 0.088f, -0.04f, 0.032f, 0.032f, 0.016f, 12, 0.68f, 0.55f, 0.28f, spec = 0.85f)
        m.addBox(0f, 0.062f, -0.59f, 0.008f, 0.018f, 0.012f, sr, sg, sb, spec = 0.7f)
        return m.buildGpuMesh()
    }

    private fun buildRevolver(): GpuMesh {
        val m = MeshBuilder(2048)
        val wr = 0.36f; val wg = 0.20f; val wb = 0.10f
        val sr = 0.28f; val sg = 0.30f; val sb = 0.33f
        m.addBox(0f, -0.055f, 0.08f, 0.030f, 0.090f, 0.044f, wr, wg, wb, spec = 0.2f)
        m.addBox(0f, -0.005f, 0.02f, 0.024f, 0.048f, 0.11f, sr, sg, sb, spec = 0.82f)
        m.addCylinderZ(0f, 0.014f, -0.01f, 0.024f, 0.024f, 0.052f, 12, sr * 1.15f, sg * 1.15f, sb * 1.15f, spec = 0.9f)
        m.addCylinderZ(0f, 0.022f, -0.14f, 0.013f, 0.014f, 0.19f, 8, sr, sg, sb, spec = 0.85f)
        m.addBox(0f, 0.040f, -0.22f, 0.005f, 0.012f, 0.012f, sr, sg, sb, spec = 0.8f)
        return m.buildGpuMesh()
    }

    private fun buildTrenchShotgun(): GpuMesh {
        val m = MeshBuilder(4096)
        val wr = 0.44f; val wg = 0.24f; val wb = 0.12f
        val sr = 0.20f; val sg = 0.22f; val sb = 0.25f

        m.addBox(0f, -0.050f, 0.26f, 0.048f, 0.088f, 0.26f, wr, wg, wb, spec = 0.18f)
        m.addBox(0f, 0.005f, 0.02f, 0.042f, 0.062f, 0.19f, sr * 1.1f, sg * 1.1f, sb * 1.1f, spec = 0.82f)
        m.addCylinderZ(0f, 0.024f, -0.34f, 0.016f, 0.018f, 0.56f, 12, sr, sg, sb, spec = 0.85f)
        m.addCylinderZ(0f, 0.026f, -0.32f, 0.021f, 0.021f, 0.36f, 10, 0.28f, 0.30f, 0.33f, spec = 0.78f)
        m.addCylinderZ(0f, -0.006f, -0.32f, 0.013f, 0.013f, 0.50f, 10, sr * 0.9f, sg * 0.9f, sb * 0.9f, spec = 0.75f)
        m.addCylinderZ(0f, -0.006f, -0.24f, 0.024f, 0.024f, 0.19f, 10, wr * 0.92f, wg * 0.92f, wb * 0.92f, spec = 0.20f)
        m.addBox(0f, -0.012f, -0.58f, 0.022f, 0.028f, 0.04f, sr, sg, sb, spec = 0.7f)
        m.addSphere(0f, 0.044f, -0.60f, 0.005f, 0.005f, 0.005f, 6, 6, 0.85f, 0.72f, 0.28f, spec = 0.95f)
        return m.buildGpuMesh()
    }

    private fun buildMauserC96(): GpuMesh {
        val m = MeshBuilder(2048)
        val wr = 0.42f; val wg = 0.23f; val wb = 0.11f
        val sr = 0.23f; val sg = 0.25f; val sb = 0.28f

        m.addCylinderY(0f, -0.058f, 0.10f, 0.019f, 0.016f, 0.105f, 10, wr, wg, wb, spec = 0.22f)
        m.addBox(0f, -0.032f, -0.04f, 0.025f, 0.068f, 0.046f, sr * 0.9f, sg * 0.9f, sb * 0.9f, spec = 0.75f)
        m.addBox(0f, 0.016f, 0.02f, 0.026f, 0.040f, 0.16f, sr * 1.1f, sg * 1.1f, sb * 1.1f, spec = 0.85f)
        m.addCylinderZ(0f, 0.024f, -0.17f, 0.010f, 0.013f, 0.22f, 10, sr, sg, sb, spec = 0.88f)
        m.addBox(0f, 0.040f, -0.04f, 0.016f, 0.010f, 0.032f, sr, sg, sb, spec = 0.8f)
        m.addBox(0f, 0.038f, -0.27f, 0.004f, 0.012f, 0.010f, sr, sg, sb, spec = 0.8f)
        return m.buildGpuMesh()
    }

    private fun buildStripLmg(): GpuMesh {
        val m = MeshBuilder(4096)
        val wr = 0.38f; val wg = 0.22f; val wb = 0.12f
        val sr = 0.22f; val sg = 0.24f; val sb = 0.26f
        val br = 0.78f; val bg = 0.62f; val bb = 0.28f

        m.addBox(0f, -0.042f, 0.24f, 0.048f, 0.085f, 0.24f, wr, wg, wb, spec = 0.16f)
        m.addBox(0f, 0.008f, 0.02f, 0.056f, 0.064f, 0.24f, sr, sg, sb, spec = 0.75f)
        m.addCylinderZ(0f, 0.020f, -0.38f, 0.016f, 0.018f, 0.64f, 12, sr, sg, sb, spec = 0.82f)
        for (k in 0..3) {
            m.addCylinderZ(0f, 0.020f, -0.15f - k * 0.045f, 0.030f, 0.030f, 0.018f, 12, br, bg, bb, spec = 0.88f)
        }
        m.addBox(0.095f, 0.015f, -0.01f, 0.14f, 0.012f, 0.065f, br, bg, bb, spec = 0.9f)
        m.addBox(0f, 0.048f, -0.66f, 0.006f, 0.016f, 0.010f, sr, sg, sb, spec = 0.75f)
        return m.buildGpuMesh()
    }

    /**
     * NEW 3D WEAPON: Mauser T-Gewehr 1918 Anti-Tank Rifle (massive long barrel + steel bipod)
     */
    private fun buildAntiTankRifle(): GpuMesh {
        val m = MeshBuilder(4096)
        val wr = 0.36f; val wg = 0.20f; val wb = 0.10f
        val sr = 0.18f; val sg = 0.20f; val sb = 0.22f
        val br = 0.76f; val bg = 0.62f; val bb = 0.30f

        m.addBox(0f, -0.055f, 0.29f, 0.054f, 0.092f, 0.28f, wr, wg, wb, spec = 0.18f)
        m.addBox(0f, -0.030f, 0.11f, 0.030f, 0.088f, 0.046f, wr * 0.9f, wg * 0.9f, wb * 0.9f, spec = 0.18f) // pistol grip
        m.addBox(0f, 0.016f, 0.00f, 0.046f, 0.060f, 0.28f, sr * 1.15f, sg * 1.15f, sb * 1.15f, spec = 0.85f)
        // Extra long heavy 13.2mm barrel + muzzle brake
        m.addCylinderZ(0f, 0.024f, -0.50f, 0.018f, 0.026f, 0.92f, 12, sr, sg, sb, spec = 0.9f)
        m.addCylinderZ(0f, 0.024f, -0.96f, 0.028f, 0.028f, 0.06f, 12, br, bg, bb, spec = 0.9f)
        // Folded steel bipod collar
        m.addBox(-0.04f, -0.035f, -0.46f, 0.018f, 0.018f, 0.24f, sr * 0.9f, sg * 0.9f, sb * 0.9f, spec = 0.8f)
        m.addBox(0.04f, -0.035f, -0.46f, 0.018f, 0.018f, 0.24f, sr * 0.9f, sg * 0.9f, sb * 0.9f, spec = 0.8f)
        return m.buildGpuMesh()
    }

    /**
     * NEW 3D WEAPON: Luger P08 Artillery with 32-round Snail Drum Magazine
     */
    private fun buildLugerCarbine(): GpuMesh {
        val m = MeshBuilder(2048)
        val wr = 0.40f; val wg = 0.22f; val wb = 0.11f
        val sr = 0.21f; val sg = 0.23f; val sb = 0.26f

        m.addBox(0f, -0.055f, 0.10f, 0.026f, 0.092f, 0.040f, wr, wg, wb, spec = 0.22f)
        // Iconic snail drum magazine below grip
        m.addCylinderZ(0f, -0.108f, 0.10f, 0.048f, 0.048f, 0.030f, 14, sr * 0.85f, sg * 0.85f, sb * 0.85f, spec = 0.82f)
        // Toggle lock receiver + long Artillery barrel
        m.addBox(0f, 0.018f, 0.03f, 0.024f, 0.038f, 0.15f, sr * 1.15f, sg * 1.15f, sb * 1.15f, spec = 0.88f)
        m.addCylinderZ(0f, 0.026f, -0.16f, 0.009f, 0.012f, 0.25f, 10, sr, sg, sb, spec = 0.9f)
        // Wood shoulder board attachment
        m.addBox(0f, -0.042f, 0.26f, 0.024f, 0.068f, 0.22f, wr * 0.95f, wg * 0.95f, wb * 0.95f, spec = 0.18f)
        return m.buildGpuMesh()
    }

    /**
     * NEW 3D WEAPON: Greek Mannlicher-Schönauer 1903/14 (sleek polished walnut & blued steel)
     */
    private fun buildMannlicherRifle(): GpuMesh {
        val m = MeshBuilder(4096)
        val wr = 0.48f; val wg = 0.28f; val wb = 0.15f
        val sr = 0.18f; val sg = 0.21f; val sb = 0.26f
        val br = 0.80f; val bg = 0.66f; val bb = 0.34f

        m.addBox(0f, -0.052f, 0.27f, 0.044f, 0.082f, 0.27f, wr, wg, wb, spec = 0.26f)
        m.addBox(0f, -0.012f, -0.24f, 0.040f, 0.042f, 0.62f, wr, wg, wb, spec = 0.24f)
        m.addCylinderZ(0f, 0.018f, 0.01f, 0.019f, 0.019f, 0.17f, 12, sr * 1.3f, sg * 1.3f, sb * 1.3f, spec = 0.85f)
        m.addCylinderZ(0f, 0.022f, -0.40f, 0.010f, 0.014f, 0.72f, 12, sr, sg, sb, spec = 0.9f)
        // Brass barrel bands (signature Greek issue finish)
        m.addBox(0f, 0.002f, -0.26f, 0.045f, 0.042f, 0.022f, br, bg, bb, spec = 0.92f)
        m.addBox(0f, 0.002f, -0.52f, 0.044f, 0.040f, 0.026f, br, bg, bb, spec = 0.92f)
        m.addBox(0f, 0.036f, -0.70f, 0.006f, 0.015f, 0.012f, br, bg, bb, spec = 0.9f)
        return m.buildGpuMesh()
    }

    /**
     * NEW 3D WEAPON: Browning BAR M1918 Heavy Automatic Rifle
     */
    private fun buildHeavyBar(): GpuMesh {
        val m = MeshBuilder(4096)
        val wr = 0.39f; val wg = 0.22f; val wb = 0.11f
        val sr = 0.19f; val sg = 0.21f; val sb = 0.23f

        m.addBox(0f, -0.048f, 0.25f, 0.050f, 0.090f, 0.25f, wr, wg, wb, spec = 0.18f)
        m.addBox(0f, 0.010f, 0.02f, 0.056f, 0.068f, 0.28f, sr, sg, sb, spec = 0.8f)
        // Chunky wooden handguard
        m.addBox(0f, -0.010f, -0.26f, 0.056f, 0.052f, 0.26f, wr * 1.05f, wg * 1.05f, wb * 1.05f, spec = 0.18f)
        // 20-round vertical box magazine beneath receiver
        m.addBox(0f, -0.088f, -0.06f, 0.032f, 0.13f, 0.085f, sr * 0.85f, sg * 0.85f, sb * 0.85f, spec = 0.78f)
        // Barrel & lower gas tube
        m.addCylinderZ(0f, 0.024f, -0.44f, 0.014f, 0.016f, 0.62f, 12, sr, sg, sb, spec = 0.86f)
        m.addCylinderZ(0f, -0.002f, -0.36f, 0.011f, 0.011f, 0.42f, 10, sr * 0.9f, sg * 0.9f, sb * 0.9f, spec = 0.8f)
        m.addBox(0f, 0.050f, -0.71f, 0.007f, 0.018f, 0.012f, sr, sg, sb, spec = 0.75f)
        return m.buildGpuMesh()
    }

    private fun buildFirstPersonHands(): GpuMesh {
        val m = MeshBuilder(2048)
        val kr = 0.76f; val kg = 0.58f; val kb = 0.47f
        val cr = 0.46f; val cg = 0.42f; val cb = 0.30f

        m.addBox(-0.07f, -0.11f, -0.10f, 0.068f, 0.068f, 0.22f, cr, cg, cb, spec = 0.05f)
        m.addSphere(-0.02f, -0.035f, -0.22f, 0.036f, 0.030f, 0.046f, 8, 10, kr, kg, kb, spec = 0.12f)
        m.addBox(0.08f, -0.10f, 0.16f, 0.070f, 0.068f, 0.20f, cr, cg, cb, spec = 0.05f)
        m.addSphere(0.036f, -0.032f, 0.085f, 0.034f, 0.032f, 0.046f, 8, 10, kr, kg, kb, spec = 0.12f)
        return m.buildGpuMesh()
    }

    private fun buildSoldierTorso(): GpuMesh {
        val m = MeshBuilder(4096)
        val coat = 0.88f
        val leatherR = 0.42f; val leatherG = 0.27f; val leatherB = 0.15f
        val brassR = 0.82f; val brassG = 0.68f; val brassB = 0.32f

        m.addBox(0f, 1.14f, 0f, 0.42f, 0.50f, 0.25f, coat, coat, coat, spec = 0.06f)
        m.addBox(0f, 0.82f, 0f, 0.45f, 0.22f, 0.27f, coat * 0.92f, coat * 0.92f, coat * 0.92f, spec = 0.05f)
        m.addCylinderY(0f, 1.41f, 0f, 0.11f, 0.10f, 0.08f, 10, coat * 0.85f, coat * 0.85f, coat * 0.85f, spec = 0.05f)
        m.addBox(0f, 0.95f, 0f, 0.44f, 0.065f, 0.265f, leatherR, leatherG, leatherB, spec = 0.25f)
        m.addBox(0f, 0.95f, 0.136f, 0.07f, 0.068f, 0.016f, brassR, brassG, brassB, spec = 0.85f)
        m.addBox(-0.12f, 0.95f, 0.145f, 0.10f, 0.09f, 0.045f, leatherR * 1.1f, leatherG * 1.1f, leatherB * 1.1f, spec = 0.22f)
        m.addBox(0.12f, 0.95f, 0.145f, 0.10f, 0.09f, 0.045f, leatherR * 1.1f, leatherG * 1.1f, leatherB * 1.1f, spec = 0.22f)
        m.addBox(-0.11f, 1.18f, 0.128f, 0.045f, 0.42f, 0.018f, leatherR, leatherG, leatherB, spec = 0.22f)
        m.addBox(0.11f, 1.18f, 0.128f, 0.045f, 0.42f, 0.018f, leatherR, leatherG, leatherB, spec = 0.22f)
        m.addBox(0f, 1.17f, -0.17f, 0.30f, 0.34f, 0.13f, 0.50f, 0.46f, 0.34f, spec = 0.08f)
        m.addCylinderX(0f, 1.37f, -0.16f, 0.058f, 0.34f, 10, 0.56f, 0.52f, 0.42f, spec = 0.06f)
        return m.buildGpuMesh()
    }

    private fun buildSoldierHeadBrodie(): GpuMesh {
        val m = MeshBuilder(2048)
        m.addSphere(0f, 1.54f, 0f, 0.115f, 0.135f, 0.12f, 8, 12, 0.78f, 0.60f, 0.48f, spec = 0.12f)
        m.addBox(0f, 1.51f, 0.118f, 0.072f, 0.018f, 0.018f, 0.24f, 0.18f, 0.14f, spec = 0.05f)
        m.addSphere(0f, 1.60f, 0f, 0.138f, 0.095f, 0.142f, 8, 14, 0.40f, 0.39f, 0.28f, spec = 0.45f, maxPhiRatio = 0.55f)
        m.addCylinderY(0f, 1.60f, 0f, 0.195f, 0.178f, 0.018f, 16, 0.38f, 0.37f, 0.27f, spec = 0.5f)
        return m.buildGpuMesh()
    }

    private fun buildSoldierHeadOttoman(): GpuMesh {
        val m = MeshBuilder(2048)
        m.addSphere(0f, 1.54f, 0f, 0.115f, 0.135f, 0.12f, 8, 12, 0.72f, 0.54f, 0.42f, spec = 0.12f)
        m.addBox(0f, 1.51f, 0.118f, 0.076f, 0.020f, 0.018f, 0.16f, 0.12f, 0.10f, spec = 0.05f)
        m.addCylinderY(0f, 1.64f, 0f, 0.135f, 0.120f, 0.12f, 12, 0.56f, 0.50f, 0.36f, spec = 0.08f)
        m.addSphere(0f, 1.70f, 0f, 0.122f, 0.065f, 0.122f, 6, 12, 0.58f, 0.52f, 0.38f, spec = 0.08f, maxPhiRatio = 0.52f)
        m.addBox(0f, 1.58f, 0.10f, 0.22f, 0.022f, 0.11f, 0.52f, 0.46f, 0.33f, spec = 0.08f)
        m.addBox(0f, 1.64f, 0.132f, 0.032f, 0.032f, 0.012f, 0.86f, 0.72f, 0.30f, spec = 0.9f)
        return m.buildGpuMesh()
    }

    /**
     * Greek Army M1915 Adrian Steel Helmet with signature central comb crest
     */
    private fun buildSoldierHeadGreek(): GpuMesh {
        val m = MeshBuilder(2048)
        m.addSphere(0f, 1.54f, 0f, 0.115f, 0.135f, 0.12f, 8, 12, 0.76f, 0.58f, 0.46f, spec = 0.12f)
        m.addBox(0f, 1.51f, 0.118f, 0.072f, 0.018f, 0.018f, 0.18f, 0.15f, 0.12f, spec = 0.05f)
        val gr = 0.26f; val gg = 0.37f; val gb = 0.50f
        m.addSphere(0f, 1.61f, 0f, 0.132f, 0.115f, 0.138f, 8, 14, gr, gg, gb, spec = 0.62f, maxPhiRatio = 0.56f)
        // Adrian crest comb along the top
        m.addBox(0f, 1.725f, 0f, 0.032f, 0.040f, 0.20f, gr * 1.15f, gg * 1.15f, gb * 1.15f, spec = 0.75f)
        // Slanted front & rear brim
        m.addBox(0f, 1.60f, 0.12f, 0.24f, 0.016f, 0.10f, gr * 0.92f, gg * 0.92f, gb * 0.92f, spec = 0.55f)
        m.addBox(0f, 1.60f, -0.11f, 0.22f, 0.016f, 0.08f, gr * 0.92f, gg * 0.92f, gb * 0.92f, spec = 0.55f)
        // Brass Greek emblem badge
        m.addBox(0f, 1.65f, 0.134f, 0.036f, 0.036f, 0.012f, 0.90f, 0.88f, 0.82f, spec = 0.85f)
        return m.buildGpuMesh()
    }

    /**
     * Historical Commander Cap (Kalpak / Officer Peaked Cap with gold crest & stern mustache)
     */
    private fun buildSoldierHeadCommander(): GpuMesh {
        val m = MeshBuilder(2048)
        m.addSphere(0f, 1.54f, 0f, 0.118f, 0.138f, 0.124f, 8, 12, 0.78f, 0.60f, 0.48f, spec = 0.12f)
        // Stern mustache
        m.addBox(0f, 1.50f, 0.122f, 0.085f, 0.020f, 0.022f, 0.22f, 0.16f, 0.12f, spec = 0.05f)
        // Tall officer Kalpak / dress cap
        m.addCylinderY(0f, 1.67f, 0f, 0.138f, 0.128f, 0.15f, 14, 0.24f, 0.20f, 0.16f, spec = 0.18f)
        m.addBox(0f, 1.61f, 0.118f, 0.20f, 0.020f, 0.09f, 0.12f, 0.12f, 0.14f, spec = 0.72f)
        // Gold commander band & emblem
        m.addCylinderY(0f, 1.61f, 0f, 0.142f, 0.142f, 0.026f, 14, 0.88f, 0.72f, 0.28f, spec = 0.92f)
        m.addBox(0f, 1.68f, 0.138f, 0.044f, 0.044f, 0.016f, 0.95f, 0.80f, 0.30f, spec = 0.96f)
        return m.buildGpuMesh()
    }

    /**
     * NEW 3D ARMOR: Brewster / Steel Plate Cuirass + Shoulder Shields
     */
    private fun buildArmorSteelCuirass(): GpuMesh {
        val m = MeshBuilder(2048)
        val sr = 0.28f; val sg = 0.31f; val sb = 0.34f
        // Front armored chest plate
        m.addBox(0f, 1.18f, 0.142f, 0.38f, 0.38f, 0.040f, sr, sg, sb, spec = 0.85f)
        // Back armored plate
        m.addBox(0f, 1.18f, -0.142f, 0.36f, 0.36f, 0.036f, sr * 0.9f, sg * 0.9f, sb * 0.9f, spec = 0.82f)
        // Lower abdominal tasset strips
        m.addBox(0f, 0.92f, 0.148f, 0.34f, 0.13f, 0.032f, sr * 0.85f, sg * 0.85f, sb * 0.85f, spec = 0.85f)
        // Raised steel neck collar gorget
        m.addBox(0f, 1.41f, 0.125f, 0.24f, 0.085f, 0.036f, sr * 1.1f, sg * 1.1f, sb * 1.1f, spec = 0.9f)
        return m.buildGpuMesh()
    }

    /**
     * NEW 3D ARMOR: Heavy Layered Breastplate + Pauldrons
     */
    private fun buildArmorHeavyBreastplate(): GpuMesh {
        val m = MeshBuilder(2048)
        val sr = 0.24f; val sg = 0.27f; val sb = 0.31f
        val br = 0.78f; val bg = 0.64f; val bb = 0.30f
        m.addBox(0f, 1.17f, 0.145f, 0.40f, 0.40f, 0.046f, sr, sg, sb, spec = 0.88f)
        m.addBox(0f, 1.17f, -0.145f, 0.38f, 0.38f, 0.040f, sr * 0.92f, sg * 0.92f, sb * 0.92f, spec = 0.85f)
        // Armored shoulder pauldrons
        m.addBox(-0.24f, 1.36f, 0f, 0.13f, 0.09f, 0.24f, sr * 1.12f, sg * 1.12f, sb * 1.12f, spec = 0.92f)
        m.addBox(0.24f, 1.36f, 0f, 0.13f, 0.09f, 0.24f, sr * 1.12f, sg * 1.12f, sb * 1.12f, spec = 0.92f)
        // Brass chest trim rivets
        m.addBox(0f, 1.34f, 0.172f, 0.36f, 0.025f, 0.012f, br, bg, bb, spec = 0.95f)
        m.addBox(0f, 1.00f, 0.172f, 0.36f, 0.025f, 0.012f, br, bg, bb, spec = 0.95f)
        return m.buildGpuMesh()
    }

    /**
     * NEW 3D ARMOR/UNIFORM: Officer Gold Epaulettes, Crimson Sash & Medal Rack
     */
    private fun buildArmorOfficerCoat(): GpuMesh {
        val m = MeshBuilder(2048)
        val br = 0.90f; val bg = 0.74f; val bb = 0.28f
        val rdR = 0.78f; val rdG = 0.10f; val rdB = 0.14f
        // Golden fringed shoulder epaulettes
        m.addBox(-0.23f, 1.40f, 0f, 0.14f, 0.048f, 0.14f, br, bg, bb, spec = 0.95f)
        m.addBox(0.23f, 1.40f, 0f, 0.14f, 0.048f, 0.14f, br, bg, bb, spec = 0.95f)
        // Diagonal crimson officer sash
        m.addBox(0f, 0.94f, 0.142f, 0.45f, 0.095f, 0.022f, rdR, rdG, rdB, spec = 0.22f)
        // Medal bar across left chest
        m.addBox(0.11f, 1.24f, 0.138f, 0.12f, 0.045f, 0.014f, br, bg, bb, spec = 0.95f)
        return m.buildGpuMesh()
    }

    /**
     * NEW 3D UNIFORM: Greek Evzone White Cross-belts & Fustanella Trim
     */
    private fun buildArmorEvzoneGear(): GpuMesh {
        val m = MeshBuilder(2048)
        val wR = 0.94f; val wG = 0.93f; val wB = 0.89f
        m.addBox(-0.09f, 1.18f, 0.136f, 0.055f, 0.44f, 0.020f, wR, wG, wB, spec = 0.12f)
        m.addBox(0.09f, 1.18f, 0.136f, 0.055f, 0.44f, 0.020f, wR, wG, wB, spec = 0.12f)
        // White ceremonial fustanella skirt trim around hips
        m.addCylinderY(0f, 0.78f, 0f, 0.27f, 0.22f, 0.24f, 14, wR, wG, wB, spec = 0.08f)
        return m.buildGpuMesh()
    }

    private fun buildSoldierLeg(): GpuMesh {
        val m = MeshBuilder(1024)
        m.addBox(0f, -0.22f, 0f, 0.15f, 0.44f, 0.16f, 0.85f, 0.85f, 0.85f, spec = 0.05f)
        m.addCylinderY(0f, -0.54f, 0f, 0.062f, 0.068f, 0.24f, 10, 0.52f, 0.47f, 0.36f, spec = 0.06f)
        m.addBox(0f, -0.70f, 0.03f, 0.11f, 0.10f, 0.21f, 0.22f, 0.16f, 0.12f, spec = 0.28f)
        return m.buildGpuMesh()
    }

    private fun buildSoldierArm(): GpuMesh {
        val m = MeshBuilder(1024)
        m.addBox(0f, -0.20f, 0f, 0.11f, 0.40f, 0.11f, 0.86f, 0.86f, 0.86f, spec = 0.05f)
        m.addSphere(0f, -0.43f, 0f, 0.05f, 0.06f, 0.05f, 6, 8, 0.76f, 0.58f, 0.46f, spec = 0.12f)
        return m.buildGpuMesh()
    }

    private fun buildWorldRifle(): GpuMesh {
        val m = MeshBuilder(1024)
        m.addBox(0f, 0f, -0.2f, 0.045f, 0.065f, 0.82f, 0.42f, 0.25f, 0.14f, spec = 0.18f)
        m.addCylinderZ(0f, 0.025f, -0.42f, 0.014f, 0.018f, 0.78f, 8, 0.20f, 0.22f, 0.25f, spec = 0.8f)
        return m.buildGpuMesh()
    }

    private fun buildFlagPole(): GpuMesh {
        val m = MeshBuilder(1024)
        m.addCylinderY(0f, 2.35f, 0f, 0.055f, 0.042f, 4.7f, 10, 0.45f, 0.43f, 0.38f, spec = 0.5f)
        m.addSphere(0f, 4.75f, 0f, 0.10f, 0.10f, 0.10f, 6, 8, 0.85f, 0.70f, 0.30f, spec = 0.9f)
        return m.buildGpuMesh()
    }

    private fun buildBritishUnionJackFlag(): GpuMesh {
        val m = MeshBuilder(4096)
        val x0 = 0.05f; val x1 = 1.55f
        val y0 = 3.65f; val y1 = 4.62f
        val cx = (x0 + x1) * 0.5f
        val cy = (y0 + y1) * 0.5f

        val navR = 0.02f; val navG = 0.14f; val navB = 0.42f
        val redR = 0.78f; val redG = 0.07f; val redB = 0.16f
        val whtR = 0.95f; val whtG = 0.95f; val whtB = 0.95f

        m.addBox(cx, cy, 0f, x1 - x0, y1 - y0, 0.020f, navR, navG, navB, spec = 0.06f)

        fun addDoubleSidedQuad(ax: Float, ay: Float, bx: Float, by: Float, cxp: Float, cyp: Float, dx: Float, dy: Float, zOff: Float, r: Float, g: Float, b: Float) {
            m.addQuad(Vec3(ax, ay, zOff), Vec3(bx, by, zOff), Vec3(cxp, cyp, zOff), Vec3(dx, dy, zOff), r, g, b, spec = 0.06f)
            m.addQuad(Vec3(dx, dy, -zOff), Vec3(cxp, cyp, -zOff), Vec3(bx, by, -zOff), Vec3(ax, ay, -zOff), r, g, b, spec = 0.06f)
        }

        val wDiag = 0.11f
        addDoubleSidedQuad(x0, y1 - wDiag, x0 + wDiag * 1.4f, y1, x1, y0 + wDiag, x1 - wDiag * 1.4f, y0, 0.013f, whtR, whtG, whtB)
        addDoubleSidedQuad(x0, y0 + wDiag, x1 - wDiag * 1.4f, y1, x1, y1 - wDiag, x0 + wDiag * 1.4f, y0, 0.013f, whtR, whtG, whtB)

        val rDiag = 0.052f
        addDoubleSidedQuad(x0, y1 - rDiag, x0 + rDiag * 1.4f, y1, x1, y0 + rDiag, x1 - rDiag * 1.4f, y0, 0.016f, redR, redG, redB)
        addDoubleSidedQuad(x0, y0 + rDiag, x1 - rDiag * 1.4f, y1, x1, y1 - rDiag, x0 + rDiag * 1.4f, y0, 0.016f, redR, redG, redB)

        m.addBox(cx, cy, 0f, x1 - x0 + 0.004f, 0.28f, 0.036f, whtR, whtG, whtB, spec = 0.06f)
        m.addBox(cx, cy, 0f, 0.28f, y1 - y0 + 0.004f, 0.036f, whtR, whtG, whtB, spec = 0.06f)
        m.addBox(cx, cy, 0f, x1 - x0 + 0.006f, 0.17f, 0.042f, redR, redG, redB, spec = 0.08f)
        m.addBox(cx, cy, 0f, 0.17f, y1 - y0 + 0.006f, 0.042f, redR, redG, redB, spec = 0.08f)

        return m.buildGpuMesh()
    }

    private fun buildOttomanEmpireFlag(): GpuMesh {
        val m = MeshBuilder(4096)
        val x0 = 0.05f; val x1 = 1.55f
        val y0 = 3.65f; val y1 = 4.62f
        val cx = (x0 + x1) * 0.5f
        val cy = (y0 + y1) * 0.5f

        val redR = 0.86f; val redG = 0.05f; val redB = 0.10f
        val whtR = 0.96f; val whtG = 0.96f; val whtB = 0.96f

        m.addBox(cx, cy, 0f, x1 - x0, y1 - y0, 0.022f, redR, redG, redB, spec = 0.06f)

        val cresX = x0 + (x1 - x0) * 0.40f
        val outerR = 0.25f
        val innerR = 0.19f
        val innerOffX = 0.065f
        val segs = 22
        val startA = 0.52f
        val endA = 2f * PI.toFloat() - 0.52f
        for (i in 0 until segs) {
            val a0 = startA + (endA - startA) * (i.toFloat() / segs)
            val a1 = startA + (endA - startA) * ((i + 1).toFloat() / segs)
            val o0 = Vec3(cresX + cos(a0) * outerR, cy + sin(a0) * outerR, 0.015f)
            val o1 = Vec3(cresX + cos(a1) * outerR, cy + sin(a1) * outerR, 0.015f)
            val i1 = Vec3(cresX + innerOffX + cos(a1) * innerR, cy + sin(a1) * innerR, 0.015f)
            val i0 = Vec3(cresX + innerOffX + cos(a0) * innerR, cy + sin(a0) * innerR, 0.015f)
            m.addQuad(o0, i0, i1, o1, whtR, whtG, whtB, spec = 0.08f)
            m.addQuad(o1.copy(z = -0.015f), i1.copy(z = -0.015f), i0.copy(z = -0.015f), o0.copy(z = -0.015f), whtR, whtG, whtB, spec = 0.08f)
        }

        val starX = cresX + 0.30f
        val starOuter = 0.115f
        val starInner = 0.046f
        for (p in 0 until 5) {
            val aTip = (p * 72f + 18f) * (PI.toFloat() / 180f)
            val aL = ((p * 72f) - 18f) * (PI.toFloat() / 180f)
            val aR = ((p * 72f) + 54f) * (PI.toFloat() / 180f)
            val tip = Vec3(starX + cos(aTip) * starOuter, cy + sin(aTip) * starOuter, 0.016f)
            val left = Vec3(starX + cos(aL) * starInner, cy + sin(aL) * starInner, 0.016f)
            val right = Vec3(starX + cos(aR) * starInner, cy + sin(aR) * starInner, 0.016f)
            val center = Vec3(starX, cy, 0.016f)
            m.addTri(center, left, tip, whtR, whtG, whtB, spec = 0.08f)
            m.addTri(center, tip, right, whtR, whtG, whtB, spec = 0.08f)
            m.addTri(center.copy(z = -0.016f), tip.copy(z = -0.016f), left.copy(z = -0.016f), whtR, whtG, whtB, spec = 0.08f)
            m.addTri(center.copy(z = -0.016f), right.copy(z = -0.016f), tip.copy(z = -0.016f), whtR, whtG, whtB, spec = 0.08f)
        }
        return m.buildGpuMesh()
    }

    /**
     * NEW 3D FLAG: Authentic Flag of Greece (9 blue & white stripes + canton white cross)
     */
    private fun buildGreekFlag(): GpuMesh {
        val m = MeshBuilder(4096)
        val x0 = 0.05f; val x1 = 1.55f
        val y0 = 3.65f; val y1 = 4.62f
        val totalH = y1 - y0
        val stripeH = totalH / 9f
        val cx = (x0 + x1) * 0.5f

        val bR = 0.05f; val bG = 0.37f; val bB = 0.69f
        val wR = 0.96f; val wG = 0.96f; val wB = 0.96f

        for (i in 0 until 9) {
            val isBlue = (i % 2 == 0)
            val sy = y1 - (i + 0.5f) * stripeH
            m.addBox(cx, sy, 0f, x1 - x0, stripeH + 0.002f, 0.020f,
                if (isBlue) bR else wR,
                if (isBlue) bG else wG,
                if (isBlue) bB else wB,
                spec = 0.06f
            )
        }
        // Top-left blue canton with crisp white cross
        val cantonW = stripeH * 5f
        val cantonH = stripeH * 5f
        val cantCx = x0 + cantonW * 0.5f
        val cantCy = y1 - cantonH * 0.5f
        m.addBox(cantCx, cantCy, 0f, cantonW, cantonH, 0.030f, bR, bG, bB, spec = 0.06f)
        m.addBox(cantCx, cantCy, 0f, cantonW + 0.004f, stripeH * 1.05f, 0.038f, wR, wG, wB, spec = 0.08f)
        m.addBox(cantCx, cantCy, 0f, stripeH * 1.05f, cantonH + 0.004f, 0.038f, wR, wG, wB, spec = 0.08f)
        return m.buildGpuMesh()
    }

    /**
     * NEW 3D FLAG: Handheld Surrender White Flag (held high by enemies ready to be taken prisoner!)
     */
    private fun buildWhiteFlagHand(): GpuMesh {
        val m = MeshBuilder(1024)
        // Thin wooden stick raised above soldier's head
        m.addCylinderY(0f, 0.65f, 0f, 0.022f, 0.018f, 1.35f, 8, 0.48f, 0.34f, 0.20f, spec = 0.12f)
        // Crisp bright white waving cloth
        m.addBox(0.32f, 1.12f, 0f, 0.60f, 0.42f, 0.024f, 0.97f, 0.97f, 0.95f, spec = 0.08f)
        return m.buildGpuMesh()
    }

    /**
     * NEW 3D FIELD ARTILLERY CANNON (Static wheeled carriage + gun shield)
     */
    private fun buildCannonCarriage(): GpuMesh {
        val m = MeshBuilder(4096)
        val steelR = 0.26f; val steelG = 0.28f; val steelB = 0.25f
        val woodR = 0.38f; val woodG = 0.26f; val woodB = 0.16f

        // Left & right spoked wooden artillery wheels (radius 0.56)
        for (wx in floatArrayOf(-0.78f, 0.78f)) {
            m.addCylinderX(wx, 0.56f, 0f, 0.56f, 0.12f, 14, woodR, woodG, woodB, spec = 0.16f)
            m.addCylinderX(wx, 0.56f, 0f, 0.15f, 0.20f, 10, steelR, steelG, steelB, spec = 0.72f)
        }
        // Main heavy steel axle
        m.addCylinderX(0f, 0.56f, 0f, 0.08f, 1.72f, 10, steelR, steelG, steelB, spec = 0.75f)
        // Slanted angled steel gun shield
        m.addBox(0f, 0.98f, -0.18f, 1.44f, 0.92f, 0.08f, steelR * 1.1f, steelG * 1.1f, steelB * 1.1f, spec = 0.72f)
        // Rear trail leg resting on the ground
        m.addBox(0f, 0.36f, 0.95f, 0.28f, 0.18f, 2.0f, steelR * 0.9f, steelG * 0.9f, steelB * 0.9f, spec = 0.5f)
        m.addBox(0f, 0.14f, 1.88f, 0.48f, 0.24f, 0.24f, steelR * 0.7f, steelG * 0.7f, steelB * 0.7f, spec = 0.4f)
        // Brass ammo shells crate sitting beside trail
        m.addBox(-1.12f, 0.26f, 0.65f, 0.55f, 0.52f, 0.45f, 0.46f, 0.36f, 0.20f, spec = 0.12f)
        return m.buildGpuMesh()
    }

    /**
     * NEW 3D FIELD ARTILLERY CANNON (Recoiling Barrel + Recoil Recuperator)
     */
    private fun buildCannonBarrel(): GpuMesh {
        val m = MeshBuilder(2048)
        val gunR = 0.22f; val gunG = 0.24f; val gunB = 0.26f
        val brassR = 0.80f; val brassG = 0.64f; val brassB = 0.28f

        // Breech block
        m.addBox(0f, 0.94f, 0.45f, 0.30f, 0.28f, 0.42f, gunR * 1.1f, gunG * 1.1f, gunB * 1.1f, spec = 0.85f)
        // Long main cannon barrel pointing toward -Z
        m.addCylinderZ(0f, 0.94f, -0.82f, 0.11f, 0.15f, 2.45f, 14, gunR, gunG, gunB, spec = 0.88f)
        // Brass reinforcement rings & muzzle lip
        m.addCylinderZ(0f, 0.94f, -0.05f, 0.165f, 0.165f, 0.12f, 14, brassR, brassG, brassB, spec = 0.92f)
        m.addCylinderZ(0f, 0.94f, -1.96f, 0.145f, 0.145f, 0.14f, 14, brassR, brassG, brassB, spec = 0.92f)
        // Under-barrel hydro-pneumatic recoil cylinder
        m.addCylinderZ(0f, 0.74f, -0.45f, 0.085f, 0.085f, 1.35f, 10, gunR * 0.9f, gunG * 0.9f, gunB * 0.9f, spec = 0.8f)
        return m.buildGpuMesh()
    }

    private fun buildSandbagWall(): GpuMesh {
        val m = MeshBuilder(4096)
        for (row in 0 until 3) {
            val y = 0.13f + row * 0.23f
            val offsetX = if (row % 2 == 1) 0.24f else 0f
            for (c in 0 until 4) {
                val x = -0.85f + c * 0.56f + offsetX
                val shade = 0.88f + ((row * 3 + c) % 4) * 0.04f
                m.addSphere(x, y, ((c % 2) * 0.04f - 0.02f), 0.29f, 0.135f, 0.20f, 5, 8, 0.65f * shade, 0.58f * shade, 0.43f * shade, spec = 0.04f)
            }
        }
        return m.buildGpuMesh()
    }

    private fun buildTimberWall(): GpuMesh {
        val m = MeshBuilder(2048)
        val wr = 0.36f; val wg = 0.26f; val wb = 0.16f
        m.addBox(-0.95f, 0.65f, 0f, 0.14f, 1.35f, 0.14f, wr * 0.85f, wg * 0.85f, wb * 0.85f, spec = 0.06f)
        m.addBox(0f, 0.65f, 0f, 0.14f, 1.35f, 0.14f, wr * 0.85f, wg * 0.85f, wb * 0.85f, spec = 0.06f)
        m.addBox(0.95f, 0.65f, 0f, 0.14f, 1.35f, 0.14f, wr * 0.85f, wg * 0.85f, wb * 0.85f, spec = 0.06f)
        for (i in 0 until 5) {
            val shade = 0.90f + (i % 3) * 0.06f
            m.addBox(0f, 0.15f + i * 0.23f, 0.06f, 2.15f, 0.19f, 0.06f, wr * shade, wg * shade, wb * shade, spec = 0.05f)
        }
        return m.buildGpuMesh()
    }

    private fun buildBarbedWire(): GpuMesh {
        val m = MeshBuilder(4096)
        val wr = 0.34f; val wg = 0.25f; val wb = 0.17f
        for (sx in floatArrayOf(-0.95f, 0.95f)) {
            m.addBox(sx, 0.48f, 0f, 0.08f, 1.05f, 0.08f, wr, wg, wb, spec = 0.05f)
            m.addBox(sx, 0.44f, 0.18f, 0.07f, 0.92f, 0.07f, wr * 0.9f, wg * 0.9f, wb * 0.9f, spec = 0.05f)
            m.addBox(sx, 0.44f, -0.18f, 0.07f, 0.92f, 0.07f, wr * 0.9f, wg * 0.9f, wb * 0.9f, spec = 0.05f)
        }
        val ir = 0.36f; val ig = 0.32f; val ib = 0.28f
        for (y in floatArrayOf(0.25f, 0.52f, 0.78f)) {
            m.addCylinderX(0f, y, 0f, 0.015f, 2.2f, 6, ir, ig, ib, spec = 0.55f)
            m.addCylinderX(0f, y - 0.08f, 0.16f, 0.013f, 2.2f, 6, ir, ig, ib, spec = 0.55f)
            m.addCylinderX(0f, y - 0.08f, -0.16f, 0.013f, 2.2f, 6, ir, ig, ib, spec = 0.55f)
        }
        for (k in 0..8) {
            val x = -0.9f + k * 0.22f
            val y = 0.48f + 0.15f * sin(k * 1.4f)
            m.addBox(x, y, 0.12f, 0.03f, 0.28f, 0.03f, ir, ig, ib, spec = 0.6f)
            m.addBox(x + 0.08f, y, -0.12f, 0.03f, 0.28f, 0.03f, ir, ig, ib, spec = 0.6f)
        }
        return m.buildGpuMesh()
    }

    private fun buildStoneRuin(): GpuMesh {
        val m = MeshBuilder(2048)
        val sr = 0.58f; val sg = 0.52f; val sb = 0.42f
        m.addBox(0f, 0.65f, 0f, 2.6f, 1.3f, 0.55f, sr, sg, sb, spec = 0.06f)
        m.addBox(-0.75f, 1.55f, 0f, 1.0f, 0.55f, 0.50f, sr * 0.94f, sg * 0.94f, sb * 0.94f, spec = 0.06f)
        m.addBox(0.85f, 1.45f, 0f, 0.75f, 0.35f, 0.48f, sr * 1.04f, sg * 1.04f, sb * 1.04f, spec = 0.06f)
        m.addBox(-0.3f, 0.25f, 0.32f, 0.65f, 0.45f, 0.35f, sr * 0.82f, sg * 0.84f, sb * 0.78f, spec = 0.05f)
        return m.buildGpuMesh()
    }

    private fun buildSupplyCrate(): GpuMesh {
        val m = MeshBuilder(1024)
        m.addBox(0f, 0.32f, 0f, 0.85f, 0.64f, 0.62f, 0.45f, 0.36f, 0.22f, spec = 0.08f)
        m.addBox(0f, 0.65f, 0f, 0.89f, 0.06f, 0.66f, 0.36f, 0.28f, 0.17f, spec = 0.08f)
        m.addBox(0f, 0.32f, 0f, 0.87f, 0.08f, 0.64f, 0.22f, 0.24f, 0.26f, spec = 0.6f)
        return m.buildGpuMesh()
    }

    private fun buildTroopship(): GpuMesh {
        val m = MeshBuilder(4096)
        m.addBox(0f, 1.2f, 0f, 26f, 2.4f, 6.2f, 0.46f, 0.19f, 0.16f, spec = 0.22f)
        m.addBox(0f, 3.3f, 0f, 27.5f, 2.0f, 6.4f, 0.26f, 0.28f, 0.30f, spec = 0.35f)
        m.addBox(-15.5f, 2.5f, 0f, 4.5f, 3.6f, 3.4f, 0.25f, 0.27f, 0.29f, spec = 0.35f)
        m.addBox(15.2f, 2.4f, 0f, 3.8f, 3.4f, 3.8f, 0.25f, 0.27f, 0.29f, spec = 0.35f)
        m.addBox(0f, 5.2f, 0f, 11.5f, 2.1f, 4.6f, 0.80f, 0.79f, 0.75f, spec = 0.12f)
        m.addBox(-1.5f, 6.8f, 0f, 5.2f, 1.4f, 3.6f, 0.84f, 0.83f, 0.80f, spec = 0.15f)
        m.addCylinderY(-2.0f, 8.2f, 0f, 0.85f, 0.80f, 4.2f, 12, 0.22f, 0.22f, 0.24f, spec = 0.4f)
        m.addCylinderY(2.2f, 8.2f, 0f, 0.85f, 0.80f, 4.2f, 12, 0.22f, 0.22f, 0.24f, spec = 0.4f)
        m.addCylinderY(-9.0f, 9.0f, 0f, 0.20f, 0.10f, 10.5f, 8, 0.42f, 0.35f, 0.25f, spec = 0.15f)
        m.addCylinderY(9.0f, 8.8f, 0f, 0.20f, 0.10f, 10.0f, 8, 0.42f, 0.35f, 0.25f, spec = 0.15f)
        return m.buildGpuMesh()
    }

    private fun buildCityHouseLarge(): GpuMesh {
        val m = MeshBuilder(4096)
        val stR = 0.72f; val stG = 0.64f; val stB = 0.50f
        val wdR = 0.34f; val wdG = 0.23f; val wdB = 0.14f
        val winR = 0.12f; val winG = 0.13f; val winB = 0.15f

        m.addBox(0f, 3.1f, 0f, 6.4f, 6.2f, 5.6f, stR, stG, stB, spec = 0.06f)
        m.addBox(0f, 6.4f, 0f, 6.7f, 0.55f, 5.9f, stR * 0.90f, stG * 0.90f, stB * 0.90f, spec = 0.06f)
        m.addBox(-1.2f, 7.0f, -0.8f, 2.2f, 1.1f, 2.2f, stR * 0.95f, stG * 0.95f, stB * 0.95f, spec = 0.06f)

        for (zSide in floatArrayOf(2.82f, -2.82f)) {
            m.addBox(0f, 1.15f, zSide, 1.25f, 2.3f, 0.10f, wdR, wdG, wdB, spec = 0.12f)
            for (wx in floatArrayOf(-1.8f, 0f, 1.8f)) {
                m.addBox(wx, 4.3f, zSide, 0.85f, 1.25f, 0.10f, winR, winG, winB, spec = 0.3f)
                m.addBox(wx, 5.02f, zSide, 1.05f, 0.16f, 0.16f, wdR, wdG, wdB, spec = 0.1f)
            }
        }
        for (xSide in floatArrayOf(3.22f, -3.22f)) {
            for (wz in floatArrayOf(-1.4f, 1.4f)) {
                m.addBox(xSide, 4.3f, wz, 0.10f, 1.20f, 0.85f, winR, winG, winB, spec = 0.3f)
                m.addBox(xSide, 1.9f, wz, 0.10f, 1.05f, 0.78f, winR, winG, winB, spec = 0.3f)
            }
        }
        m.addBox(0f, 3.15f, 3.15f, 3.2f, 0.22f, 0.85f, wdR * 1.1f, wdG * 1.1f, wdB * 1.1f, spec = 0.08f)
        m.addBox(0f, 3.65f, 3.52f, 3.2f, 0.75f, 0.12f, wdR, wdG, wdB, spec = 0.08f)
        return m.buildGpuMesh()
    }

    /**
     * NEW IZMIR CITY ARCHITECTURE: Aegean Neoclassical Mansion with Terracotta Roof & Blue Shutters
     */
    private fun buildIzmirWaterfrontHouse(): GpuMesh {
        val m = MeshBuilder(4096)
        val wallR = 0.86f; val wallG = 0.82f; val wallB = 0.74f
        val roofR = 0.66f; val roofG = 0.29f; val roofB = 0.20f
        val bluR = 0.16f; val bluG = 0.36f; val bluB = 0.56f

        m.addBox(0f, 3.5f, 0f, 6.2f, 7.0f, 5.4f, wallR, wallG, wallB, spec = 0.1f)
        // Iconic pitched terracotta roof
        m.addBox(0f, 7.25f, 0f, 6.8f, 0.55f, 6.0f, roofR, roofG, roofB, spec = 0.12f)
        m.addBox(0f, 7.75f, 0f, 4.8f, 0.55f, 4.2f, roofR * 0.94f, roofG * 0.94f, roofB * 0.94f, spec = 0.12f)
        // Blue Aegean window shutters on front & back
        for (zSide in floatArrayOf(2.74f, -2.74f)) {
            m.addBox(0f, 1.3f, zSide, 1.3f, 2.6f, 0.12f, 0.26f, 0.20f, 0.14f, spec = 0.15f)
            for (wx in floatArrayOf(-1.8f, 0f, 1.8f)) {
                m.addBox(wx, 4.6f, zSide, 0.90f, 1.35f, 0.10f, 0.12f, 0.16f, 0.20f, spec = 0.3f)
                m.addBox(wx - 0.56f, 4.6f, zSide, 0.26f, 1.35f, 0.12f, bluR, bluG, bluB, spec = 0.15f)
                m.addBox(wx + 0.56f, 4.6f, zSide, 0.26f, 1.35f, 0.12f, bluR, bluG, bluB, spec = 0.15f)
            }
        }
        // Decorative stone balcony facing waterfront
        m.addBox(0f, 3.45f, 3.15f, 3.8f, 0.24f, 0.90f, 0.92f, 0.90f, 0.85f, spec = 0.1f)
        m.addBox(0f, 3.95f, 3.55f, 3.8f, 0.72f, 0.14f, 0.90f, 0.88f, 0.82f, spec = 0.1f)
        return m.buildGpuMesh()
    }

    private fun buildCityHouseBazaar(): GpuMesh {
        val m = MeshBuilder(4096)
        val stR = 0.68f; val stG = 0.56f; val stB = 0.43f
        val trR = 0.58f; val trG = 0.34f; val trB = 0.24f

        m.addBox(0f, 4.0f, 0f, 6.0f, 3.2f, 5.2f, stR, stG, stB, spec = 0.06f)
        m.addBox(-2.4f, 1.2f, 2.1f, 1.0f, 2.4f, 1.0f, stR * 0.92f, stG * 0.92f, stB * 0.92f, spec = 0.06f)
        m.addBox(2.4f, 1.2f, 2.1f, 1.0f, 2.4f, 1.0f, stR * 0.92f, stG * 0.92f, stB * 0.92f, spec = 0.06f)
        m.addBox(0f, 1.2f, -0.8f, 5.8f, 2.4f, 3.4f, stR * 0.86f, stG * 0.86f, stB * 0.86f, spec = 0.06f)
        m.addBox(0f, 2.45f, 2.65f, 6.2f, 0.28f, 1.3f, trR, trG, trB, spec = 0.08f)
        m.addBox(0f, 5.75f, 0f, 6.25f, 0.40f, 5.45f, stR * 0.88f, stG * 0.88f, stB * 0.88f, spec = 0.06f)
        for (wx in floatArrayOf(-1.6f, 0f, 1.6f)) {
            m.addBox(wx, 4.1f, 2.62f, 0.78f, 1.15f, 0.10f, 0.14f, 0.14f, 0.16f, spec = 0.25f)
        }
        return m.buildGpuMesh()
    }

    private fun buildCityTower(): GpuMesh {
        val m = MeshBuilder(4096)
        val stR = 0.74f; val stG = 0.68f; val stB = 0.56f
        m.addBox(0f, 2.2f, 0f, 4.2f, 4.4f, 4.2f, stR * 0.92f, stG * 0.92f, stB * 0.92f, spec = 0.08f)
        m.addBox(0f, 8.2f, 0f, 3.0f, 8.0f, 3.0f, stR, stG, stB, spec = 0.08f)
        m.addBox(0f, 11.8f, 0f, 3.8f, 0.65f, 3.8f, stR * 0.86f, stG * 0.86f, stB * 0.86f, spec = 0.1f)
        for (s in floatArrayOf(1.52f, -1.52f)) {
            m.addBox(0f, 9.8f, s, 1.3f, 1.3f, 0.08f, 0.92f, 0.88f, 0.78f, spec = 0.2f)
            m.addBox(s, 9.8f, 0f, 0.08f, 1.3f, 1.3f, 0.92f, 0.88f, 0.78f, spec = 0.2f)
        }
        m.addSphere(0f, 13.0f, 0f, 1.55f, 1.45f, 1.55f, 8, 14, 0.26f, 0.30f, 0.34f, spec = 0.55f, maxPhiRatio = 0.55f)
        m.addCylinderY(0f, 14.9f, 0f, 0.08f, 0.03f, 1.6f, 8, 0.85f, 0.70f, 0.30f, spec = 0.9f)
        return m.buildGpuMesh()
    }

    private fun buildCityGate(): GpuMesh {
        val m = MeshBuilder(2048)
        val stR = 0.64f; val stG = 0.58f; val stB = 0.48f
        m.addBox(-4.2f, 2.8f, 0f, 3.0f, 5.6f, 3.4f, stR, stG, stB, spec = 0.06f)
        m.addBox(4.2f, 2.8f, 0f, 3.0f, 5.6f, 3.4f, stR, stG, stB, spec = 0.06f)
        m.addBox(0f, 4.6f, 0f, 5.6f, 2.0f, 2.6f, stR * 0.94f, stG * 0.94f, stB * 0.94f, spec = 0.06f)
        for (cx in listOf(-5.0f, -3.4f, -1.6f, 0f, 1.6f, 3.4f, 5.0f)) {
            m.addBox(cx, 5.85f, 1.1f, 0.8f, 0.55f, 0.5f, stR * 0.88f, stG * 0.88f, stB * 0.88f, spec = 0.06f)
        }
        return m.buildGpuMesh()
    }

    private fun buildMarketStall(): GpuMesh {
        val m = MeshBuilder(1024)
        val wr = 0.42f; val wg = 0.28f; val wb = 0.16f
        m.addBox(-1.1f, 1.1f, -0.7f, 0.10f, 2.2f, 0.10f, wr, wg, wb, spec = 0.08f)
        m.addBox(1.1f, 1.1f, -0.7f, 0.10f, 2.2f, 0.10f, wr, wg, wb, spec = 0.08f)
        m.addBox(-1.1f, 1.1f, 0.7f, 0.10f, 2.2f, 0.10f, wr, wg, wb, spec = 0.08f)
        m.addBox(1.1f, 1.1f, 0.7f, 0.10f, 2.2f, 0.10f, wr, wg, wb, spec = 0.08f)
        m.addBox(0f, 2.25f, 0f, 2.5f, 0.10f, 1.8f, 0.76f, 0.34f, 0.22f, spec = 0.05f)
        m.addBox(0f, 0.82f, 0.2f, 2.2f, 0.16f, 0.8f, wr * 1.1f, wg * 1.1f, wb * 1.1f, spec = 0.08f)
        return m.buildGpuMesh()
    }

    private fun buildPalmTree(): GpuMesh {
        val m = MeshBuilder(2048)
        for (i in 0 until 6) {
            m.addCylinderY(i * 0.08f, 0.45f + i * 0.85f, 0f, 0.24f - i * 0.015f, 0.22f - i * 0.015f, 0.90f, 8, 0.44f, 0.33f, 0.22f, spec = 0.06f)
        }
        val topX = 0.40f
        val topY = 5.4f
        for (f in 0 until 7) {
            val a = f * (2f * PI.toFloat() / 7f)
            val dx = cos(a)
            val dz = sin(a)
            m.addQuad(
                Vec3(topX, topY + 0.1f, 0f),
                Vec3(topX + dx * 1.1f - dz * 0.22f, topY + 0.35f, dz * 1.1f + dx * 0.22f),
                Vec3(topX + dx * 2.1f, topY - 0.35f, dz * 2.1f),
                Vec3(topX + dx * 1.1f + dz * 0.22f, topY + 0.35f, dz * 1.1f - dx * 0.22f),
                0.24f, 0.44f, 0.20f, spec = 0.1f
            )
            m.addQuad(
                Vec3(topX + dx * 1.1f + dz * 0.22f, topY + 0.35f, dz * 1.1f - dx * 0.22f),
                Vec3(topX + dx * 2.1f, topY - 0.35f, dz * 2.1f),
                Vec3(topX + dx * 1.1f - dz * 0.22f, topY + 0.35f, dz * 1.1f + dx * 0.22f),
                Vec3(topX, topY + 0.1f, 0f),
                0.20f, 0.38f, 0.16f, spec = 0.1f
            )
        }
        return m.buildGpuMesh()
    }

    private fun buildUnitSphere(): GpuMesh {
        val m = MeshBuilder(1024)
        m.addSphere(0f, 0f, 0f, 1f, 1f, 1f, 6, 8, 1f, 1f, 1f, spec = 0.1f)
        return m.buildGpuMesh()
    }

    private fun buildTracerBeam(): GpuMesh {
        val m = MeshBuilder(512)
        m.addBox(0f, 0f, 0f, 0.04f, 0.04f, 1.6f, 1f, 0.86f, 0.42f, spec = 0.9f)
        return m.buildGpuMesh()
    }

    private fun buildBloodDecal(): GpuMesh {
        val m = MeshBuilder(512)
        m.addCylinderY(0f, 0.03f, 0f, 0.62f, 0.62f, 0.02f, 12, 0.48f, 0.03f, 0.04f, a = 0.88f, spec = 0.65f)
        return m.buildGpuMesh()
    }

    fun release() {
        boltRifleBody.release()
        boltHandle.release()
        smgBody.release()
        lmgBody.release()
        sniperRifleBody.release()
        revolverBody.release()
        trenchShotgunBody.release()
        mauserC96Body.release()
        stripLmgBody.release()
        antiTankRifleBody.release()
        lugerCarbineBody.release()
        mannlicherRifleBody.release()
        heavyBarBody.release()
        fpArms.release()
        soldierTorso.release()
        soldierHeadBrodie.release()
        soldierHeadOttoman.release()
        soldierHeadGreek.release()
        soldierHeadCommander.release()
        armorSteelCuirass.release()
        armorHeavyBreastplate.release()
        armorOfficerCoat.release()
        armorEvzoneGear.release()
        soldierLeg.release()
        soldierArm.release()
        worldRifle.release()
        flagPole.release()
        britishFlagCloth.release()
        ottomanFlagCloth.release()
        greekFlagCloth.release()
        whiteFlagHand.release()
        fieldCannonCarriage.release()
        fieldCannonBarrel.release()
        sandbagWall.release()
        timberWall.release()
        barbedWire.release()
        stoneRuin.release()
        supplyCrate.release()
        troopShip.release()
        cityHouseLarge.release()
        cityHouseBazaar.release()
        izmirWaterfrontHouse.release()
        cityTower.release()
        cityGate.release()
        marketStall.release()
        palmTree.release()
        unitSphere.release()
        tracerBeam.release()
        bloodDecal.release()
    }
}
