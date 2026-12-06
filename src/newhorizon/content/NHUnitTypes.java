package newhorizon.content;

import arc.Core;
import arc.func.Cons;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.graphics.g2d.TextureRegion;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.Rand;
import arc.math.geom.Rect;
import arc.math.geom.Vec2;
import arc.scene.ui.layout.Table;
import arc.struct.IntMap;
import arc.struct.ObjectSet;
import arc.struct.Seq;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.ai.UnitCommand;
import mindustry.ai.types.BuilderAI;
import mindustry.ai.types.FlyingAI;
import mindustry.ai.types.MinerAI;
import mindustry.audio.SoundLoop;
import mindustry.content.Fx;
import mindustry.content.Items;
import mindustry.content.StatusEffects;
import mindustry.entities.*;
import mindustry.entities.abilities.*;
import mindustry.entities.bullet.*;
import mindustry.entities.effect.MultiEffect;
import mindustry.entities.part.DrawPart;
import mindustry.entities.part.HaloPart;
import mindustry.entities.part.RegionPart;
import mindustry.entities.part.ShapePart;
import mindustry.entities.pattern.*;
import mindustry.entities.units.WeaponMount;
import mindustry.game.Team;
import mindustry.gen.*;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.MultiPacker;
import mindustry.graphics.Pal;
import mindustry.type.StatusEffect;
import mindustry.type.UnitType;
import mindustry.type.Weapon;
import mindustry.type.weapons.PointDefenseWeapon;
import mindustry.type.weapons.RepairBeamWeapon;
import mindustry.world.meta.BlockFlag;
import mindustry.world.meta.Env;
import newhorizon.NHSetting;
import newhorizon.NewHorizon;
import newhorizon.content.units.AirUnitTypes;
import newhorizon.content.units.CoreUnitTypes;
import newhorizon.content.units.GroundUnitTypes;
import newhorizon.content.weapons.AirWeapons;
import newhorizon.content.weapons.NHWeapons;
import newhorizon.content.units.AncientUnitTypes;
import newhorizon.content.units.NavyUnitTypes;
import newhorizon.expand.bullets.behavior.basic.*;
import newhorizon.expand.bullets.behavior.laser.*;
import newhorizon.expand.bullets.behavior.point.*;
import newhorizon.expand.bullets.behavior.common.*;
import newhorizon.expand.bullets.drawer.*;
import newhorizon.expand.bullets.trail.*;
import newhorizon.expand.bullets.type.*;
import newhorizon.expand.entities.UltFire;
import newhorizon.expand.units.AdaptedTimedKillUnit;
import newhorizon.expand.units.AncientEngine;
import newhorizon.expand.units.BoostAbility;
import newhorizon.expand.units.EnergyUnit;
import newhorizon.expand.units.ablility.AdaptedHealAbility;
import newhorizon.expand.units.ablility.HealFieldAbility;
import newhorizon.expand.units.ablility.ShockWaveAbility;
import newhorizon.expand.units.ablility.TurretShield;
import newhorizon.expand.units.ai.InterceptorAI;
import newhorizon.expand.units.ai.ProbeAI;
import newhorizon.expand.units.ai.SniperAI;
import newhorizon.expand.units.ai.SurroundAI;
import newhorizon.expand.units.unitEntity.NucleoidEntity;
import newhorizon.expand.units.unitEntity.PesterEntity;
import newhorizon.expand.units.unitEntity.ProbeEntity;
import newhorizon.expand.units.probe.ProbeMiningAI;
import newhorizon.expand.units.probe.ProbeMiningEntity;
import newhorizon.expand.units.probe.ProbeFactoryPart;
import newhorizon.expand.units.probe.ProbeProductionCommandAI;
import newhorizon.expand.units.probe.ProbeScannerAI;
import newhorizon.expand.units.probe.ProbeScannerEntity;
import newhorizon.expand.units.unitType.AncientUnitType;
import newhorizon.expand.units.unitType.NHUnitType;
import newhorizon.expand.units.unitType.ProbePhantomUnitType;
import newhorizon.expand.units.unitType.ProbeUnitType;
import newhorizon.expand.units.unitType.content.Destruction;
import newhorizon.util.func.NHFunc;
import newhorizon.util.func.NHInterp;
import newhorizon.util.func.NHPixmap;
import newhorizon.util.game.PosLightning;
import newhorizon.util.graphic.DrawFunc;
import newhorizon.util.graphic.EffectWrapper;
import newhorizon.util.graphic.OptionalMultiEffect;
import newhorizon.content.bullets.TurretBullets;
import newhorizon.content.bullets.UnitBullets;

import static arc.graphics.g2d.Draw.color;
import static arc.graphics.g2d.Lines.*;
import static arc.math.Angles.randLenVectors;
import static mindustry.Vars.*;

public class NHUnitTypes {
    public static final Color OColor = Color.valueOf("565666");

    public static final byte
            ANCIENT_GROUND = 10, ANCIENT_AIR = 11,
            OTHERS = Byte.MIN_VALUE,
            GROUND_LINE_1 = 0, AIR_LINE_1 = 1, AIR_LINE_2 = 2, ENERGY_LINE_1 = 3, NAVY_LINE_1 = 6;

    public static UnitCommand probeProductionCommand = new UnitCommand(
            "new-horizon-probe-production",
            "production",
            unit -> new ProbeProductionCommandAI()
    );
    public static Seq<StatusEffect> statuses;

    static {
        EntityMapping.nameMap.put(NewHorizon.name("air-raid-missile"), AdaptedTimedKillUnit::new);
    }

    public static void load() {
        NHWeapons.load();
        AirWeapons.load();

        CoreUnitTypes.load();
        GroundUnitTypes.load();
        AirUnitTypes.load();

        NavyUnitTypes.load();
        AncientUnitTypes.load();
    }

    public static void immunise(UnitType type) {
        if (statuses == null) {
            statuses = Vars.content.statusEffects().copy();
            statuses.retainAll(s -> s.disarm || s.damage > 0 || s.healthMultiplier * s.reloadMultiplier * s.buildSpeedMultiplier * s.speedMultiplier < 1);
            statuses.add(NHStatusEffects.scannerDown);
            statuses.remove(StatusEffects.overclock);
            statuses.remove(StatusEffects.overdrive);
            statuses.remove(NHStatusEffects.stronghold);
            statuses.remove(NHStatusEffects.quantization);
            statuses.add(StatusEffects.wet);
            statuses.add(StatusEffects.unmoving);
        }

        type.immunities.addAll(statuses);
    }
}
