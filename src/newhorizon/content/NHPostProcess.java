package newhorizon.content;


import newhorizon.expand.bullets.behavior.basic.*;
import newhorizon.expand.bullets.behavior.laser.*;
import newhorizon.expand.bullets.behavior.point.*;
import newhorizon.expand.bullets.behavior.common.*;
import newhorizon.expand.bullets.drawer.*;
import newhorizon.expand.bullets.trail.*;
import newhorizon.expand.bullets.type.*;
import newhorizon.expand.bullets.behavior.basic.*;
import newhorizon.expand.bullets.behavior.laser.*;
import newhorizon.expand.bullets.behavior.point.*;
import newhorizon.expand.bullets.behavior.common.*;
import newhorizon.content.bullets.VanillaTurretBullets;
import newhorizon.content.units.AirUnitTypes;
import newhorizon.content.units.AncientUnitTypes;
import newhorizon.content.units.NavyUnitTypes;

import arc.Events;
import arc.func.Cons;
import arc.func.Intc;
import arc.graphics.Color;
import arc.math.Mathf;
import arc.math.Rand;
import arc.struct.ObjectMap;
import arc.struct.Queue;
import arc.struct.Seq;
import arc.util.Log;
import arc.util.Structs;
import arc.util.Time;
import arc.util.io.Reads;
import mindustry.Vars;
import mindustry.content.*;
import mindustry.ctype.Content;
import mindustry.ctype.UnlockableContent;
import mindustry.entities.Units;
import mindustry.entities.abilities.ShieldArcAbility;
import mindustry.entities.bullet.*;
import mindustry.entities.effect.MultiEffect;
import mindustry.entities.effect.ParticleEffect;
import mindustry.entities.units.BuildPlan;
import mindustry.game.EventType.BlockDestroyEvent;
import mindustry.game.SpawnGroup;
import mindustry.game.Teams;
import mindustry.game.Waves;
import mindustry.gen.BlockUnitUnit;
import mindustry.gen.BlockUnitc;
import mindustry.gen.Building;
import mindustry.gen.Player;
import mindustry.gen.Sounds;
import mindustry.gen.Teamc;
import mindustry.gen.Unit;
import mindustry.logic.LAccess;
import mindustry.type.Item;
import mindustry.type.ItemStack;
import mindustry.type.Liquid;
import mindustry.type.UnitType;
import mindustry.world.Block;
import mindustry.world.Build;
import mindustry.world.Tile;
import mindustry.world.blocks.ConstructBlock;
import mindustry.world.blocks.defense.turrets.*;
import mindustry.world.blocks.logic.*;
import mindustry.world.blocks.power.ThermalGenerator;
import mindustry.world.blocks.production.*;
import mindustry.world.blocks.storage.CoreBlock;
import mindustry.world.consumers.ConsumeCoolant;
import mindustry.world.consumers.ConsumeItemFilter;
import mindustry.world.consumers.ConsumeLiquid;
import mindustry.world.consumers.ConsumePower;
import mindustry.world.meta.*;
import newhorizon.NHSetting;
import newhorizon.content.units.GroundUnitTypes;
import newhorizon.expand.ability.passive.PassiveShield;
import newhorizon.expand.logic.cutscene.ExtendedCutsceneZoom;

import java.lang.reflect.Field;
import java.util.Objects;

import static mindustry.Vars.content;
import static mindustry.content.UnitTypes.*;

public class NHPostProcess {
    public static final Seq<SpawnGroup> modSpawnGroup = new Seq<>();
    public static final Seq<Color> validColor = new Seq<>();

    private static final Seq<TechTree.TechNode> tmpVanillaNode = new Seq<>();
    private static final Seq<TechTree.TechNode> tmpCreatedNode = new Seq<>();

    public static void load() {
        {
            modSpawnGroup.addAll(
                    new SpawnGroup(GroundUnitTypes.origin) {{
                        end = 12;
                        unitScaling = 2f;
                        max = 30;
                    }},

                    new SpawnGroup(AirUnitTypes.assaulter) {{
                        begin = 4;
                        end = 13;
                        unitAmount = 1;
                        unitScaling = 1.25f;
                    }},

                    new SpawnGroup(AirUnitTypes.sharp) {{
                        begin = 6;
                        end = 16;
                        unitScaling = 1f;
                    }},

                    new SpawnGroup(GroundUnitTypes.origin) {{
                        begin = 11;
                        unitScaling = 1.7f;
                        spacing = 2;
                        max = 4;
                        shieldScaling = 25f;
                    }},

                    new SpawnGroup(GroundUnitTypes.thynomo) {{
                        begin = 16;
                        spacing = 3;
                        unitScaling = 0.5f;
                        max = 25;
                    }},

                    new SpawnGroup(GroundUnitTypes.origin) {{
                        begin = 12;
                        unitScaling = 1;
                        unitAmount = 4;
                        spacing = 2;
                        shieldScaling = 20f;
                        max = 14;
                    }},

                    new SpawnGroup(GroundUnitTypes.thynomo) {{
                        begin = 28;
                        spacing = 3;
                        unitScaling = 1;
                        end = 40;
                        shieldScaling = 20f;
                    }},

                    new SpawnGroup(GroundUnitTypes.aliotiat) {{
                        begin = 35;
                        spacing = 3;
                        unitScaling = 1;
                        max = 18;
                        shieldScaling = 30f;
                        shields = 100;
                    }},

                    new SpawnGroup(GroundUnitTypes.aliotiat) {{
                        begin = 40;
                        spacing = 3;
                        unitScaling = 1;
                        max = 15;
                        shieldScaling = 50f;
                        shields = 150;
                        effect = StatusEffects.overdrive;
                    }},

                    new SpawnGroup(AirUnitTypes.sharp) {{
                        begin = 16;
                        unitScaling = 1;
                        spacing = 2;
                        shieldScaling = 20f;
                        max = 20;
                    }},

                    new SpawnGroup(AirUnitTypes.warper) {{
                        begin = 40;
                        end = 80;
                        spacing = 5;
                        unitAmount = 2;
                        unitScaling = 2;
                        max = 20;
                        shieldScaling = 30;
                        effect = StatusEffects.overdrive;
                    }},

                    new SpawnGroup(AirUnitTypes.branch) {{
                        begin = 35;
                        spacing = 3;
                        unitAmount = 4;
                        effect = StatusEffects.overdrive;
                        items = new ItemStack(NHItems.thermoCorePositive, 60);
                        end = 60;
                    }},

                    new SpawnGroup(AirUnitTypes.branch) {{
                        begin = 8;
                        spacing = 3;
                        unitAmount = 4;
                        effect = StatusEffects.overdrive;
                        items = new ItemStack(NHItems.thermoCorePositive, 100);
                        end = 130;
                        max = 30;
                    }},

                    new SpawnGroup(AirUnitTypes.warper) {{
                        begin = 30;
                        unitAmount = 2;
                        spacing = 2;
                        unitScaling = 2;
                        shieldScaling = 20;
                    }},

                    new SpawnGroup(GroundUnitTypes.tarlidor) {{
                        begin = 35;
                        unitAmount = 1;
                        unitScaling = 1;
                        spacing = 6;
                        shieldScaling = 80f;
                    }},

                    new SpawnGroup(GroundUnitTypes.annihilation) {{
                        begin = 65;
                        unitAmount = 1;
                        unitScaling = 1;
                        spacing = 6;
                        shields = 2000;
                        shieldScaling = 800f;
                    }},

                    new SpawnGroup(AncientUnitTypes.laugra) {{
                        begin = 75;
                        unitAmount = 2;
                        unitScaling = 1;
                        spacing = 12;
                        shieldScaling = 600f;
                        effect = StatusEffects.boss;
                    }},

                    new SpawnGroup(AncientUnitTypes.macrophage) {{
                        begin = 75;
                        unitAmount = 2;
                        unitScaling = 0.5f;
                        spacing = 5;
                        shieldScaling = 500f;
                        shields = 1200;
                        effect = NHStatusEffects.quantization;
                    }},

                    new SpawnGroup(AncientUnitTypes.laugra) {{
                        begin = 105;
                        unitAmount = 1;
                        unitScaling = 0.7f;
                        spacing = 4;
                        shieldScaling = 200f;
                        effect = NHStatusEffects.overphased;
                    }},

                    new SpawnGroup(GroundUnitTypes.sin) {{
                        begin = 110;
                        unitAmount = 1;
                        unitScaling = 1;
                        spacing = 10;
                        shieldScaling = 30f;
                    }},

                    new SpawnGroup(AirUnitTypes.hurricane) {{
                        begin = 105;
                        unitAmount = 1;
                        unitScaling = 1;
                        spacing = 10;
                        shieldScaling = 300f;
                    }},

                    new SpawnGroup(AirUnitTypes.anvil) {{
                        begin = 70;
                        unitAmount = 1;
                        unitScaling = 1;
                        spacing = 15;
                        shieldScaling = 30f;
                        shields = 300;
                    }},

                    new SpawnGroup(AirUnitTypes.guardian) {{
                        begin = 75;
                        unitAmount = 1;
                        unitScaling = 1;
                        spacing = 20;
                        shieldScaling = 30f;
                        shields = 500;
                    }},

                    new SpawnGroup(AirUnitTypes.saviour) {{
                        begin = 70;
                        unitAmount = 1;
                        unitScaling = 3;
                        spacing = 9;
                        shieldScaling = 30f;
                        shields = 3000;
                    }},

                    new SpawnGroup(AirUnitTypes.naxos) {{
                        begin = 75;
                        unitAmount = 2;
                        unitScaling = 3;
                        spacing = 4;
                        shields = 40f;
                        shieldScaling = 30f;
                    }},

                    new SpawnGroup(GroundUnitTypes.sin) {{
                        begin = 100;
                        unitAmount = 1;
                        unitScaling = 1;
                        effect = StatusEffects.boss;
                        spacing = 15;
                        shields = 80f;
                        shieldScaling = 100f;
                    }},

                    new SpawnGroup(AirUnitTypes.longinus) {{
                        begin = 90;
                        unitAmount = 2;
                        unitScaling = 3;
                        spacing = 10;
                        shields = 40f;
                        shieldScaling = 20f;
                    }},

                    new SpawnGroup(AirUnitTypes.collapser) {{
                        begin = 120;
                        unitAmount = 1;
                        unitScaling = 1;
                        spacing = 12;
                        shields = 19000;
                        shieldScaling = 3500f;
                    }},

                    new SpawnGroup(AncientUnitTypes.nucleoid) {{
                        begin = 180;
                        unitAmount = 1;
                        unitScaling = 1;
                        spacing = 20;
                        shields = 80000;
                        shieldScaling = 2000f;
                    }},

                    new SpawnGroup(AncientUnitTypes.pester) {{
                        begin = 130;
                        unitAmount = 1;
                        unitScaling = 1;
                        spacing = 20;
                        shields = 26000;
                        shieldScaling = 5000f;
                    }}
            );
        }

        contentOverride();
        setModContentEnv();
    }

    public static void loadOptional() {
        //replaceVanillaVisualContent();
        //replaceVanillaSpawnGroup();

        if (NHSetting.getBool(NHSetting.OVERRIDE_UNIT_SHIELD)) overrideUnitShield();
        if (NHSetting.getBool(NHSetting.OVERRIDE_CORE_UNIT)) overrideCoreUnit();
        if (NHSetting.getBool(NHSetting.OVERRIDE_LOGISTIC)) overrideLogistic();
        //if (NHSetting.getBool(NHSetting.OVERRIDE_DRILL)) overrideDrill();
        if (NHSetting.getBool(NHSetting.OVERRIDE_FACTORIES)) overrideFactories();
        if (NHSetting.getBool(NHSetting.OVERRIDE_POWER)) overridePower();
        if (NHSetting.getBool(NHSetting.OVERRIDE_UNIT)) overrideUnit();
        if (NHSetting.getBool(NHSetting.OVERRIDE_LOGIC)) overrideLogic();
        if (NHSetting.getBool(NHSetting.OVERRIDE_ITEM)) overrideItem();
        if (NHSetting.getBool(NHSetting.OVERRIDE_TURRET)) overrideTurret();
    }

    public static void contentOverride() {
    }

    private static boolean duoPowerTurretApplied;
    private static boolean arcBuildTowerApplied;
    private static UnitType arcBuildUnitType;

    public static void postProcessOverride() {
        if (duoPowerTurretApplied) {
            Blocks.duo.removeConsumers(c -> c instanceof ConsumeItemFilter);
            Blocks.duo.reinitializeConsumers();
            Blocks.duo.removeBar("ammo");
            applyDuoEnergyAmmoStat();
        }
        ExtendedCutsceneZoom.load();
        overrideStats();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void applyDuoEnergyAmmoStat() {
        ItemTurret duo = (ItemTurret) Blocks.duo;
        duo.ammoTypes = (ObjectMap) ObjectMap.of(duo, VanillaTurretBullets.duo_energy);
    }

    public static void setModContentEnv() {
        for (Block block : content.blocks()) {
            if (block.name.startsWith("new-horizon")) {
                block.shownPlanets.clear();
                block.shownPlanets.addAll(Planets.serpulo, Planets.erekir, NHPlanets.midantha, NHPlanets.ringWorld);
            }
        }

        Seq<Item> items = Seq.with(
                NHItems.silicon, NHItems.titanium, NHItems.tungsten, NHItems.zeta,
                NHItems.presstanium, NHItems.juniorProcessor, NHItems.carbide, NHItems.metalOxhydrigen,
                NHItems.surgeAlloy, NHItems.phaseFabric, NHItems.multipleSteel, NHItems.seniorProcessor,
                NHItems.irayrondPanel, NHItems.setonAlloy, NHItems.nodexPlate, NHItems.ancimembrane,
                NHItems.fusionEnergy, NHItems.thermoCorePositive, NHItems.thermoCoreNegative, NHItems.darkEnergy,
                NHItems.hadronicomp,NHItems.hyperProcessor
        );

        Seq<Liquid> liquids = Seq.with(NHLiquids.quantumLiquid, NHLiquids.xenFluid, NHLiquids.zetaFluidPositive, NHLiquids.zetaFluidNegative, NHLiquids.irdryonFluid);

        content.items().each(item -> {
            item.shownPlanets.remove(NHPlanets.midantha);
            item.shownPlanets.remove(NHPlanets.ringWorld);
        });
        content.liquids().each(liquid -> {
            liquid.shownPlanets.remove(NHPlanets.midantha);
            liquid.shownPlanets.remove(NHPlanets.ringWorld);
        });
        items.each(item -> item.shownPlanets.addAll(Planets.serpulo, Planets.erekir, NHPlanets.midantha, NHPlanets.ringWorld));
        liquids.each(liquid -> liquid.shownPlanets.addAll(Planets.serpulo, Planets.erekir, NHPlanets.midantha, NHPlanets.ringWorld));
    }

    public static Seq<SpawnGroup> generate(float difficulty, boolean airOnly) {
        return generate(difficulty, new Rand(), false, airOnly, false);
    }

    public static Seq<SpawnGroup> generate(float difficulty, Rand rand, boolean attack, boolean airOnly, boolean naval) {
        UnitType[][] species = {
                {GroundUnitTypes.origin, GroundUnitTypes.thynomo, GroundUnitTypes.aliotiat, GroundUnitTypes.tarlidor, GroundUnitTypes.annihilation, GroundUnitTypes.sin},
                {AirUnitTypes.sharp, AirUnitTypes.branch, AirUnitTypes.warper, AirUnitTypes.naxos, AirUnitTypes.hurricane},
                {flare, AirUnitTypes.assaulter, AncientUnitTypes.restrictionEnzyme,AncientUnitTypes.histone ,AirUnitTypes.destruction, AirUnitTypes.longinus},
                {AirUnitTypes.sharp, AirUnitTypes.assaulter, AirUnitTypes.branch, AirUnitTypes.longinus, AirUnitTypes.guardian},
                {risso, minke, NavyUnitTypes.ghost, NavyUnitTypes.zarkov, NavyUnitTypes.declining},
                {risso, oxynoe, cyerce, aegires, navanax}, //retusa intentionally left out as it cannot damage the core properly
                {AirUnitTypes.branch, zenith, rand.chance(0.5) ? AirUnitTypes.naxos : AncientUnitTypes.macrophage, rand.chance(0.5) ? AirUnitTypes.longinus : AncientUnitTypes.laugra, rand.chance(0.5) ? AirUnitTypes.anvil : AirUnitTypes.hurricane}
        };

        if (airOnly) {
            species = Structs.filter(UnitType[].class, species, v -> v[0].flying);
        }

        if (naval) {
            species = Structs.filter(UnitType[].class, species, v -> v[0].flying || v[0].naval);
        } else {
            species = Structs.filter(UnitType[].class, species, v -> !v[0].naval);
        }

        UnitType[][] fspec = species;

        //required progression:
        //- extra periodic patterns

        Seq<SpawnGroup> out = new Seq<>();

        //max reasonable wave, after which everything gets boring
        int cap = 150;

        final float[] shieldStart = {30};
        float shieldsPerWave = 20 + difficulty * 30f;
        float[] scaling = {1f, 1.15f, 1.55f, 2.5f, 2.7f, 3f};

        Intc createProgression = start -> {
            //main sequence
            UnitType[] curSpecies = Structs.random(fspec);
            int curTier = 0;

            for (int i = start; i < cap; ) {
                int f = i;
                int next = rand.random(8, 16) + (int) Mathf.lerp(5f, 0f, difficulty) + curTier * 4;

                float shieldAmount = Math.max((i - shieldStart[0]) * shieldsPerWave, 0);
                int space = start == 0 ? 1 : rand.random(1, 2);
                int ctier = curTier;

                //main progression
                out.add(new SpawnGroup(curSpecies[Math.min(curTier, curSpecies.length - 1)]) {{
                    unitAmount = f == start ? 1 : (int) (6 / scaling[ctier]);
                    begin = f;
                    end = f + next >= cap ? never : f + next;
                    max = 13;
                    unitScaling = (difficulty < 0.4f ? rand.random(2.5f, 5f) : rand.random(1f, 4f)) * scaling[ctier];
                    shields = shieldAmount;
                    shieldScaling = shieldsPerWave;
                    spacing = space;
                }});

                //extra progression that tails out, blends in
//				out.add(new SpawnGroup(curSpecies[Math.min(curTier, curSpecies.length - 1)]){{
//					unitAmount = (int)(3 / scaling[ctier]);
//					begin = f + next - 1;
//					end = f + next + rand.random(6, 10);
//					max = 6;
//					unitScaling = rand.random(2f, 4f);
//					spacing = rand.random(2, 4);
//					shields = shieldAmount/2f;
//					shieldScaling = shieldsPerWave;
//				}});

                i += next + 1;
                if (curTier < 3 || (rand.chance(0.05) && difficulty > 0.8)) {
                    curTier++;
                }

                //do not spawn bosses
                curTier = Math.min(curTier, 6);

                //small chance to switch species
                if (rand.chance(0.3)) {
                    curSpecies = Structs.random(fspec);
                }
            }
        };

        createProgression.get(0);

        int step = 5 + rand.random(5);

        while (step <= cap) {
            createProgression.get(step);
            step += (int) (rand.random(15, 30) * Mathf.lerp(1f, 0.5f, difficulty));
        }

        int bossWave = (int) (rand.random(90, 120) * Mathf.lerp(1f, 0.5f, difficulty));
        int bossSpacing = (int) (rand.random(25, 40) * Mathf.lerp(1f, 0.5f, difficulty));

        int bossTier = difficulty < 0.6 ? 3 : 4;

        //main boss progression
        out.add(new SpawnGroup(Structs.random(species)[bossTier]) {{
            unitAmount = 1;
            begin = bossWave;
            spacing = bossSpacing;
            end = never;
            max = 16;
            unitScaling = bossSpacing;
            shieldScaling = shieldsPerWave;
            effect = StatusEffects.boss;
        }});

        //alt boss progression
        out.add(new SpawnGroup(Structs.random(species)[bossTier]) {{
            unitAmount = 1;
            begin = bossWave + rand.random(3, 5) * bossSpacing;
            spacing = bossSpacing;
            end = never;
            max = 16;
            unitScaling = bossSpacing;
            shieldScaling = shieldsPerWave;
            effect = StatusEffects.boss;
        }});

        int finalBossStart = 120 + rand.random(30);

        //final boss waves
        out.add(new SpawnGroup(Structs.random(species)[bossTier]) {{
            unitAmount = 1;
            begin = finalBossStart;
            spacing = bossSpacing / 2;
            end = never;
            unitScaling = bossSpacing;
            shields = 500;
            shieldScaling = shieldsPerWave * 4;
            effect = StatusEffects.boss;
        }});

        //final boss waves (alt)
        out.add(new SpawnGroup(Structs.random(species)[bossTier]) {{
            unitAmount = 1;
            begin = finalBossStart + 15;
            spacing = bossSpacing / 2;
            end = never;
            unitScaling = bossSpacing;
            shields = 500;
            shieldScaling = shieldsPerWave * 4;
            effect = StatusEffects.boss;
        }});

        //add megas to heal the base.
        if (attack && difficulty >= 0.5) {
            int amount = Mathf.random(1, 3 + (int) (difficulty * 2));

            for (int i = 0; i < amount; i++) {
                int wave = Mathf.random(3, 20);
                out.add(new SpawnGroup(mega) {{
                    unitAmount = 1;
                    begin = wave;
                    end = wave;
                    max = 16;
                }});
            }
        }

        //shift back waves on higher difficulty for a harder start
        int shift = Math.max((int) (difficulty * 14 - 5), 0);

        for (SpawnGroup group : out) {
            group.begin -= shift;
            group.end -= shift;
        }

        out.add(NHPostProcess.modSpawnGroup);

        if (difficulty > 0.9) {
            out.add(new SpawnGroup(AncientUnitTypes.pester) {{
                effect = NHStatusEffects.overphased;
                begin = 148;
                spacing = 1;
                unitAmount = 1;
            }});
        }

        out.each(s -> {
            if (s.type == AirUnitTypes.longinus || s.type == AirUnitTypes.naxos) {
                s.unitScaling *= 1.75f;
                s.unitAmount = (int) Math.max(1, s.unitAmount / 1.5f);
            }
        });

        return out;
    }

    public static void overrideStats() {
        for (Block block : content.blocks()) {
            //uhh so eg compatibility, better way come later
            if (block.minfo != null && block.minfo.mod != null && Objects.equals(block.minfo.mod.name, "exogenesis"))
                continue;
            if (block == Blocks.duo && duoPowerTurretApplied) {
                processAmmoStat(block, ObjectMap.of(block, VanillaTurretBullets.duo_energy));
                block.stats.remove(Stat.ammoCapacity);
            } else if (block instanceof ItemTurret itemTurret) {
                processAmmoStat(block, itemTurret.ammoTypes);
            }
            if (block instanceof LiquidTurret liquidTurret) processAmmoStat(block, liquidTurret.ammoTypes);
            if (block instanceof PowerTurret powerTurret)
                processAmmoStat(block, ObjectMap.of(powerTurret, powerTurret.shootType));
            if (block == Blocks.arc && arcBuildTowerApplied) {
                block.stats.remove(Stat.ammo);
                block.stats.addPercent(Stat.buildSpeed, arcBuildUnitType.buildSpeed);
            }
            if (block instanceof ContinuousTurret continuousTurret)
                processAmmoStat(block, ObjectMap.of(continuousTurret, continuousTurret.shootType));
            if (block instanceof ContinuousLiquidTurret continuousLiquidTurret)
                processAmmoStat(block, continuousLiquidTurret.ammoTypes);
        }

        for (UnitType unitType : content.units()) {
            unitType.checkStats();
            var map = unitType.stats.toMap();
            if (map.get(StatCat.function) != null && map.get(StatCat.function).get(Stat.weapons) != null) {
                unitType.stats.remove(Stat.weapons);
                unitType.stats.add(Stat.weapons, NHStatValues.weapons(unitType, unitType.weapons));
            }
        }
    }

    private static void processAmmoStat(Block block, ObjectMap<? extends UnlockableContent, BulletType> ammo) {
        block.checkStats();
        var map = block.stats.toMap();
        if (map.get(StatCat.function) != null && map.get(StatCat.function).get(Stat.ammo) != null) {
            block.stats.remove(Stat.ammo);
            if (block instanceof ContinuousLiquidTurret continuousLiquidTurret) {
                block.stats.add(Stat.ammo, table -> {
                    table.row();
                    StatValues.number(continuousLiquidTurret.liquidConsumed * 60f, StatUnit.perSecond, true).display(table);
                });
            }
            block.stats.add(Stat.ammo, NHStatValues.ammo(ammo, 0, false));
        }
    }

    private static void replaceVanillaVisualContent() {
        if (NHSetting.enableDetails()) Fx.trailFade.clip = 2000;
        Fx.lightning.layer(Fx.lightning.layer - 0.1f);
    }

    @SuppressWarnings("unchecked")
    private static void replaceVanillaSpawnGroup() {
        try {
            Field field;
            field = Waves.class.getDeclaredField("spawns");
            field.setAccessible(true);
            Vars.waves.get();
            Seq<SpawnGroup> spawns = (Seq<SpawnGroup>) field.get(Vars.waves);
            spawns.addAll(modSpawnGroup);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            Log.info(e);
        }
    }

    private static void overrideLogic() {
        adjustContent(Blocks.message, content -> {
            MessageBlock logicBlock = (MessageBlock) content;
            logicBlock.requirements = ItemStack.with(Items.silicon, 5);
            logicBlock.shownPlanets.addAll(Planets.erekir, NHPlanets.midantha, NHPlanets.ringWorld);
        });
        adjustContent(Blocks.reinforcedMessage, content -> {
            MessageBlock logicBlock = (MessageBlock) content;
            logicBlock.requirements = ItemStack.with(Items.silicon, 5);
            logicBlock.shownPlanets.addAll(Planets.erekir, NHPlanets.midantha, NHPlanets.ringWorld);
        });
        adjustContent(Blocks.switchBlock, content -> {
            SwitchBlock logicBlock = (SwitchBlock) content;
            logicBlock.requirements = ItemStack.with(Items.silicon, 5);
            logicBlock.shownPlanets.addAll(Planets.erekir, NHPlanets.midantha, NHPlanets.ringWorld);
        });
        adjustContent(Blocks.microProcessor, content -> {
            LogicBlock logicBlock = (LogicBlock) content;
            logicBlock.requirements = ItemStack.with(Items.silicon, 50, Items.titanium, 50);
            logicBlock.shownPlanets.addAll(Planets.erekir, NHPlanets.midantha, NHPlanets.ringWorld);
        });
        adjustContent(Blocks.logicProcessor, content -> {
            LogicBlock logicBlock = (LogicBlock) content;
            logicBlock.requirements = ItemStack.with(NHItems.juniorProcessor, 50, NHItems.presstanium, 50);
            logicBlock.shownPlanets.addAll(Planets.erekir, NHPlanets.midantha, NHPlanets.ringWorld);
        });
        adjustContent(Blocks.hyperProcessor, content -> {
            LogicBlock logicBlock = (LogicBlock) content;
            logicBlock.requirements = ItemStack.with(NHItems.juniorProcessor, 100, NHItems.zeta, 200, Items.surgeAlloy, 150);
            logicBlock.shownPlanets.addAll(Planets.erekir, NHPlanets.midantha, NHPlanets.ringWorld);
        });
        adjustContent(Blocks.memoryCell, content -> {
            MemoryBlock logicBlock = (MemoryBlock) content;
            logicBlock.requirements = ItemStack.with(Items.silicon, 30);
            logicBlock.shownPlanets.addAll(Planets.erekir, NHPlanets.midantha, NHPlanets.ringWorld);
        });
        adjustContent(Blocks.memoryBank, content -> {
            MemoryBlock logicBlock = (MemoryBlock) content;
            logicBlock.requirements = ItemStack.with(Items.silicon, 80, Items.phaseFabric, 40);
            logicBlock.shownPlanets.addAll(Planets.erekir, NHPlanets.midantha, NHPlanets.ringWorld);
        });
        adjustContent(Blocks.logicDisplay, content -> {
            LogicDisplay logicBlock = (LogicDisplay) content;
            logicBlock.requirements = ItemStack.with(Items.silicon, 50);
            logicBlock.shownPlanets.addAll(Planets.erekir, NHPlanets.midantha, NHPlanets.ringWorld);
        });
        adjustContent(Blocks.largeLogicDisplay, content -> {
            LogicDisplay logicBlock = (LogicDisplay) content;
            logicBlock.requirements = ItemStack.with(Items.silicon, 150, Items.phaseFabric, 75);
            logicBlock.shownPlanets.addAll(Planets.erekir, NHPlanets.midantha, NHPlanets.ringWorld);
        });
    }

    private static void overrideLogistic() {
        adjustContent(Blocks.rotaryPump, content -> {
            Pump pump = (Pump) content;
            pump.requirements = ItemStack.with(Items.graphite, 80, Items.metaglass, 50);
        });
        /*
        hideContent(Blocks.conveyor);
        hideContent(Blocks.titaniumConveyor);
        hideContent(Blocks.armoredConveyor);
        hideContent(Blocks.plastaniumConveyor);
        hideContent(Blocks.junction);
        //hideContent(Blocks.itemBridge);
        hideContent(Blocks.phaseConveyor);
        hideContent(Blocks.sorter);
        hideContent(Blocks.invertedSorter);
        hideContent(Blocks.overflowGate);
        hideContent(Blocks.underflowGate);
        //hideContent(Blocks.massDriver);

        hideContent(Blocks.duct);
        hideContent(Blocks.armoredDuct);
        hideContent(Blocks.ductRouter);
        hideContent(Blocks.overflowDuct);
        hideContent(Blocks.underflowDuct);
        //hideContent(Blocks.ductBridge);
        hideContent(Blocks.ductUnloader);
        hideContent(Blocks.surgeConveyor);
        hideContent(Blocks.surgeRouter);

        hideContent(Blocks.mechanicalPump);
        hideContent(Blocks.impulsePump);
        hideContent(Blocks.pulseConduit);
        hideContent(Blocks.platedConduit);
        hideContent(Blocks.liquidRouter);
        hideContent(Blocks.liquidJunction);
        hideContent(Blocks.bridgeConduit);
        hideContent(Blocks.phaseConduit);
        hideContent(Blocks.reinforcedConduit);
        hideContent(Blocks.reinforcedLiquidJunction);
        hideContent(Blocks.reinforcedBridgeConduit);
        hideContent(Blocks.reinforcedLiquidRouter);
         */
    }

    private static void overrideDrill() {
        /*
        hideContent(Blocks.mechanicalDrill);
        hideContent(Blocks.laserDrill);
        hideContent(Blocks.blastDrill);
        hideContent(Blocks.eruptionDrill);
        */
        adjustContent(Blocks.pneumaticDrill, content -> {
            Drill drill = (Drill) content;
            drill.requirements = ItemStack.with(Items.copper, 15, Items.lead, 20);
            drill.hardnessDrillMultiplier = 0;
            drill.liquidBoostIntensity = Mathf.sqrt(1.5f);
            drill.drillTime = 60f * drill.size * drill.size;
            drill.drillMultipliers.put(Items.sand, 1f);
            drill.drillMultipliers.put(Items.scrap, 1f);
            drill.drillMultipliers.put(Items.copper, 1f);
            drill.drillMultipliers.put(Items.lead, 1f);
            drill.drillMultipliers.put(Items.coal, 1f);
            drill.drillMultipliers.put(Items.titanium, 0.75f);
            drill.drillMultipliers.put(Items.beryllium, 0.75f);
        });
        adjustContent(Blocks.impactDrill, content -> {
            BurstDrill drill = (BurstDrill) content;
            drill.requirements = ItemStack.with(Items.beryllium, 60, Items.graphite, 45);
            drill.hardnessDrillMultiplier = 0;
            drill.drillTime = 90f * drill.size * drill.size / 6;
            drill.drillMultipliers.put(Items.sand, 1f);
            drill.drillMultipliers.put(Items.scrap, 1f);
            drill.drillMultipliers.put(Items.copper, 1f);
            drill.drillMultipliers.put(Items.lead, 1f);
            drill.drillMultipliers.put(Items.coal, 1f);
            drill.drillMultipliers.put(Items.titanium, 0.75f);
            drill.drillMultipliers.put(Items.beryllium, 0.75f);
            drill.drillMultipliers.put(Items.tungsten, 0.5f);
            drill.removeConsumers(consume -> consume instanceof ConsumeLiquid);
            drill.consume(new ConsumeLiquid(Liquids.water, 10 / 60f).boost());
            drill.liquidBoostIntensity = 1.5f;
        });
        adjustContent(Blocks.plasmaBore, content -> {
            BeamDrill drill = (BeamDrill) content;
            drill.drillTime = 60f;
            drill.optionalBoostIntensity = 2.5f;
        });
        adjustContent(Blocks.largePlasmaBore, content -> {
            BeamDrill drill = (BeamDrill) content;
            drill.drillTime = 30f;
            drill.optionalBoostIntensity = 2.5f;
        });
        adjustContent(Blocks.cliffCrusher, content -> {
            WallCrafter wallCrafter = (WallCrafter) content;
            wallCrafter.drillTime = 60f;
        });
        adjustContent(Blocks.largeCliffCrusher, content -> {
            WallCrafter wallCrafter = (WallCrafter) content;
            wallCrafter.drillTime = 30f;
            wallCrafter.itemBoostIntensity = 2.5f;
            wallCrafter.itemConsumer = wallCrafter.consumeItem(Items.graphite).boost();
        });
    }

    private static void overridePower() {
        adjustContent(Blocks.turbineCondenser, content -> {
            ThermalGenerator generator = (ThermalGenerator) content;
            generator.powerProduction = 30 / 60f;
        });
        /*
        adjustContent(Blocks.differentialGenerator, content -> {
            ConsumeGenerator generator = (ConsumeGenerator) content;
            generator.itemDuration = 240f;
        });

        hideContent(Blocks.powerNode);
        hideContent(Blocks.powerNodeLarge);
        hideContent(Blocks.surgeTower);
        hideContent(Blocks.beamLink);
        hideContent(Blocks.beamNode);
        hideContent(Blocks.beamTower);

         */
    }

    private static void overrideTurret() {
        adjustContent(Blocks.duo, content -> {
            ItemTurret turret = (ItemTurret) content;
            turret.ammoTypes.put(NHItems.zeta, new NHBasicBulletType() {{
                damage = 40;
                rangeChange = 40;
                lightningDamage = 8;
                lightning = 2;
                lightningLength = 3;
                lightningLengthRand = 1;
                speed = 6;
                width = 7f;
                height = 9f;
                lifetime = 33f;
                ammoMultiplier = 5;
                reloadMultiplier = 1.25f;
                pierceArmor = true;
                hitEffect = despawnEffect = Fx.hitBulletColor;
                frontColor = lightningColor = hitColor = backColor = trailColor = NHItems.zeta.color;
            }});
        });
        adjustContent(Blocks.wave, content -> {
            LiquidTurret turret = (LiquidTurret) content;
            turret.ammoTypes.put(NHLiquids.xenFluid, new LiquidBulletType() {{
                liquid = NHLiquids.xenFluid;
                damage = 5;
                status = NHStatusEffects.ultFireBurn;
                statusDuration = 60f * 2f;
            }});
            turret.ammoTypes.put(NHLiquids.irdryonFluid, new LiquidBulletType() {{
                liquid = NHLiquids.irdryonFluid;
                status = NHStatusEffects.emp3;
                statusDuration = 60f * 2f;
            }});
        });
        adjustContent(Blocks.swarmer, content -> {
            ItemTurret turret = (ItemTurret) content;
            turret.ammoTypes.put(NHItems.zeta, new MissileBulletType() {{
                damage = 50;
                rangeChange = 40;
                lightningDamage = 12;
                lightning = 3;
                lightningLength = 1;
                lightningLengthRand = 4;
                speed = 3;
                lifetime = 120;
                width = 8;
                height = 8;
                ammoMultiplier = 2;
                lightningColor = hitColor = lightColor = backColor = NHItems.zeta.color;
                frontColor = Color.white;
                trailColor = Color.gray;
                trailParam = 1.8f;
                hitEffect = Fx.blastExplosion;
                shootEffect = Fx.shootSmallFlame;
                splashDamageRadius = 4;
                splashDamage = 18;
                reloadMultiplier = 0.85f;
            }});
        });
        adjustContent(Blocks.salvo, content -> {
            ItemTurret turret = (ItemTurret) content;
            turret.ammoTypes.put(NHItems.zeta, new NHBasicBulletType() {{
                lightningColor = trailColor = hitColor = lightColor = backColor = NHItems.zeta.color;
                frontColor = Color.white;
                speed = 7f;
                damage = 30;
                rangeChange = 40;
                lightningDamage = 10;
                lightning = 1;
                lightningLengthRand = 3;
                reloadMultiplier = 1.5f;
                lifetime = 30f;
                width = 7;
                height = 10;
                ammoMultiplier = 4;
                shootEffect = Fx.shootBig;
                hitEffect = despawnEffect = Fx.none;
            }});
        });
        adjustContent(Blocks.tsunami, content -> {
            LiquidTurret turret = (LiquidTurret) content;
            turret.ammoTypes.put(NHLiquids.xenFluid, new LiquidBulletType() {{
                liquid = NHLiquids.xenFluid;
                lifetime = 49f;
                speed = 4f;
                knockback = 1.3f;
                puddleSize = 8f;
                orbSize = 4f;
                drag = 0.001f;
                ammoMultiplier = 0.4f;
                statusDuration = 60f * 4f;
                damage = 10;
                status = NHStatusEffects.ultFireBurn;
            }});
            turret.ammoTypes.put(NHLiquids.irdryonFluid, new LiquidBulletType() {{
                liquid = NHLiquids.irdryonFluid;
                lifetime = 49f;
                speed = 4f;
                knockback = 1.3f;
                puddleSize = 8f;
                orbSize = 4f;
                drag = 0.001f;
                ammoMultiplier = 0.4f;
                statusDuration = 60f * 4f;
                damage = 0.2f;
                status = NHStatusEffects.emp3;
            }});
        });
        adjustContent(Blocks.fuse, content -> {
            ItemTurret turret = (ItemTurret) content;
            turret.ammoTypes.put(NHItems.zeta, new ShrapnelBulletType() {{
                reloadMultiplier = 1.5f;
                rangeChange = 40;
                length = 140;
                damage = 180;
                width = 20;
                lightningColor = trailColor = hitColor = lightColor = fromColor = NHItems.zeta.color;
                toColor = Color.valueOf("ffafaf");
                ammoMultiplier = 2;
                pierce = true;
                shootEffect = new ParticleEffect() {{
                    particles = 5;
                    line = true;
                    length = 55;
                    baseLength = 0;
                    lifetime = 15;
                    colorFrom = fromColor;
                    colorTo = toColor;
                    cone = 60;
                }};

                smokeEffect = shootEffect;

                fragRandomSpread = 90;
                fragBullets = 2;
                fragBullet = new NHPointBulletType() {{
                    behavior(new LightningBehavior());
                    damage = 40;
                    lightningColor = trailColor = hitColor = lightColor = NHItems.zeta.color;
                    lightningLength = 10;
                    lightningLengthRand = 15;
                    collidesAir = true;
                }};

                fragOnHit = false;
            }});
        });
        adjustContent(Blocks.ripple, content -> {
            ItemTurret turret = (ItemTurret) content;
            turret.ammoTypes.put(NHItems.zeta, new NHBasicBulletType(1f, 1f, "shell") {{
                behavior(new ArtilleryBehavior());

                damage = 50;
                rangeChange = 60;
                lightningDamage = 12;
                lightning = 3;
                lightningLength = 10;
                speed = 3;
                lifetime = 180;
                width = 10;
                height = 20;
                ammoMultiplier = 2;
                lightningColor = trailColor = hitColor = lightColor = backColor = NHItems.zeta.color;
                trailParam = 2.3f;
                frontColor = Color.white;
                hitEffect = Fx.flakExplosionBig;
                shootEffect = Fx.shootSmallFlame;
                splashDamageRadius = 45;
                splashDamage = 60;
            }});
        });
        adjustContent(Blocks.cyclone, content -> {
            ItemTurret turret = (ItemTurret) content;
            turret.ammoTypes.put(NHItems.zeta, new NHBasicBulletType() {{
                damage = 8;
                ammoMultiplier = 2f;
                speed = 6f;
                splashDamage = 50f * 1.5f;
                splashDamageRadius = 38f;
                width = 20;
                height = 20;
                backSprite = "large-bomb-back";
                sprite = "mine-bullet";
                rangeChange = 24;
                lightningDamage = 10;
                lightning = 2;
                lightningLength = 10;
                shootEffect = Fx.shootBig;
                collidesGround = true;
                backColor = hitColor = trailColor = lightningColor = NHItems.zeta.color;
                frontColor = Color.white;
                despawnEffect = Fx.hitBulletColor;
            }});
        });
        adjustContent(Blocks.spectre, content -> {
            ItemTurret turret = (ItemTurret) content;
            turret.ammoTypes.put(NHItems.zeta, new NHBasicBulletType() {{
                lightningColor = trailColor = hitColor = lightColor = backColor = NHItems.zeta.color;
                frontColor = Color.white;
                speed = 10;
                lifetime = 30;
                rangeChange = 40;
                knockback = 1.8f;
                width = 18;
                height = 20;
                damage = 125;
                splashDamageRadius = 20;
                reloadMultiplier = 1.2f;
                splashDamage = 35;
                shootEffect = Fx.shootBig;
                hitEffect = FxPresets.hitSpark;
                ammoMultiplier = 2;
                lightningDamage = 35;
                lightning = 1;
                lightningLengthRand = 3;
                lightningLength = 4;
            }});
        });
        adjustContent(Blocks.meltdown, content -> {
            LaserTurret turret = (LaserTurret) content;
            ContinuousLaserBulletType meltDownType = (ContinuousLaserBulletType) turret.shootType;

            meltDownType.length += 80f;
            meltDownType.damage += 20f;

            turret.range += 80f;
            turret.shootDuration += 60f;
        });
        adjustContent(Blocks.breach, content -> {
            ItemTurret turret = (ItemTurret) content;
            turret.ammoTypes.put(NHItems.zeta, new NHBasicBulletType() {{
                width = 13f;
                height = 19f;
                hitSize = 7f;
                damage = 120;
                lifetime = 32;
                speed = 8;
                shootEffect = Fx.shootSmallFlame;
                smokeEffect = Fx.shootBigSmoke;
                ammoMultiplier = 1;
                reloadMultiplier = 1f;
                pierceCap = 3;
                pierce = true;
                pierceBuilding = true;
                hitColor = backColor = trailColor = NHItems.zeta.color;
                frontColor = Color.white;
                trailWidth = 2.2f;
                trailLength = 20;
                hitEffect = despawnEffect = Fx.hitBulletColor;
                rangeChange = 56f;
                buildingDamageMultiplier = 0.3f;
                lightningDamage = 40;
                lightning = 1;
                lightningLengthRand = 3;
                lightningLength = 4;
            }});
        });
        adjustContent(Blocks.titan, content -> {
            ItemTurret turret = (ItemTurret) content;
            turret.ammoTypes.put(NHItems.zeta, new NHBasicBulletType(2.5f, 500, "shell") {{
                behavior(new ArtilleryBehavior());

                hitEffect = new MultiEffect(Fx.titanExplosionLarge, Fx.titanSmokeLarge, Fx.smokeAoeCloud);
                despawnEffect = Fx.none;
                knockback = 2f;
                lifetime = 190f;
                height = 19f;
                width = 17f;
                reloadMultiplier = 0.65f;
                splashDamageRadius = 110f;
                rangeChange = 8f;
                splashDamage = 360f;
                scaledSplashDamage = true;
                hitColor = backColor = trailColor = lightningColor = NHItems.zeta.color;
                frontColor = NHItems.zeta.color;
                ammoMultiplier = 1f;
                hitSound = Sounds.explosionTitan;

                status = StatusEffects.blasted;

                trailLength = 32;
                trailWidth = 3.35f;
                trailSinScl = 2.5f;
                trailSinMag = 0.5f;
                trailEffect = Fx.vapor;
                trailInterval = 3f;
                despawnShake = 7f;

                shootEffect = Fx.shootTitan;
                smokeEffect = Fx.shootSmokeTitan;

                trailInterp = v -> Math.max(Mathf.slope(v), 0.8f);
                shrinkX = 0.2f;
                shrinkY = 0.1f;
                buildingDamageMultiplier = 0.25f;

                lightningDamage = 40;
                lightning = 4;
                lightningLengthRand = 3;
                lightningLength = 15;

                fragBullets = 4;
                fragBullet = new EmptyBulletType() {{
                    lifetime = 60f * 3f;
                    speed = 0.3f;
                    bulletInterval = 20f;
                    intervalBullet = new EmptyBulletType() {{
                        splashDamage = 60f;
                        collidesGround = true;
                        collidesAir = false;
                        collides = false;
                        hitEffect = Fx.none;
                        pierce = true;
                        instantDisappear = true;
                        splashDamageRadius = 90f;
                        buildingDamageMultiplier = 0.2f;
                        lightningDamage = 20;
                        lightning = 2;
                        lightningLengthRand = 3;
                        lightningLength = 5;
                    }};
                }};
            }});
        });
        adjustContent(Blocks.disperse, content -> {
            ItemTurret turret = (ItemTurret) content;
            turret.ammoTypes.put(NHItems.zeta, new NHBasicBulletType() {{
                reloadMultiplier = 0.59f;
                damage = 100;
                rangeChange = 8f * 3f;
                lightning = 4;
                lightningLength = 6;
                lightningDamage = 30f;
                lightningLengthRand = 3;
                speed = 10f;
                width = height = 16;
                shrinkY = 0.3f;
                backSprite = "large-bomb-back";
                sprite = "mine-bullet";
                collidesGround = false;
                collidesTiles = false;
                shootEffect = Fx.shootBig2;
                smokeEffect = Fx.shootSmokeDisperse;
                frontColor = Color.white;
                backColor = trailColor = hitColor = lightningColor = NHItems.zeta.color;
                trailChance = 0.44f;
                ammoMultiplier = 3f;

                lifetime = 34f;
                rotationOffset = 90f;
                trailRotation = true;
                trailEffect = Fx.disperseTrail;

                hitEffect = despawnEffect = Fx.hitBulletColor;

                bulletInterval = 3f;

                intervalBullet = new BulletType() {{
                    collidesGround = false;
                    collidesTiles = false;
                    lightningLengthRand = 2;
                    lightningLength = 2;
                    lightningCone = 30f;
                    lightningDamage = 15f;
                    lightning = 1;
                    hittable = collides = false;
                    instantDisappear = true;
                    hitEffect = despawnEffect = Fx.none;
                }};
            }});
        });
    }

    private static void experimentalVanillaOverrides() {
        overrideDuoPowerTurret();
        overrideArcBuildTower();
    }

    private static void overrideArcBuildTower() {
        PowerTurret arc = (PowerTurret) Blocks.arc;

        arcBuildUnitType = new UnitType("arc-build-unit") {{
            hidden = true;
            internal = true;
            speed = 0f;
            hitSize = 0f;
            health = 1f;
            itemCapacity = 0;
            rotateSpeed = arc.rotateSpeed;
            buildBeamOffset = 5f;
            buildRange = arc.range;
            buildSpeed = 1.5f;
            constructor = BlockUnitUnit::create;
        }};

        ConsumeCoolant coolant = arc.findConsumer(consumer -> consumer instanceof ConsumeCoolant);
        if (coolant != null) coolant.optional(true, true);
        arc.consumePower(3f);
        arc.buildType = () -> new ArcBuildTowerBuild(arc);

        Events.on(BlockDestroyEvent.class, NHPostProcess::onBlockDestroyedForArc);

        arcBuildTowerApplied = true;
    }

    private static void onBlockDestroyedForArc(BlockDestroyEvent event) {
        if (!arcBuildTowerApplied || Vars.net.client() || !Vars.state.isPlaying()) return;

        Tile tile = event.tile;
        if (tile == null) return;

        Building destroyed = tile.build;
        if (destroyed == null || destroyed.block == null) return;
        if (destroyed.block.rebuildable == false || destroyed.block instanceof ConstructBlock) return;
        if (!destroyed.team.data().hasCore()) return;

        float range = ((PowerTurret) Blocks.arc).range;
        boolean[] covered = {false};

        Units.nearbyBuildings(tile.worldx(), tile.worldy(), range, other -> {
            if (covered[0] || other == destroyed || other.team != destroyed.team) return;
            if (other.block == Blocks.arc && other instanceof ArcBuildTowerBuild) covered[0] = true;
        });

        if (!covered[0]) return;

        Queue<Teams.BlockPlan> plans = destroyed.team.data().plans;
        for (int i = 0; i < plans.size; i++) {
            Teams.BlockPlan plan = plans.get(i);
            if (plan.x == tile.x && plan.y == tile.y) return;
        }

        plans.add(new Teams.BlockPlan(tile.x, tile.y, (short) destroyed.rotation, destroyed.block, destroyed.config()));
    }

    private static class ArcBuildTowerBuild extends PowerTurret.PowerTurretBuild {
        public Unit following;
        public Teams.BlockPlan lastPlan;
        public float warmup;
        public float searchTimer;
        public float breakCheckTimer;

        ArcBuildTowerBuild(PowerTurret block) {
            block.super();
            unit = (BlockUnitc) arcBuildUnitType.create(team);
            unit.rotation(90f);
        }

        @Override
        public boolean canControl() {
            return true;
        }

        @Override
        public void updateTile() {
            unit.tile(this);
            unit.team(team);
            rotation = unit.rotation();

            if (unit.activelyBuilding()) {
                unit.lookAt(angleTo(unit.buildPlan()));
            }

            if (checkSuppression()) {
                potentialEfficiency = efficiency = 0f;
            }

            float buildMul = potentialEfficiency * timeScale * (optionalEfficiency > 0f ? 1f + 0.5f * Mathf.clamp(optionalEfficiency) : 1f);
            unit.buildSpeedMultiplier(buildMul);
            unit.speedMultiplier(buildMul);

            warmup = Mathf.lerpDelta(warmup, unit.activelyBuilding() ? efficiency : 0f, 0.1f);

            if (isControlled()) {
                following = null;
                lastPlan = null;
            } else {
                unit.updateBuilding(true);

                if (following != null) {
                    if (!following.isValid() || !following.activelyBuilding()) {
                        following = null;
                        unit.plans().clear();
                    } else {
                        unit.plans().clear();
                        unit.plans().addFirst(following.buildPlan());
                        lastPlan = null;
                    }
                } else if (unit.buildPlan() != null) {
                    BuildPlan plan = unit.buildPlan();

                    if (!plan.breaking) {
                        breakCheckTimer += Time.delta;
                        if (breakCheckTimer >= 30f) {
                            breakCheckTimer = 0f;

                            for (Player player : team.data().players) {
                                if (player.isBuilder() && player.unit().activelyBuilding() && player.unit().buildPlan().samePos(plan) && player.unit().buildPlan().breaking) {
                                    unit.plans().removeFirst();
                                    team.data().plans.remove(blockPlan -> blockPlan.x == plan.x && blockPlan.y == plan.y);
                                    return;
                                }
                            }
                        }
                    }

                    boolean valid = (lastPlan == null || !lastPlan.removed) &&
                            ((plan.tile() != null && plan.tile().build instanceof ConstructBlock.ConstructBuild construct && construct.current == plan.block)
                                    || (plan.breaking ? Build.validBreak(unit.team(), plan.x, plan.y) : Build.validPlace(plan.block, unit.team(), plan.x, plan.y, plan.rotation)));

                    if (!valid) {
                        unit.plans().removeFirst();
                        lastPlan = null;
                    }
                } else {
                    searchTimer += Time.delta;
                    if (searchTimer >= 15f) {
                        searchTimer = 0f;

                        Queue<Teams.BlockPlan> plans = team.data().plans;

                        for (int i = 0; i < plans.size; i++) {
                            Teams.BlockPlan plan = plans.get(i);

                            if (within(plan.x * 8f, plan.y * 8f, arcBuildUnitType.buildRange)) {
                                Block target = plan.block;

                                if (Build.validPlace(target, unit.team(), plan.x, plan.y, plan.rotation) &&
                                        (Vars.state.rules.infiniteResources || team.rules().infiniteResources || team.items().has(target.requirements, Vars.state.rules.buildCostMultiplier))) {
                                    unit.addBuild(new BuildPlan(plan.x, plan.y, plan.rotation, plan.block, plan.config));
                                    plans.removeIndex(i);
                                    plans.addLast(plan);
                                    lastPlan = plan;
                                    break;
                                        }
                            }
                        }

                        if (unit.buildPlan() == null) {
                            following = null;
                            Units.nearby(team, x, y, arcBuildUnitType.buildRange, u -> {
                                if (following != null) return;
                                if (u.canBuild() && u.activelyBuilding()) {
                                    BuildPlan plan = u.buildPlan();
                                    Building build = Vars.world.build(plan.x, plan.y);
                                    if (build instanceof ConstructBlock.ConstructBuild && within(build, arcBuildUnitType.buildRange)) {
                                        following = u;
                                    }
                                }
                            });
                        }
                    }
                }
            }

            unit.plans().remove(p -> p.build() == this);
            unit.updateBuildLogic();
        }

        @Override
        public boolean shouldConsume() {
            return unit.plans().size > 0 && !isHealSuppressed();
        }

        @Override
        public void draw() {
            super.draw();
            if (efficiency > 0f) {
                unit.drawBuilding();
            }
        }

        @Override
        public void read(Reads reads, byte revision) {
            super.read(reads, revision);
            unit.rotation(rotation);
        }

        @Override
        public double sense(LAccess sensor) {
            if (sensor == LAccess.buildX || sensor == LAccess.buildY) return unit.sense(sensor);
            return super.sense(sensor);
        }

        @Override
        public Object senseObject(LAccess sensor) {
            if (sensor == LAccess.building || sensor == LAccess.breaking) return unit.senseObject(sensor);
            return super.senseObject(sensor);
        }
    }

    private static void overrideDuoPowerTurret() {
        ItemTurret duo = (ItemTurret) Blocks.duo;

        duo.consumePower(60f / 60f);

        duo.buildType = () -> duo.new ItemTurretBuild() {
            @Override
            public boolean hasAmmo() {
                return true;
            }

            @Override
            public BulletType peekAmmo() {
                return VanillaTurretBullets.duo_energy;
            }

            @Override
            public BulletType useAmmo() {
                return VanillaTurretBullets.duo_energy;
            }

            @Override
            public float getAmmoFraction() {
                return power == null ? 0f : power.status;
            }

            @Override
            public boolean acceptItem(Building source, Item item) {
                return false;
            }

            @Override
            public int acceptStack(Item item, int amount, Teamc source) {
                return 0;
            }
        };

        duoPowerTurretApplied = true;
    }

    private static void overrideFactories() {
//        adjustContent(Blocks.graphitePress, content -> {
//            GenericCrafter crafter = (GenericCrafter) content;
//            crafter.removeConsumers(consume -> consume instanceof ConsumeItems);
//            crafter.consume(new ConsumeItems(with(Items.coal, 2)));
//            crafter.outputItems = with(Items.graphite, 3);
//            crafter.craftTime = 60f;
//        });
//        adjustContent(Blocks.multiPress, content -> {
//            GenericCrafter crafter = (GenericCrafter) content;
//            crafter.removeConsumers(consume -> consume instanceof ConsumeItems);
//            crafter.consume(new ConsumeItems(with(Items.coal, 2)));
//            crafter.outputItems = with(Items.graphite, 5);
//            crafter.craftTime = 40f;
//        });
//        adjustContent(Blocks.siliconSmelter, content -> {
//            GenericCrafter crafter = (GenericCrafter) content;
//            crafter.removeConsumers(consume -> consume instanceof ConsumeItems);
//            crafter.consume(new ConsumeItems(with(Items.sand, 3)));
//            crafter.outputItems = with(Items.silicon, 2);
//            crafter.craftTime = 60f;
//        });
//        adjustContent(Blocks.siliconCrucible, content -> {
//            GenericCrafter crafter = (GenericCrafter) content;
//            crafter.removeConsumers(consume -> consume instanceof ConsumeItems);
//            crafter.requirements = with(Items.titanium, 120, Items.metaglass, 80, Items.silicon, 60);
//            crafter.consumeItems(with(Items.sand, 8, Items.pyratite, 2));
//            crafter.outputItem = new ItemStack(Items.silicon, 15);
//            crafter.craftTime = 120f;
//        });
//        adjustContent(Blocks.pyratiteMixer, content -> {
//            GenericCrafter crafter = (GenericCrafter) content;
//            crafter.removeConsumers(consume -> consume instanceof ConsumeItems);
//            crafter.consumeItems(with(Items.coal, 1, Items.sand, 2));
//            crafter.outputItem = new ItemStack(Items.pyratite, 2);
//            crafter.craftTime = 60f;
//        });
//        adjustContent(Blocks.siliconArcFurnace, content -> {
//            GenericCrafter crafter = (GenericCrafter) content;
//            crafter.removeConsumers(consume -> consume instanceof ConsumeItems);
//            crafter.consume(new ConsumeItems(with(Items.sand, 5)));
//            crafter.outputItems = with(Items.silicon, 5);
//            crafter.craftTime = 60f;
//        });
//        adjustContent(Blocks.cultivator, content -> {
//            AttributeCrafter crafter = (AttributeCrafter) content;
//            crafter.removeConsumers(consume -> consume instanceof ConsumeLiquid);
//            crafter.consume(new ConsumeLiquid(Liquids.water, 18f / 60f));
//            crafter.outputItems = with(Items.sporePod, 2);
//            crafter.craftTime = 60f;
//            crafter.consume(new ConsumePower(6f, 0f, false));
//
//        });
//        adjustContent(Blocks.blastMixer, content -> {
//            GenericCrafter crafter = (GenericCrafter) content;
//            crafter.removeConsumers(consume -> consume instanceof ConsumeItems);
//            crafter.consume(new ConsumeItems(with(Items.sporePod, 3, Items.pyratite, 3)));
//            crafter.outputItems = with(Items.blastCompound, 3);
//            crafter.craftTime = 90f;
//        });
    }

    private static void overrideItem() {
        adjustContent(Items.tungsten, content -> {
            Item item = (Item) content;
            item.shownPlanets.addAll(Planets.serpulo);
        });
        adjustContent(Items.carbide, content -> {
            Item item = (Item) content;
            item.shownPlanets.addAll(Planets.serpulo);
        });
        adjustContent(Items.plastanium, content -> {
            Item item = (Item) content;
            item.shownPlanets.addAll(Planets.erekir);
        });
        adjustContent(Items.titanium, content -> {
            Item item = (Item) content;
            item.shownPlanets.addAll(Planets.erekir);
        });
        adjustContent(Items.silicon, content -> {
            Item item = (Item) content;
            item.hardness = 3;
        });
        adjustContent(Items.fissileMatter, content -> {
            Item item = (Item) content;
            item.hidden = false;
        });
    }

    private static void overrideUnit() {
        for (UnitType type : content.units()) {
            type.envRequired = Env.none;
            type.envDisabled = Env.none;
            type.envEnabled = Env.any;
        }

        adjustContent(UnitTypes.tecta, content -> {
            UnitType unitType = (UnitType) content;
            unitType.abilities.each(ability -> ability instanceof ShieldArcAbility, ability -> {
                ((ShieldArcAbility) ability).chanceDeflect = -1f;
            });
        });

        Block[] vanillaFactories = {
                Blocks.payloadConveyor, Blocks.payloadRouter, Blocks.reinforcedPayloadConveyor, Blocks.reinforcedPayloadRouter,
                Blocks.deconstructor, Blocks.smallDeconstructor, Blocks.constructor, Blocks.largeConstructor,
                Blocks.groundFactory, Blocks.airFactory, Blocks.navalFactory,
                Blocks.additiveReconstructor, Blocks.multiplicativeReconstructor, Blocks.exponentialReconstructor, Blocks.tetrativeReconstructor,
                Blocks.tankFabricator, Blocks.tankRefabricator, Blocks.tankAssembler,
                Blocks.mechFabricator, Blocks.mechRefabricator, Blocks.mechAssembler,
                Blocks.shipFabricator, Blocks.shipRefabricator, Blocks.shipAssembler,
                Blocks.primeRefabricator, Blocks.basicAssemblerModule
        };

        for (Block b : vanillaFactories) {
            if (b != null) {
                b.envRequired = Env.none;
                b.envDisabled = Env.none;
                b.envEnabled = Env.any;
            }
        }
    }

    private static void overrideCoreUnit() {

        adjustContent(Blocks.coreShard, content -> {
            CoreBlock core = (CoreBlock) content;
            core.buildVisibility = BuildVisibility.shown;
            core.health *= 5;
            core.armor = 5;
        });

        adjustContent(Blocks.coreFoundation, content -> {
            CoreBlock core = (CoreBlock) content;
            core.health *= 5;
            core.armor = 10;
        });

        adjustContent(Blocks.coreNucleus, content -> {
            CoreBlock core = (CoreBlock) content;
            core.health *= 5;
            core.armor = 15;
        });

        adjustContent(Blocks.coreBastion, content -> {
            CoreBlock core = (CoreBlock) content;
            core.health *= 2;
            core.incinerateNonBuildable = false;
            core.requiresCoreZone = false;
        });
        adjustContent(Blocks.coreCitadel, content -> {
            CoreBlock core = (CoreBlock) content;
            core.health *= 2;
            core.incinerateNonBuildable = false;
            core.requiresCoreZone = false;
        });
        adjustContent(Blocks.coreAcropolis, content -> {
            CoreBlock core = (CoreBlock) content;
            core.health *= 2;
            core.incinerateNonBuildable = false;
            core.requiresCoreZone = false;
        });

        adjustContent(UnitTypes.alpha, content -> {
            UnitType unitType = (UnitType) content;
            unitType.mineSpeed = 8f;
            unitType.weapons.each(weapon -> Objects.equals(weapon.name, "small-basic-weapon"), weapon -> {
                weapon.reload = 15f;
            });

        });

        adjustContent(UnitTypes.beta, content -> {
            UnitType unitType = (UnitType) content;
            unitType.mineSpeed = 10f;
            unitType.weapons.each(weapon -> Objects.equals(weapon.name, "small-mount-weapon"), weapon -> {
                weapon.reload = 20f;
            });

        });

        adjustContent(UnitTypes.gamma, content -> {
            UnitType unitType = (UnitType) content;
            unitType.mineSpeed = 12.5f;
            unitType.weapons.each(weapon -> Objects.equals(weapon.name, "small-mount-weapon"), weapon -> weapon.reload = 16f);

        });

    }

    private static void overrideUnitShield() {
        for (UnitType type : content.units()) {
            if (type.abilities.contains(ability -> ability instanceof PassiveShield)) continue;
            type.abilities.add(new PassiveShield(type.health));
        }
    }

    private static ItemStack[] hugeItemReq() {
        ItemStack[] out = new ItemStack[content.items().size];
        for (int i = 0; i < out.length; i++) {
            out[i] = new ItemStack(content.item(i), 114514);
        }
        return out;
    }

    private static void hideContent(UnlockableContent content) {
        if (content instanceof Block block) {
            block.buildVisibility = BuildVisibility.hidden;
            block.envRequired = Env.none;
            //block.requirements = hugeItemReq();
            block.instantDeconstruct = true;
            //todo change the tech tree
        }
    }

    private static void adjustContent(Content content, Cons<Content> modifier) {
        modifier.get(content);
    }
}
