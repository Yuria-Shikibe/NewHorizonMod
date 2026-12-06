package newhorizon.expand.units.ablility;

import arc.graphics.Blending;
import arc.graphics.g2d.*;
import arc.math.geom.Position;
import arc.math.geom.Rect;
import arc.math.geom.Vec2;
import arc.scene.ui.layout.Scl;
import arc.util.pooling.Pools;
import mindustry.entities.effect.MultiEffect;
import mindustry.gen.Fire;
import mindustry.graphics.Trail;
import mindustry.type.UnitType;
import mindustry.ui.Fonts;
import newhorizon.NHSetting;
import newhorizon.expand.entities.UltFire;
import newhorizon.util.func.NHInterp;
import newhorizon.util.game.PosLightning;
import newhorizon.util.graphic.NHTrail;
import newhorizon.util.graphic.NHTrailPolyRenderer;
import newhorizon.util.graphic.OptionalMultiEffect;
import newhorizon.util.struct.Vec2Seq;
import static arc.graphics.g2d.Draw.rect;
import static arc.graphics.g2d.Draw.*;
import static arc.graphics.g2d.Lines.*;
import static arc.math.Angles.randLenVectors;
import static mindustry.Vars.state;
import static mindustry.Vars.tilesize;
import arc.Core;
import arc.func.Floatf;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.Rand;
import arc.struct.Seq;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.abilities.Ability;
import mindustry.gen.Building;
import mindustry.gen.Unit;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import newhorizon.content.FxBuilder;
import newhorizon.content.FxPresets;
import newhorizon.util.func.NHFunc;
import newhorizon.util.graphic.DrawFunc;

public class HealFieldAbility extends Ability {
    public static final float scanTime = 120f;
    public static final Interp scanInterp = Interp.pow5;
    protected static Effect scan = FxBuilder.healScan_healFieldAbility(scanTime, scanInterp);
    protected static Effect targeted = (new Effect(45f, e -> {
        Draw.color(e.color);
        Lines.stroke(4 * Mathf.curve(e.fin(), 0, 0.1f) * e.fout());
        Lines.square(e.x, e.y, e.rotation * e.fout(), 315 * e.fout(Interp.pow3In));
    }).followParent(true));
    public Color scanColor = Pal.heal;
    public float reloadTime = 60f, spawnX, spawnY;
    public float range = 800f;
    public float healMount = 0.15f;
    public float layer = Layer.bullet - 0.001f, blinkScl = 20f;
    public float effectRadius = 6f, sectorRad = 0.08f, rotateSpeed = 0.5f;
    public int sectors = 5;
    protected float reload;
    protected float curStroke;

    public HealFieldAbility(Color scanColor, float reloadTime, float spawnX, float spawnY, float range, float healMount) {
        this.scanColor = scanColor;
        this.reloadTime = reloadTime;
        this.spawnX = spawnX;
        this.spawnY = spawnY;
        this.range = range;
        this.healMount = healMount;
    }

    public HealFieldAbility(Color scanColor, float spawnTime, float range) {
        this.scanColor = scanColor;
        this.reloadTime = spawnTime;
        this.range = range;
    }

    public HealFieldAbility(Color scanColor, float spawnTime, float spawnX, float spawnY, float range) {
        this.scanColor = scanColor;
        this.reloadTime = spawnTime;
        this.spawnX = spawnX;
        this.spawnY = spawnY;
        this.range = range;
    }

    public void update(Unit unit) {


        reload += Time.delta;

        if (reload / reloadTime > 0.15f) curStroke = Mathf.lerp(curStroke, 1, 0.0075f);
        else curStroke = Mathf.lerp(curStroke, 0, 0.01f);

        if (reload >= reloadTime) {
            reload = reloadTime;

            NHFunc.extinguish(unit, range, Float.MAX_VALUE / 2);

            //noinspection SuspiciousNameCombination
            Tmp.v1.trns(unit.rotation, spawnY, spawnX).add(unit);
            Seq<Building> toHeal = new Seq<>();
            Vars.indexer.eachBlock(unit.team, Tmp.v1.x, Tmp.v1.y, range, b -> b.damaged() && b.within(Tmp.v1, range), toHeal::add);
            if (toHeal.isEmpty()) return;

            reload = 0;

            scan.at(Tmp.v1.x, Tmp.v1.y, range, scanColor);
            Seq<Building> bs = toHeal.sort((Floatf<Building>) Tmp.v1::angleTo).copy();

            Time.run(scanTime + 10, () -> {
                for (int i = 0; i < bs.size; i++) {
                    Building b = bs.get(i);

                    Time.run(i * 90f / bs.size, () -> {
                        if (!b.isValid()) return;
                        Fx.healBlockFull.at(b.x, b.y, b.block.size, scanColor, b.block);
                        b.healFract(healMount);
                    });
                }
            });
        }
    }

    @Override
    public void draw(Unit unit) {
        //noinspection SuspiciousNameCombination
        Tmp.v1.trns(unit.rotation, spawnY, spawnX).add(unit);
        Draw.z(Layer.effect);

        Draw.color(scanColor);
        float rx = Tmp.v1.x, ry = Tmp.v1.y;
        float orbRadius = effectRadius * reload / reloadTime;

        Fill.circle(rx, ry, orbRadius * 0.9f);
        Draw.color();
        Fill.circle(rx, ry, orbRadius / 2f * 0.9f);

        Lines.stroke(Mathf.clamp(orbRadius / 4, 2, 4) * (Mathf.absin(blinkScl, 0.15f) + 1), scanColor);

        Lines.square(rx, ry, orbRadius * 1.8f, Time.time * 1.5f);
        Lines.square(rx, ry, orbRadius * 2.4f, -Time.time);
        Lines.spikes(rx, ry, orbRadius * 2.6f, orbRadius, 4, Time.time * 1.25f);
        Lines.stroke(Mathf.clamp(range / 80, 3, 8) * curStroke * reload / reloadTime / 2);

        if (curStroke > 0) {
            for (int i = 0; i < sectors; i++) {
                float rot = unit.rotation + i * 360f / sectors + Time.time * rotateSpeed;
                Lines.arc(rx, ry, range * reload / reloadTime, sectorRad, rot);
            }
        }

        Drawf.light(rx, ry, range * 1.5f, scanColor, curStroke * 0.8f);

        Draw.reset();
    }

    public String localized() {
        return Core.bundle.get("ability.healfield");
    }
}
