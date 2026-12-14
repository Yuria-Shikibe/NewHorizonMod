package newhorizon.expand.block.special;

import arc.Core;
import arc.audio.Sound;
import arc.func.Cons;
import arc.graphics.Color;
import arc.math.Mathf;
import arc.math.geom.Position;
import arc.math.geom.Vec2;
import arc.struct.EnumSet;
import arc.struct.Seq;
import arc.util.Strings;
import arc.util.Time;
import arc.util.Tmp;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.entities.Damage;
import mindustry.entities.Effect;
import mindustry.entities.Units;
import mindustry.entities.bullet.BulletType;
import mindustry.game.Team;
import mindustry.gen.Sounds;
import mindustry.graphics.Drawf;
import mindustry.graphics.Pal;
import mindustry.type.StatusEffect;
import mindustry.ui.Bar;
import mindustry.world.blocks.power.PowerGenerator;
import mindustry.world.meta.BlockFlag;
import mindustry.world.meta.Stat;
import mindustry.world.meta.StatUnit;
import mindustry.world.meta.StatValues;
import newhorizon.content.FxBuilder;
import newhorizon.content.FxPresets;
import newhorizon.content.NHSounds;
import newhorizon.expand.bullets.behavior.common.HyperReactorBurstBehavior;
import newhorizon.expand.bullets.drawer.ReactorBurstDrawer;
import newhorizon.expand.bullets.type.NHBasicBulletType;
import newhorizon.util.game.PosLightning;
import newhorizon.util.graphic.DrawFunc;

import static arc.graphics.g2d.Draw.color;
import static arc.graphics.g2d.Lines.*;
import static arc.math.Angles.randLenVectors;
import static mindustry.Vars.tilesize;


public class HyperReactor extends PowerGenerator {
    private static final Effect install_hyperReactor = new Effect(30f, e -> {
        color(e.color, Color.white, e.fout() * 0.55f);
        stroke(2.5f * e.fout());
        circle(e.x, e.y, 75f * e.fin());

        stroke(1.3f * e.fslope());
        circle(e.x, e.y, 45f * e.fin());

        for (int i = 0; i < 4; i++) {
            DrawFunc.tri(e.x, e.y, e.rotation * (e.fout() + 1) / 3, e.rotation * 27f * Mathf.curve(e.fin(), 0, 0.12f) * e.fout(), i * 90);
        }
        Drawf.light(e.x, e.y, e.fout() * 80f, e.color, 0.7f);
    });
    public static final float minWarmup = 0.075f;

    public float warmupSpeed = 0.0015f;
    public float disabledSpeed = 0.015f;
    public float itemDuration = 360f;

    public float structureLim = 0.3f;
    public float beginDamageScl = 0.01f;
    public float destroyedExplodeLimit = 0.5f;

    public int updateLightning;
    public int updateLightningRand;
    public float lightningRange = 160f;
    public int lightningLen = 4;
    public int lightningLenRand = 8;
    public float lightningDamage = 120f;
    public int subNum = 1;
    public int subNumRand = 1;

    public Seq<StatusEffect> toApplyStatus = new Seq<>();
    public float statusRange = 480;
    public float statusDuration = 15 * 60;

    public Cons<HyperGeneratorBuild> explodeAction = entity -> {
    };
    public Cons<Position> explodeSub = entity -> {
    };
    public float explosionRadius;
    public float explosionDamage;

    public float maxVelScl = 1.25f, minVelScl = 0.75f;
    public float maxTimeScl = 1.25f, minTimeScl = 0.75f;

    public float gateSize = 5f;
    public float effectCircleSize = -1;
    public float triWidth = 6f;
    public float triLength = 100f;
    public Effect updateEffect = FxPresets.circle;
    public Effect workEffect = (new Effect(30f, e -> {
        color(e.color, Color.white, e.fout() * 0.75f);
        stroke(2 * e.fout());
        randLenVectors(e.id, 6, 3 + e.rotation * e.fin(), (x, y) -> lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), e.fslope() * 14 + 4));
    }));
    public float updateEffectDiv = 20f;
    public float updateEffectSize = 20f;
    public float effectSinScl = 0.75f;
    public float effectSinMag = 0.11f;
    public Color effectColor = Color.white;

    public float workShake = 8f;
    public Sound workSound = Sounds.explosionQuad;
    public float attract = 8f;
    protected BulletType destroyed;

    public HyperReactor(String name) {
        super(name);
        this.hasPower = true;
        this.hasLiquids = true;
        this.liquidCapacity = 30.0F;
        this.hasItems = true;
        this.outputsPower = this.consumesPower = true;
        baseExplosiveness = 1000;
        this.explosionRadius = 220f;
        this.explosionDamage = 14000f;

        flags = EnumSet.of(BlockFlag.reactor, BlockFlag.generator);
    }

    public void setBars() {
        super.setBars();

        addBar("power", (HyperGeneratorBuild entity) -> new Bar(() ->
                Core.bundle.format("bar.poweroutput",
                        Strings.fixed(Math.max(entity.getPowerProduction() - consPower.usage, 0) * 60 * entity.timeScale(), 1)),
                () -> Pal.powerBar,
                () -> entity.productionEfficiency));
    }

    public void setStats() {
        super.setStats();
        if (this.hasItems) {
            this.stats.add(Stat.productionTime, this.itemDuration / 60.0F, StatUnit.seconds);
        }

        stats.add(Stat.abilities, StatValues.statusEffects(toApplyStatus));
        stats.add(Stat.abilities, statusRange / tilesize, StatUnit.blocks);
        stats.add(Stat.abilities, statusDuration / 6f, StatUnit.seconds);
    }

    @Override
    public void init() {
        super.init();
        if (effectCircleSize < 0) effectCircleSize = size * Vars.tilesize / 6f;
        clipSize = Math.max(clipSize, tilesize * size * 8f);
        destroyed = new NHBasicBulletType() {{
            effect(600f);

            absorbable = hittable = false;
            speed = 0f;
            lightning = 3;
            lightningDamage = HyperReactor.this.lightningDamage / 2f;
            damage = splashDamage = lightningDamage / 1.5f;
            splashDamageRadius = 38f;

            hitColor = lightColor = lightningColor = HyperReactor.this.effectColor;

            despawnEffect = FxBuilder.circleOut(hitColor, HyperReactor.this.lightningRange * 1.5f);
            hitEffect = FxPresets.collapserBulletExplode;
            hitShake = despawnShake = 80f;
            despawnSound = NHSounds.blastArc9000;

            HyperReactorBurstBehavior burst = new HyperReactorBurstBehavior();
            burst.lightningRange = HyperReactor.this.lightningRange;
            burst.attract = HyperReactor.this.attract;
            burst.size = HyperReactor.this.size;
            burst.explosionRadius = HyperReactor.this.explosionRadius;
            burst.baseExplosiveness = HyperReactor.this.baseExplosiveness;
            burst.minVelScl = HyperReactor.this.minVelScl;
            burst.maxVelScl = HyperReactor.this.maxVelScl;
            burst.minTimeScl = HyperReactor.this.minTimeScl;
            burst.maxTimeScl = HyperReactor.this.maxTimeScl;
            burst.subNum = HyperReactor.this.subNum;
            burst.subNumRand = HyperReactor.this.subNumRand;
            burst.updateLightning = HyperReactor.this.updateLightning;
            burst.updateLightningRand = HyperReactor.this.updateLightningRand;
            burst.effectColor = HyperReactor.this.effectColor;
            burst.updateEffect2 = FxBuilder.blast(hitColor, HyperReactor.this.lightningRange / 2f);
            burst.updateEffect1 = FxBuilder.circleOut(HyperReactor.this.effectColor, HyperReactor.this.lightningRange * 0.75f);
            behavior(burst);

            ReactorBurstDrawer drawer = new ReactorBurstDrawer();
            drawer.color = HyperReactor.this.effectColor;
            drawer.size = HyperReactor.this.size;
            drawer.triWidth = HyperReactor.this.triWidth;
            drawer.triLength = HyperReactor.this.triLength;
            drawer.lightningRange = HyperReactor.this.lightningRange;
            behavior(drawer);
        }};
    }


    public class HyperGeneratorBuild extends GeneratorBuild {
        public float progress;
        public float warmup;
        private final Vec2[] lightningData = new Vec2[16];
        private int lightningIndex;

        {
            for (int i = 0; i < lightningData.length; i++) lightningData[i] = new Vec2();
        }


        @Override
        public void updateTile() {
            super.updateTile();
            if (efficiency > 0) {
                if (this.timer(0, itemDuration / edelta())) {
                    if (warmup > destroyedExplodeLimit) {
                        workSound.at(this, Mathf.random(0.9f, 1.1f));
                        install_hyperReactor.at(x, y, effectCircleSize / 1.5f * (warmup + 0.3f), effectColor);
                        Effect.shake(workShake, workShake, this);
                        if (Mathf.chanceDelta(warmup / 2))
                            PosLightning.createRandomRange(Team.derelict, this, lightningRange, effectColor, true, lightningDamage * Math.max(Mathf.curve(1 - health / maxHealth(), structureLim, 1f) + beginDamageScl, 0.001f), lightningLen + Mathf.random(lightningLenRand), PosLightning.WIDTH, subNum + Mathf.random(subNumRand), updateLightning + Mathf.random(updateLightningRand), point -> {
                                FxPresets.lightningHitLarge.at(point.getX(), point.getY(), effectColor);
                            });

                        if (optionalEfficiency > 0) {
                            Units.nearby(team, x, y, statusRange, u -> {
                                Fx.chainLightning.at(x, y, 0, effectColor, u);
                                toApplyStatus.each(s -> {
                                    u.apply(s, statusDuration);
                                });

                                u.healFract(2.5f);
                            });
                        }
                    }

                    this.consume();
                }
                progress += edelta();
                if (Mathf.equal(warmup, 1.0F, 0.0015F)) {
                    warmup = 1.0F;
                } else warmup = Mathf.lerpDelta(warmup, 1, warmupSpeed + (Mathf.num(Vars.net.active()) * 0.025f));
            } else {
                if (Mathf.equal(warmup, 0F, 0.0015F)) {
                    warmup = 0F;
                } else warmup = Mathf.lerpDelta(warmup, 0, disabledSpeed);
            }
            productionEfficiency = Mathf.pow(warmup, 5.0F);

            if (warmup > minWarmup) {
                for (int i : Mathf.signs) {
                    if (Mathf.chance(warmup / updateEffectDiv))
                        updateEffect.at(x + i * Mathf.random(effectCircleSize), y + i * Mathf.random(effectCircleSize), updateEffectSize * warmup, effectColor);
                }
                if (Mathf.chanceDelta(Mathf.curve(1 - health / maxHealth(), structureLim, 1f) / 25f)) {
                    PosLightning.createRandomRange(Team.derelict, this, lightningRange, effectColor, true, lightningDamage * (Mathf.curve(1 - health / maxHealth(), structureLim, 1f) + beginDamageScl), lightningLen + Mathf.random(lightningLenRand), PosLightning.WIDTH, subNum + Mathf.random(subNumRand), updateLightning + Mathf.random(updateLightningRand), point -> {
                        FxPresets.lightningHitLarge.at(point.getX(), point.getY(), effectColor);
                    });
                }
                if (Mathf.chanceDelta(warmup / updateEffectDiv * 1.5f))
                    workEffect.at(x, y, updateEffectSize * 3f * warmup, effectColor);
                if (Mathf.chanceDelta(warmup / updateEffectDiv * 3f)) {
                    Tmp.v1.rnd(size * tilesize * warmup * 0.9f).add(tile);
                    Vec2 data = lightningData[lightningIndex++ % lightningData.length];
                    data.set(Tmp.v1);
                    FxPresets.chainLightningFade.at(x, y, 12f, effectColor, data);
                }
                if (Mathf.chanceDelta(warmup / updateEffectDiv * 2f)) {
                    Tmp.v1.rnd(size * tilesize * warmup * 1.5f).add(tile);
                    Vec2 data = lightningData[lightningIndex++ % lightningData.length];
                    data.set(Tmp.v1);
                    FxPresets.chainLightningFadeReversed.at(x, y, 12f, effectColor, data);
                }
            }
        }

        @Override
        public float warmup() {
            return warmup;
        }

        @Override
        public void onDestroyed() {
            super.onDestroyed();
            if (warmup < destroyedExplodeLimit) return;
            explodeAction.get(this);
            int i;

            destroyed.create(this, Team.derelict, x, y, 0);

            for (i = 0; i < 30; i++) {
                Time.run(Mathf.random(80f), () -> {
                    explodeSub.get(this);
                    Sounds.explosion.at(this);
                });
            }

            for (i = 0; i < 10; i++) {
                Time.run(i * (3 + Mathf.random(2f)), () -> {
                    explodeSub.get(this);
                    Sounds.explosion.at(this);
                    PosLightning.createRandomRange(Team.derelict, this, lightningRange * 3f, effectColor, true, lightningDamage, lightningLen + Mathf.random(lightningLenRand), PosLightning.WIDTH, subNum + Mathf.random(subNumRand), updateLightning + Mathf.random(updateLightningRand), point -> {
                        FxPresets.lightningHitLarge.at(point.getX(), point.getY(), effectColor);
                    });
                });
            }

            Sounds.explosion.at(this);
            Effect.shake(6.0F, 16.0F, x, y);

            for (i = 0; i < 7; ++i) {
                Time.run((float) Mathf.random(80), () -> {
                    FxPresets.hyperExplode.at(x + Mathf.range(size * Vars.tilesize), y + Mathf.range(size * Vars.tilesize), effectColor);
                    FxPresets.hyperCloud.at(x + Mathf.range(size * Vars.tilesize), y + Mathf.range(size * Vars.tilesize), effectColor);
                    FxPresets.circle.at(x + Mathf.range(size * Vars.tilesize), y + Mathf.range(size * Vars.tilesize), explosionRadius, effectColor);
                });
            }

            Damage.damage(x, y, explosionRadius, explosionDamage);
        }

        public float ambientVolume() {
            return this.warmup;
        }

        @Override
        public void drawSelect() {
            super.drawSelect();
            Drawf.dashCircle(x, y, statusRange, team.color);
        }

        @Override
        public void read(Reads read, byte revision) {
            super.read(read, revision);
            this.warmup = read.f();
        }

        @Override
        public void write(Writes write) {
            super.write(write);
            write.f(warmup);
        }
    }
}
