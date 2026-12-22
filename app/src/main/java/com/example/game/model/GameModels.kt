package com.example.game.model

enum class GameScreen {
    FACTION_SELECT,
    MAIN_MENU,
    CAMPAIGN,
    CLASS_LOADOUT,
    HISTORICAL_CHARACTERS,
    SHOP,
    SETTINGS,
    BATTLE
}

enum class Faction(
    val id: String,
    val titleRu: String,
    val shortRu: String,
    val subtitleRu: String,
    val armyHeaderRu: String,
    val descriptionRu: String,
    val defaultUniformId: String,
    val defaultHeroId: String,
    val coatColorHex: Long,
    val accentColorHex: Long
) {
    TURKEY(
        id = "turkey",
        titleRu = "Турция (Османская империя)",
        shortRu = "ТУРЦИЯ",
        subtitleRu = "Защитники Галлиполи и Измира",
        armyHeaderRu = "ШТАБ ТУРЕЦКОЙ АРМИИ",
        descriptionRu = "Отстаивайте проливы Дарданеллы, городские кварталы Газы и набережную Измира под командованием Мустафы Кемаля-паши.",
        defaultUniformId = "ottoman_turkish_field",
        defaultHeroId = "mustafa_kemal",
        coatColorHex = 0xFF757054,
        accentColorHex = 0xFFE30A17
    ),
    GREAT_BRITAIN(
        id = "great_britain",
        titleRu = "Великобритания",
        shortRu = "БРИТАНИЯ",
        subtitleRu = "Королевский экспедиционный корпус",
        armyHeaderRu = "ШТАБ БРИТАНСКИХ СИЛ",
        descriptionRu = "Ведите десант и городские штурмы на Восточном фронте с поддержкой корабельной и полевой артиллерии.",
        defaultUniformId = "british_khaki",
        defaultHeroId = "edmund_allenby",
        coatColorHex = 0xFF827553,
        accentColorHex = 0xFF012169
    ),
    GREECE(
        id = "greece",
        titleRu = "Греция",
        shortRu = "ГРЕЦИЯ",
        subtitleRu = "Малоазийский корпус и эвзоны",
        armyHeaderRu = "ШТАБ ГРЕЧЕСКОЙ АРМИИ",
        descriptionRu = "Новая игровая сторона! Сражайтесь за Эгейское побережье и улицы Измира с винтовками Mannlicher-Schönauer и касками Адриана.",
        defaultUniformId = "greek_evzone_khaki",
        defaultHeroId = "nikolaos_plastiras",
        coatColorHex = 0xFF6B7763,
        accentColorHex = 0xFF0D5EAF
    );

    fun defaultOpponent(): Faction = when (this) {
        TURKEY -> GREECE
        GREAT_BRITAIN -> TURKEY
        GREECE -> TURKEY
    }

    companion object {
        fun fromId(id: String): Faction = entries.find { it.id == id } ?: TURKEY
    }
}

enum class WeaponType {
    BOLT_RIFLE,
    TRENCH_SMG,
    LIGHT_MG,
    SCOPED_RIFLE,
    OFFICER_REVOLVER,
    TRENCH_SHOTGUN,
    MAUSER_PISTOL,
    STRIP_LMG,
    ANTI_TANK_RIFLE,
    LUGER_CARBINE,
    MANNLICHER_RIFLE,
    HEAVY_BAR
}

enum class ArmorKind {
    NONE,
    STEEL_CUIRASS,
    HEAVY_BREASTPLATE,
    OFFICER_COAT_ARMOR,
    EVZONE_CEREMONIAL
}

enum class UniformStyle(
    val id: String,
    val titleRu: String,
    val coatColorHex: Long,
    val trouserColorHex: Long,
    val helmetColorHex: Long,
    val descriptionRu: String,
    val armorKind: ArmorKind = ArmorKind.NONE,
    val armorHpBonus: Int = 0,
    val factionTagRu: String = "ОБЩЕЕ",
    val priceStars: Int = 0
) {
    BRITISH_KHAKI(
        id = "british_khaki",
        titleRu = "Британский хаки (1915)",
        coatColorHex = 0xFF827553,
        trouserColorHex = 0xFF706446,
        helmetColorHex = 0xFF5D5740,
        descriptionRu = "Классическая форма Британской империи с каской Броди.",
        armorKind = ArmorKind.NONE,
        armorHpBonus = 0,
        factionTagRu = "БРИТАНИЯ",
        priceStars = 0
    ),
    OTTOMAN_TURKISH_FIELD(
        id = "ottoman_turkish_field",
        titleRu = "Турецкий полевой (кабалак)",
        coatColorHex = 0xFF736D50,
        trouserColorHex = 0xFF5E5840,
        helmetColorHex = 0xFF665A40,
        descriptionRu = "Историческая полевая форма защитников Галлиполи и Измира.",
        armorKind = ArmorKind.NONE,
        armorHpBonus = 5,
        factionTagRu = "ТУРЦИЯ",
        priceStars = 0
    ),
    GREEK_EVZONE_KHAKI(
        id = "greek_evzone_khaki",
        titleRu = "Мундир греческих эвзонов",
        coatColorHex = 0xFF63705E,
        trouserColorHex = 0xFFEDE6D6,
        helmetColorHex = 0xFF3E4E5C,
        descriptionRu = "Особый покрой эвзонов с белыми обмотками и перевязью.",
        armorKind = ArmorKind.EVZONE_CEREMONIAL,
        armorHpBonus = 10,
        factionTagRu = "ГРЕЦИЯ",
        priceStars = 0
    ),
    GALLIPOLI_DESERT(
        id = "gallipoli_desert",
        titleRu = "Песочный корпус АНЗАК",
        coatColorHex = 0xFFA38F68,
        trouserColorHex = 0xFF8C7A56,
        helmetColorHex = 0xFF736548,
        descriptionRu = "Облегчённая пустынная форма для берега Галлиполи и Газы.",
        armorKind = ArmorKind.NONE,
        armorHpBonus = 8,
        factionTagRu = "БРИТАНИЯ",
        priceStars = 110
    ),
    ROYAL_GUARD_SLATE(
        id = "royal_guard_slate",
        titleRu = "Королевский штурмовой",
        coatColorHex = 0xFF4F5961,
        trouserColorHex = 0xFF3E474E,
        helmetColorHex = 0xFF373F45,
        descriptionRu = "Тёмная уличная разгрузка для городских боёв в сумерках.",
        armorKind = ArmorKind.STEEL_CUIRASS,
        armorHpBonus = 20,
        factionTagRu = "ОБЩЕЕ",
        priceStars = 160
    ),
    OFFICER_OLIVE(
        id = "officer_olive",
        titleRu = "Полевой мундир штаба",
        coatColorHex = 0xFF5E694C,
        trouserColorHex = 0xFF4D573E,
        helmetColorHex = 0xFF454D38,
        descriptionRu = "Усиленная шинель командного состава с наплечниками.",
        armorKind = ArmorKind.OFFICER_COAT_ARMOR,
        armorHpBonus = 22,
        factionTagRu = "ОБЩЕЕ",
        priceStars = 200
    ),
    OTTOMAN_HEAVY_ARMOR(
        id = "ottoman_heavy_armor",
        titleRu = "Османский стальной нагрудник",
        coatColorHex = 0xFF645B44,
        trouserColorHex = 0xFF4E4735,
        helmetColorHex = 0xFF3B3832,
        descriptionRu = "Толстая воронёная кираса и наплечные пластины (+45 ОЗ).",
        armorKind = ArmorKind.HEAVY_BREASTPLATE,
        armorHpBonus = 45,
        factionTagRu = "ТУРЦИЯ",
        priceStars = 230
    ),
    GREEK_ADRIAN_ARMOR(
        id = "greek_adrian_armor",
        titleRu = "Доспех элиты (каска Адриана)",
        coatColorHex = 0xFF465C73,
        trouserColorHex = 0xFF394B5E,
        helmetColorHex = 0xFF3A4E66,
        descriptionRu = "Сине-стальная кираса штурмового батальона Греции (+50 ОЗ).",
        armorKind = ArmorKind.HEAVY_BREASTPLATE,
        armorHpBonus = 50,
        factionTagRu = "ГРЕЦИЯ",
        priceStars = 250
    ),
    BREWSTER_CUIRASS(
        id = "brewster_cuirass",
        titleRu = "Бронедоспех Брюстера",
        coatColorHex = 0xFF4A4E52,
        trouserColorHex = 0xFF3B3E42,
        helmetColorHex = 0xFF2D3136,
        descriptionRu = "Тяжёлый стальной панцирь окопного штурмовика (+60 ОЗ).",
        armorKind = ArmorKind.STEEL_CUIRASS,
        armorHpBonus = 60,
        factionTagRu = "БРИТАНИЯ",
        priceStars = 280
    ),
    PASHA_COMMAND_COAT(
        id = "pasha_command_coat",
        titleRu = "Парадная шинель паши",
        coatColorHex = 0xFF4C4332,
        trouserColorHex = 0xFF3A3426,
        helmetColorHex = 0xFF2D2820,
        descriptionRu = "Офицерская броня с золотыми эполетами и алым поясом (+38 ОЗ).",
        armorKind = ArmorKind.OFFICER_COAT_ARMOR,
        armorHpBonus = 38,
        factionTagRu = "ТУРЦИЯ",
        priceStars = 290
    )
}

enum class HeroBonusKind {
    DAMAGE_AND_SURRENDER,
    CANNON_POWER,
    HEALTH_REGEN,
    CAPTURE_SPEED,
    PRISONER_REWARD,
    FAST_RELOAD
}

data class HistoricalCharacter(
    val id: String,
    val nameRu: String,
    val rankRu: String,
    val faction: Faction,
    val frontRu: String,
    val quoteRu: String,
    val bioRu: String,
    val bonusRu: String,
    val bonusKind: HeroBonusKind,
    val uniformId: String
)

data class WeaponSpec(
    val id: String,
    val nameRu: String,
    val subtitleRu: String,
    val type: WeaponType,
    val damage: Int,         // 1..100
    val accuracy: Int,       // 1..100
    val fireRate: Int,       // 1..100
    val range: Int,          // 1..100
    val magazineSize: Int,
    val reserveAmmo: Int,
    val fireIntervalSec: Float,
    val reloadDurationSec: Float,
    val adsFov: Float,
    val baseSpread: Float,
    val isAutomatic: Boolean,
    val pelletCount: Int = 1,
    val priceStars: Int = 0
)

enum class ShopConsumable(
    val id: String,
    val titleRu: String,
    val descriptionRu: String,
    val priceStars: Int
) {
    MEDKIT(
        id = "medkit",
        titleRu = "Полевой бинт (Аптечка)",
        descriptionRu = "Мгновенно восстанавливает +45 ОЗ прямо во время боя.",
        priceStars = 50
    ),
    ARMOR_PLATE(
        id = "armor_plate",
        titleRu = "Нагрудная бронепластина",
        descriptionRu = "+40 к максимальному запасу прочности на следующий бой.",
        priceStars = 85
    ),
    ORDNANCE_PACK(
        id = "ordnance_pack",
        titleRu = "Ящик гранат и патронов",
        descriptionRu = "+60% боезапаса и бонусные снаряды для пушек.",
        priceStars = 75
    )
}

data class PerkSpec(
    val id: String,
    val titleRu: String,
    val effectRu: String
)

enum class SoldierClass(
    val id: String,
    val titleRu: String,
    val categoryRu: String,
    val roleSummaryRu: String,
    val specialAbilityRu: String,
    val specialCooldownSec: Float,
    val maxHealth: Int,
    val moveSpeed: Float,
    val defaultWeaponId: String,
    val altWeaponId: String,
    val extraWeaponIds: List<String> = emptyList(),
    val defaultUniform: UniformStyle
) {
    OFFICER(
        id = "officer",
        titleRu = "ОФИЦЕР",
        categoryRu = "КОМАНДОВАНИЕ",
        roleSummaryRu = "Вызывает залп артиллерии и поднимает отряд свистком. Может брать пленных с бонусом.",
        specialAbilityRu = "АРТОБСТРЕЛ",
        specialCooldownSec = 13f,
        maxHealth = 115,
        moveSpeed = 5.6f,
        defaultWeaponId = "webley_mk6",
        altWeaponId = "mauser_c96",
        extraWeaponIds = listOf("luger_artillery"),
        defaultUniform = UniformStyle.OFFICER_OLIVE
    ),
    RIFLEMAN(
        id = "rifleman",
        titleRu = "СТРЕЛОК",
        categoryRu = "ПЕХОТА",
        roleSummaryRu = "Линейный пехотинец. Точные винтовки SMLE, Mauser M1903 и греческая Mannlicher-Schönauer.",
        specialAbilityRu = "ГРАНАТА MILLS",
        specialCooldownSec = 8.5f,
        maxHealth = 120,
        moveSpeed = 5.5f,
        defaultWeaponId = "lee_enfield",
        altWeaponId = "gewehr_98",
        extraWeaponIds = listOf("mannlicher_1903", "turkish_mauser"),
        defaultUniform = UniformStyle.BRITISH_KHAKI
    ),
    ASSAULT(
        id = "assault",
        titleRu = "ШТУРМОВИК",
        categoryRu = "ГОРОДСКОЙ ШТУРМ",
        roleSummaryRu = "Зачищает узкие улицы Измира и Газы дробовиком, ПП MP-18 или автоматической винтовкой BAR.",
        specialAbilityRu = "ШТУРМ-ГРАНАТА",
        specialCooldownSec = 7f,
        maxHealth = 125,
        moveSpeed = 6.0f,
        defaultWeaponId = "mp18_trench",
        altWeaponId = "winchester_1897",
        extraWeaponIds = listOf("browning_bar"),
        defaultUniform = UniformStyle.BREWSTER_CUIRASS
    ),
    MG_GUNNER(
        id = "mg_gunner",
        titleRu = "ПУЛЕМЁТЧИК",
        categoryRu = "ПОДДЕРЖКА",
        roleSummaryRu = "Подавляет укрепления огнём пулемётов Льюиса, Гочкиса или Browning BAR.",
        specialAbilityRu = "ОСКОЛОЧНЫЙ ЗАЛП",
        specialCooldownSec = 10.5f,
        maxHealth = 140,
        moveSpeed = 4.7f,
        defaultWeaponId = "lewis_gun",
        altWeaponId = "hotchkiss_m1909",
        extraWeaponIds = listOf("browning_bar"),
        defaultUniform = UniformStyle.OTTOMAN_HEAVY_ARMOR
    ),
    ENGINEER(
        id = "engineer",
        titleRu = "ИНЖЕНЕР",
        categoryRu = "АРТИЛЛЕРИСТ",
        roleSummaryRu = "Обслуживает полевые пушки, восстанавливает здоровье и пробивает броню из T-Gewehr.",
        specialAbilityRu = "ПОЛЕВАЯ АПТЕЧКА",
        specialCooldownSec = 10f,
        maxHealth = 130,
        moveSpeed = 5.3f,
        defaultWeaponId = "lee_enfield_carbine",
        altWeaponId = "winchester_1897",
        extraWeaponIds = listOf("t_gewehr_1918"),
        defaultUniform = UniformStyle.ROYAL_GUARD_SLATE
    ),
    SNIPER(
        id = "sniper",
        titleRu = "СНАЙПЕР",
        categoryRu = "РАЗВЕДКА",
        roleSummaryRu = "Оптический прицел 3.5x и противотанковое ружьё для стрельбы с крыш и площадей.",
        specialAbilityRu = "ДЫМОВАЯ ЗАВЕСА",
        specialCooldownSec = 11.5f,
        maxHealth = 100,
        moveSpeed = 5.6f,
        defaultWeaponId = "smle_scoped",
        altWeaponId = "ross_mk3_scoped",
        extraWeaponIds = listOf("t_gewehr_1918"),
        defaultUniform = UniformStyle.GALLIPOLI_DESERT
    )
}

enum class TheatreBiome {
    GALLIPOLI_COAST,
    BASRA_OUTSKIRTS,
    GAZA_CITY,
    JERUSALEM_CITADEL,
    IZMIR_CITY
}

data class CampaignChapter(
    val index: Int,
    val id: String,
    val titleRu: String,
    val dateAndFrontRu: String,
    val theatre: TheatreBiome,
    val subtitleRu: String,
    val storyDispatchRu: String,
    val objectiveTitleRu: String,
    val targetKills: Int,
    val sectorsToCapture: Int,
    val recommendedClass: SoldierClass
)

object GameCatalog {
    val historicalCharacters: List<HistoricalCharacter> = listOf(
        HistoricalCharacter(
            id = "mustafa_kemal",
            nameRu = "Мустафа Кемаль-паша",
            rankRu = "Генерал (позднее Ататюрк)",
            faction = Faction.TURKEY,
            frontRu = "Галлиполи (1915) • Измир (1922)",
            quoteRu = "«Судьба сражения решается решимостью на каждой высоте и улице.»",
            bioRu = "Командир 19-й дивизии в битве за Дарданеллы и главнокомандующий турецкой армией, освободивший Измир.",
            bonusRu = "+15% урон и враги чаще поднимают белый флаг",
            bonusKind = HeroBonusKind.DAMAGE_AND_SURRENDER,
            uniformId = "pasha_command_coat"
        ),
        HistoricalCharacter(
            id = "ismet_pasha",
            nameRu = "Исмет-паша (Инёню)",
            rankRu = "Генерал артиллерии",
            faction = Faction.TURKEY,
            frontRu = "Малая Азия • Сирия",
            quoteRu = "«Огонь полевых пушек ломает любые укрепления.»",
            bioRu = "Выдающийся штабной офицер и военачальник, организовавший оборону и артиллерийские удары при Инёню и Сакарье.",
            bonusRu = "+25% мощь и перезарядка полевых пушек",
            bonusKind = HeroBonusKind.CANNON_POWER,
            uniformId = "ottoman_turkish_field"
        ),
        HistoricalCharacter(
            id = "fevzi_pasha",
            nameRu = "Февзи-паша (Чакмак)",
            rankRu = "Фельдмаршал",
            faction = Faction.TURKEY,
            frontRu = "Палестина • Анатолия",
            quoteRu = "«Дисциплина и стойкость сберегут каждый батальон.»",
            bioRu = "Начальник генерального штаба, прославившийся грамотным снабжением и сохранением боеспособности войск.",
            bonusRu = "+25 ОЗ и ускоренное восстановление",
            bonusKind = HeroBonusKind.HEALTH_REGEN,
            uniformId = "ottoman_heavy_armor"
        ),
        HistoricalCharacter(
            id = "edmund_allenby",
            nameRu = "Эдмунд Алленби",
            rankRu = "Фельдмаршал",
            faction = Faction.GREAT_BRITAIN,
            frontRu = "Газа (1917) • Мегиддо (1918)",
            quoteRu = "«Смелый манёвр по флангу открывает ворота города.»",
            bioRu = "Командующий Египетскими экспедиционными силами, взявший Газу и Иерусалим в ходе наступательной кампании.",
            bonusRu = "+20% скорость захвата секторов и марша",
            bonusKind = HeroBonusKind.CAPTURE_SPEED,
            uniformId = "officer_olive"
        ),
        HistoricalCharacter(
            id = "ian_hamilton",
            nameRu = "Ян Гамильтон",
            rankRu = "Генерал экспедиционных сил",
            faction = Faction.GREAT_BRITAIN,
            frontRu = "Дарданеллы • Галлиполи",
            quoteRu = "«Орудия флота и батареи прикроют наш десант.»",
            bioRu = "Главнокомандующий Средиземноморским экспедиционным корпусом во время высадки на мысе Геллес.",
            bonusRu = "+25% урон пушек и артобстрела",
            bonusKind = HeroBonusKind.CANNON_POWER,
            uniformId = "british_khaki"
        ),
        HistoricalCharacter(
            id = "lawrence_arabia",
            nameRu = "Т. Э. Лоуренс",
            rankRu = "Подполковник разведки",
            faction = Faction.GREAT_BRITAIN,
            frontRu = "Аравия • Сирия",
            quoteRu = "«Живой пленный ценнее десяти потерянных гильз.»",
            bioRu = "Британский офицер и стратег партизанской войны, активно применявший внезапные налёты и захват гарнизонов.",
            bonusRu = "+45% звёзд за каждого пленного",
            bonusKind = HeroBonusKind.PRISONER_REWARD,
            uniformId = "gallipoli_desert"
        ),
        HistoricalCharacter(
            id = "eleftherios_venizelos",
            nameRu = "Элефтериос Венизелос",
            rankRu = "Глава правительства и лидер штаба",
            faction = Faction.GREECE,
            frontRu = "Салоники • Смирна (Измир)",
            quoteRu = "«Единство армии — ключ к успеху на Эгейском берегу.»",
            bioRu = "Политический и стратегический лидер Греции, организовавший участие греческих корпусов в кампаниях 1917–1922 годов.",
            bonusRu = "+35% звёзд за победу и пленных",
            bonusKind = HeroBonusKind.PRISONER_REWARD,
            uniformId = "greek_adrian_armor"
        ),
        HistoricalCharacter(
            id = "nikolaos_plastiras",
            nameRu = "Николаос Пластирас",
            rankRu = "Полковник 5/42 полка эвзонов",
            faction = Faction.GREECE,
            frontRu = "Малая Азия • Измир",
            quoteRu = "«Эвзоны не отступают со своих рубежей!»",
            bioRu = "Один из самых известных командиров эвзонов, прозванный «Чёрным всадником» за смелость в уличных боях.",
            bonusRu = "+15% урон и повышенный шанс сдачи врагов",
            bonusKind = HeroBonusKind.DAMAGE_AND_SURRENDER,
            uniformId = "greek_evzone_khaki"
        ),
        HistoricalCharacter(
            id = "georgios_kondylis",
            nameRu = "Георгиос Кондилис",
            rankRu = "Генерал пехоты",
            faction = Faction.GREECE,
            frontRu = "Салоникский фронт • Анатолия",
            quoteRu = "«Скорость перезарядки и натиск решают всё.»",
            bioRu = "Решительный греческий военачальник, участвовавший в прорыве Македонского фронта и боях в Малой Азии.",
            bonusRu = "+20% скорость перезарядки и +15 ОЗ",
            bonusKind = HeroBonusKind.FAST_RELOAD,
            uniformId = "greek_adrian_armor"
        )
    )

    fun heroesForFaction(faction: Faction): List<HistoricalCharacter> =
        historicalCharacters.filter { it.faction == faction }

    fun heroById(id: String): HistoricalCharacter =
        historicalCharacters.find { it.id == id } ?: historicalCharacters.first()

    val weapons: Map<String, WeaponSpec> = listOf(
        WeaponSpec(
            id = "lee_enfield",
            nameRu = "SMLE Mk III (Ли-Энфилд)",
            subtitleRu = "Британская винтовка .303, 10 патр.",
            type = WeaponType.BOLT_RIFLE,
            damage = 84,
            accuracy = 90,
            fireRate = 48,
            range = 88,
            magazineSize = 10,
            reserveAmmo = 60,
            fireIntervalSec = 0.66f,
            reloadDurationSec = 1.9f,
            adsFov = 39f,
            baseSpread = 0.004f,
            isAutomatic = false,
            priceStars = 0
        ),
        WeaponSpec(
            id = "turkish_mauser",
            nameRu = "Turkish Mauser M1903",
            subtitleRu = "Турецкая винтовка 7.65 мм (Галлиполи)",
            type = WeaponType.BOLT_RIFLE,
            damage = 90,
            accuracy = 93,
            fireRate = 44,
            range = 92,
            magazineSize = 5,
            reserveAmmo = 55,
            fireIntervalSec = 0.70f,
            reloadDurationSec = 1.8f,
            adsFov = 37f,
            baseSpread = 0.003f,
            isAutomatic = false,
            priceStars = 120
        ),
        WeaponSpec(
            id = "mannlicher_1903",
            nameRu = "Mannlicher-Schönauer 1903/14",
            subtitleRu = "Греческая винтовка 6.5 мм (ротор. магазин)",
            type = WeaponType.MANNLICHER_RIFLE,
            damage = 88,
            accuracy = 95,
            fireRate = 52,
            range = 90,
            magazineSize = 5,
            reserveAmmo = 60,
            fireIntervalSec = 0.58f,
            reloadDurationSec = 1.65f,
            adsFov = 36f,
            baseSpread = 0.0028f,
            isAutomatic = false,
            priceStars = 135
        ),
        WeaponSpec(
            id = "gewehr_98",
            nameRu = "Mauser Gewehr 98",
            subtitleRu = "Длинноствольная винтовка 7.92 мм",
            type = WeaponType.BOLT_RIFLE,
            damage = 94,
            accuracy = 94,
            fireRate = 38,
            range = 94,
            magazineSize = 5,
            reserveAmmo = 45,
            fireIntervalSec = 0.78f,
            reloadDurationSec = 1.85f,
            adsFov = 36f,
            baseSpread = 0.003f,
            isAutomatic = false,
            priceStars = 150
        ),
        WeaponSpec(
            id = "lee_enfield_carbine",
            nameRu = "SMLE Карабин сапёра",
            subtitleRu = "Укороченный окопный карабин",
            type = WeaponType.BOLT_RIFLE,
            damage = 76,
            accuracy = 83,
            fireRate = 54,
            range = 74,
            magazineSize = 10,
            reserveAmmo = 50,
            fireIntervalSec = 0.56f,
            reloadDurationSec = 1.65f,
            adsFov = 42f,
            baseSpread = 0.006f,
            isAutomatic = false,
            priceStars = 0
        ),
        WeaponSpec(
            id = "mp18_trench",
            nameRu = "MP-18 Траншейный",
            subtitleRu = "Пистолет-пулемёт 9 мм, 32 патр.",
            type = WeaponType.TRENCH_SMG,
            damage = 35,
            accuracy = 64,
            fireRate = 88,
            range = 44,
            magazineSize = 32,
            reserveAmmo = 160,
            fireIntervalSec = 0.11f,
            reloadDurationSec = 2.0f,
            adsFov = 48f,
            baseSpread = 0.022f,
            isAutomatic = true,
            priceStars = 0
        ),
        WeaponSpec(
            id = "winchester_1897",
            nameRu = "Winchester M1897 «Окопная метла»",
            subtitleRu = "Помповый дробовик (6 картечин)",
            type = WeaponType.TRENCH_SHOTGUN,
            damage = 28,
            accuracy = 52,
            fireRate = 50,
            range = 34,
            magazineSize = 6,
            reserveAmmo = 36,
            fireIntervalSec = 0.65f,
            reloadDurationSec = 2.1f,
            adsFov = 52f,
            baseSpread = 0.068f,
            isAutomatic = false,
            pelletCount = 6,
            priceStars = 180
        ),
        WeaponSpec(
            id = "browning_bar",
            nameRu = "Browning BAR M1918",
            subtitleRu = "Тяжёлая автоматическая винтовка .30-06",
            type = WeaponType.HEAVY_BAR,
            damage = 62,
            accuracy = 80,
            fireRate = 74,
            range = 82,
            magazineSize = 20,
            reserveAmmo = 140,
            fireIntervalSec = 0.16f,
            reloadDurationSec = 2.1f,
            adsFov = 42f,
            baseSpread = 0.012f,
            isAutomatic = true,
            priceStars = 270
        ),
        WeaponSpec(
            id = "lewis_gun",
            nameRu = "Пулемёт Льюиса Mk I",
            subtitleRu = "Британский ручной пулемёт, 47 патр.",
            type = WeaponType.LIGHT_MG,
            damage = 44,
            accuracy = 72,
            fireRate = 80,
            range = 74,
            magazineSize = 47,
            reserveAmmo = 188,
            fireIntervalSec = 0.14f,
            reloadDurationSec = 2.5f,
            adsFov = 44f,
            baseSpread = 0.017f,
            isAutomatic = true,
            priceStars = 0
        ),
        WeaponSpec(
            id = "hotchkiss_m1909",
            nameRu = "Hotchkiss M1909",
            subtitleRu = "Ленточный пулемёт с радиатором",
            type = WeaponType.STRIP_LMG,
            damage = 54,
            accuracy = 78,
            fireRate = 70,
            range = 82,
            magazineSize = 30,
            reserveAmmo = 180,
            fireIntervalSec = 0.17f,
            reloadDurationSec = 2.2f,
            adsFov = 42f,
            baseSpread = 0.013f,
            isAutomatic = true,
            priceStars = 230
        ),
        WeaponSpec(
            id = "smle_scoped",
            nameRu = "SMLE Снайперская",
            subtitleRu = "Винтовка с оптикой 3.5x",
            type = WeaponType.SCOPED_RIFLE,
            damage = 100,
            accuracy = 98,
            fireRate = 32,
            range = 98,
            magazineSize = 5,
            reserveAmmo = 35,
            fireIntervalSec = 0.96f,
            reloadDurationSec = 2.1f,
            adsFov = 19f,
            baseSpread = 0.001f,
            isAutomatic = false,
            priceStars = 0
        ),
        WeaponSpec(
            id = "ross_mk3_scoped",
            nameRu = "Ross Mk III (Оптика)",
            subtitleRu = "Канадская снайперская винтовка",
            type = WeaponType.SCOPED_RIFLE,
            damage = 115,
            accuracy = 100,
            fireRate = 40,
            range = 100,
            magazineSize = 5,
            reserveAmmo = 40,
            fireIntervalSec = 0.78f,
            reloadDurationSec = 1.95f,
            adsFov = 17f,
            baseSpread = 0.0008f,
            isAutomatic = false,
            priceStars = 260
        ),
        WeaponSpec(
            id = "t_gewehr_1918",
            nameRu = "Mauser T-Gewehr 1918",
            subtitleRu = "Противотанковое ружьё 13.2 мм (бронебойное)",
            type = WeaponType.ANTI_TANK_RIFLE,
            damage = 165,
            accuracy = 92,
            fireRate = 22,
            range = 100,
            magazineSize = 3,
            reserveAmmo = 24,
            fireIntervalSec = 1.25f,
            reloadDurationSec = 2.4f,
            adsFov = 32f,
            baseSpread = 0.002f,
            isAutomatic = false,
            priceStars = 320
        ),
        WeaponSpec(
            id = "webley_mk6",
            nameRu = "Webley Mk VI",
            subtitleRu = "Британский револьвер .455",
            type = WeaponType.OFFICER_REVOLVER,
            damage = 64,
            accuracy = 78,
            fireRate = 62,
            range = 48,
            magazineSize = 6,
            reserveAmmo = 48,
            fireIntervalSec = 0.34f,
            reloadDurationSec = 1.55f,
            adsFov = 48f,
            baseSpread = 0.010f,
            isAutomatic = false,
            priceStars = 0
        ),
        WeaponSpec(
            id = "mauser_c96",
            nameRu = "Mauser C96 (Кобура-приклад)",
            subtitleRu = "Полуавтоматический пистолет-карабин",
            type = WeaponType.MAUSER_PISTOL,
            damage = 58,
            accuracy = 84,
            fireRate = 76,
            range = 60,
            magazineSize = 10,
            reserveAmmo = 70,
            fireIntervalSec = 0.22f,
            reloadDurationSec = 1.5f,
            adsFov = 45f,
            baseSpread = 0.008f,
            isAutomatic = false,
            priceStars = 140
        ),
        WeaponSpec(
            id = "luger_artillery",
            nameRu = "Luger P08 Artillery",
            subtitleRu = "Длинный ствол и барабан «улитка» 32 патр.",
            type = WeaponType.LUGER_CARBINE,
            damage = 48,
            accuracy = 82,
            fireRate = 84,
            range = 58,
            magazineSize = 32,
            reserveAmmo = 128,
            fireIntervalSec = 0.16f,
            reloadDurationSec = 1.9f,
            adsFov = 46f,
            baseSpread = 0.011f,
            isAutomatic = true,
            priceStars = 210
        )
    ).associateBy { it.id }

    val perks: List<PerkSpec> = listOf(
        PerkSpec("hardened", "Закалённый боец", "+15% сопротивления осколкам"),
        PerkSpec("fast_bolt", "Быстрый затвор", "+20% скорость перезарядки"),
        PerkSpec("steady_aim", "Стальные нервы", "Меньше отдача при стрельбе"),
        PerkSpec("eagle_eye", "Орлиный глаз", "Улучшенная точность прицеливания"),
        PerkSpec("field_medic", "Санитарная сумка", "Автовосстановление в укрытии"),
        PerkSpec("bayonet_charge", "Штыковой бросок", "+10% скорость рывка в атаку")
    )

    val chapters: List<CampaignChapter> = listOf(
        CampaignChapter(
            index = 0,
            id = "gallipoli_1915",
            titleRu = "ГЛАВА I: ВЫСАДКА НА ГАЛЛИПОЛИ",
            dateAndFrontRu = "Апрель 1915 • Дарданелльский фронт",
            theatre = TheatreBiome.GALLIPOLI_COAST,
            subtitleRu = "Береговые окопы, пушки и десантный пароход",
            storyDispatchRu = "Транспортный пароход дымит на рейде за спиной. Скалистые высоты удерживают батареи с полевыми пушками. Пробейтесь через колючую проволоку и поднимите флаг своей державы!",
            objectiveTitleRu = "Захватить береговые позиции и использовать пушки",
            targetKills = 12,
            sectorsToCapture = 2,
            recommendedClass = SoldierClass.RIFLEMAN
        ),
        CampaignChapter(
            index = 1,
            id = "basra_1916",
            titleRu = "ГЛАВА II: ПРИГОРОД КУТ-ЭЛЬ-АМАРЫ",
            dateAndFrontRu = "Март 1916 • Месопотамский фронт",
            theatre = TheatreBiome.BASRA_OUTSKIRTS,
            subtitleRu = "Глинобитные укрепления и пальмовые рощи",
            storyDispatchRu = "Жара Месопотамии и плотный огонь пехоты сковали наступление вдоль берега. Займите передовые постройки, подавите сопротивление из пушек и берите сдавшихся в плен.",
            objectiveTitleRu = "Очистить окраину и занять оба сектора",
            targetKills = 15,
            sectorsToCapture = 2,
            recommendedClass = SoldierClass.MG_GUNNER
        ),
        CampaignChapter(
            index = 2,
            id = "gaza_city_1917",
            titleRu = "ГЛАВА III: УЛИЧНЫЕ БОИ В ГАЗЕ",
            dateAndFrontRu = "Ноябрь 1917 • Городской штурм",
            theatre = TheatreBiome.GAZA_CITY,
            subtitleRu = "Сражение за город: базар, улицы и башня",
            storyDispatchRu = "Бой перешёл в густую городскую застройку! Стрелки укрылись на перекрёстках, за баррикадами из мешков и у рыночной площади. Продвигайтесь по улицам и поднимите свой флаг над городом!",
            objectiveTitleRu = "Занять рыночную площадь, центр и башню",
            targetKills = 18,
            sectorsToCapture = 3,
            recommendedClass = SoldierClass.ASSAULT
        ),
        CampaignChapter(
            index = 3,
            id = "jerusalem_1918",
            titleRu = "ГЛАВА IV: ЦИТАДЕЛЬ МЕГИДДО",
            dateAndFrontRu = "Сентябрь 1918 • Каменная крепость",
            theatre = TheatreBiome.JERUSALEM_CITADEL,
            subtitleRu = "Штурм древнего города-крепости и ворот",
            storyDispatchRu = "Древние каменные кварталы, арочные галереи и главная площадь крепости стали оплотом штаба. Подавите орудийные батареи и берите гарнизон в плен при белом флаге!",
            objectiveTitleRu = "Захватить все 3 квартала и цитадель",
            targetKills = 20,
            sectorsToCapture = 3,
            recommendedClass = SoldierClass.OFFICER
        ),
        CampaignChapter(
            index = 4,
            id = "izmir_1922",
            titleRu = "ГЛАВА V: ИЗМИР — НАБЕРЕЖНАЯ КОРДОН",
            dateAndFrontRu = "Сентябрь 1922 • Эгейское побережье",
            theatre = TheatreBiome.IZMIR_CITY,
            subtitleRu = "Новый город: морской проспект, площадь Конак и порт",
            storyDispatchRu = "Солнечная набережная Кордон, особняки на берегу Эгейского моря и знаменитая часовая башня Конак стали ареной решающего городского сражения. Разверните пушки на площади, тесните вражеские кварталы и принимайте капитуляцию!",
            objectiveTitleRu = "Занять набережную, рынок и площадь Конак",
            targetKills = 22,
            sectorsToCapture = 3,
            recommendedClass = SoldierClass.ASSAULT
        )
    )
}
