package newhorizon.expand.bullets.behavior.common;

import arc.audio.Sound;
import arc.func.Cons;
import arc.math.Mathf;
import arc.math.geom.Position;
import arc.math.geom.Vec2;
import arc.util.Tmp;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.gen.Sounds;
import newhorizon.NHSetting;
import newhorizon.content.FxPresets;
import newhorizon.expand.bullets.BehaviorHolder;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.expand.bullets.behavior.point.PosLightningBehavior;
import newhorizon.expand.bullets.drawer.LightningLinkerDrawer;
import newhorizon.expand.bullets.type.NHBasicBulletType;
import newhorizon.expand.bullets.type.NHPointBulletType;
import newhorizon.util.game.PosLightning;

public class LightningLinkerPreset implements BulletBehavior {
    public static final Vec2 randVec = new Vec2();

    public float hitSpacing = 10f;
    public float size = 30f;
    public float linkRange = 240f;
    public float boltWidth = PosLightning.WIDTH;
    public float randomGenerateRange = -1f;
    public float randomGenerateChance = 0.03f;
    public float randomLightningChance = 0.1f;
    public int randomLightningNum = 4;
    public Sound randomGenerateSound = Sounds.beamPlasma;
    public Cons<Position> hitModifier = p -> {};
    public float range = -1f;
    public int maxHit = 20;
    public int boltNum = 1;
    public int effectLingtning = 2;
    public float effectLightningChance = 0.35f;
    public float effectLightningLength = -1f;
    public float effectLightningLengthRand = -1f;
    public float trueHitChance = 0.66f;
    public boolean drawCircle = true;
    public Effect slopeEffect, liHitEffect, spreadEffect;

    private NHPointBulletType strikeFrag;
    private FragIntervalBehavior intervalFrag;
    private FragIntervalBehavior randomFrag;
    private FragHitBehavior despawnFrag;

    public LightningLinkerPreset() {
        liHitEffect = FxPresets.lightningHitSmall;

        strikeFrag = new NHPointBulletType();
        strikeFrag.speed = 0f;
        strikeFrag.lifetime = 1f;
        strikeFrag.damage = 0f;
        strikeFrag.instantDisappear = true;
        strikeFrag.collides = false;
        strikeFrag.collidesAir = strikeFrag.collidesGround = true;
        strikeFrag.hittable = strikeFrag.absorbable = false;
        strikeFrag.keepVelocity = false;
        strikeFrag.hitEffect = liHitEffect;
        strikeFrag.despawnEffect = Fx.none;
        strikeFrag.behavior(new PosLightningBehavior() {{
            pointTarget = true;
        }});

        intervalFrag = new FragIntervalBehavior();
        intervalFrag.fragBullet = strikeFrag;
        intervalFrag.interval = 10f;

        randomFrag = new FragIntervalBehavior();
        randomFrag.fragBullet = strikeFrag;
        randomFrag.interval = 0f;
        randomFrag.chance = 0.03f;
        randomFrag.targetMode = FragBehavior.TargetMode.RANDOM;
        randomFrag.randomRange = 200f;

        despawnFrag = new FragHitBehavior();
        despawnFrag.fragBullet = strikeFrag;
        despawnFrag.fragOnHit = false;
        despawnFrag.fragOnDespawn = true;
        despawnFrag.targetMode = FragBehavior.TargetMode.RANDOM;
        despawnFrag.fragBullets = 1;
        despawnFrag.fragRandomSpread = 0f;
        despawnFrag.fragOffsetMin = 0f;
        despawnFrag.fragOffsetMax = 0f;
        despawnFrag.fragVelocityMin = 1f;
        despawnFrag.fragVelocityMax = 1f;
    }

    public static LightningLinkerPreset apply(NHBasicBulletType type) {
        LightningLinkerPreset preset = new LightningLinkerPreset();
        type.behavior(preset);
        type.behavior(new LightningLinkerDrawer());
        return preset;
    }

    public static LightningLinkerPreset find(BulletType type) {
        return type instanceof BehaviorHolder holder ? holder.findBehavior(LightningLinkerPreset.class) : null;
    }

    @Override
    public LightningLinkerPreset copy() {
        LightningLinkerPreset copy = new LightningLinkerPreset();
        copy.hitSpacing = hitSpacing;
        copy.size = size;
        copy.linkRange = linkRange;
        copy.boltWidth = boltWidth;
        copy.randomGenerateRange = randomGenerateRange;
        copy.randomGenerateChance = randomGenerateChance;
        copy.randomLightningChance = randomLightningChance;
        copy.randomLightningNum = randomLightningNum;
        copy.randomGenerateSound = randomGenerateSound;
        copy.hitModifier = hitModifier;
        copy.range = range;
        copy.maxHit = maxHit;
        copy.boltNum = boltNum;
        copy.effectLingtning = effectLingtning;
        copy.effectLightningChance = effectLightningChance;
        copy.effectLightningLength = effectLightningLength;
        copy.effectLightningLengthRand = effectLightningLengthRand;
        copy.trueHitChance = trueHitChance;
        copy.drawCircle = drawCircle;
        copy.slopeEffect = slopeEffect;
        copy.liHitEffect = liHitEffect;
        copy.spreadEffect = spreadEffect;
        copy.strikeFrag = (NHPointBulletType) strikeFrag.copy();
        copy.intervalFrag = (FragIntervalBehavior) intervalFrag.copy();
        copy.randomFrag = (FragIntervalBehavior) randomFrag.copy();
        copy.despawnFrag = (FragHitBehavior) despawnFrag.copy();
        copy.intervalFrag.fragBullet = copy.strikeFrag;
        copy.randomFrag.fragBullet = copy.strikeFrag;
        copy.despawnFrag.fragBullet = copy.strikeFrag;
        return copy;
    }

    @Override
    public void load(BulletType type) {
        if (slopeEffect == null) slopeEffect = new Effect(25f, e -> {
            if (!(e.data instanceof Integer)) return;
            int i = e.data();
            arc.graphics.g2d.Draw.color(((BasicBulletType) type).backColor);
            arc.math.Angles.randLenVectors(e.id, (int) (size / 8f), size / 4f + size * 2f * e.fin(), (x, y) -> arc.graphics.g2d.Fill.circle(e.x + x, e.y + y, e.fout() * size / 1.65f));
            arc.graphics.g2d.Lines.stroke((i < 0 ? e.fin() : e.fout()) * 3f);
            arc.graphics.g2d.Lines.circle(e.x, e.y, (i > 0 ? e.fin() : e.fout()) * size * 1.1f);
        });

        if (spreadEffect == null) {
            spreadEffect = new Effect(32f, e -> arc.math.Angles.randLenVectors(e.id, 2, 6f + 45f * e.fin(), (x, y) -> {
                arc.graphics.g2d.Draw.color(((BasicBulletType) type).backColor);
                arc.graphics.g2d.Fill.circle(e.x + x, e.y + y, e.fout() * size / 2f);
                arc.graphics.g2d.Draw.color(((BasicBulletType) type).frontColor);
                arc.graphics.g2d.Fill.circle(e.x + x, e.y + y, e.fout() * (size / 3f - 1f));
            })).layer(mindustry.graphics.Layer.effect + 0.00001f);
        }

        if (effectLightningLength < 0f) effectLightningLength = size * 1.5f;
        if (effectLightningLengthRand < 0f) effectLightningLengthRand = size * 2f;

        configure(type);
    }

    @Override
    public void update(BulletType type, Bullet b) {
        Effect.shake(type.hitShake, type.hitShake, b);

        if (b.timer(4, hitSpacing)) {
            for (int i : Mathf.signs) {
                slopeEffect.at(b.x + Mathf.range(size / 4f), b.y + Mathf.range(size / 4f), b.rotation(), i);
            }
            spreadEffect.at(b);
        }

        if (Mathf.chanceDelta(effectLightningChance) && b.lifetime - b.time > PosLightning.lifetime && NHSetting.enableDetails()) {
            for (int i = 0; i < effectLingtning; i++) {
                Vec2 target = randVec.rnd(effectLightningLength + Mathf.random(effectLightningLengthRand)).add(b).add(Tmp.v1.set(b.vel).scl(PosLightning.lifetime / 2));
                PosLightning.createEffect(b, target, ((BasicBulletType) type).backColor, 1, boltWidth);
                FxPresets.lightningHitSmall.at(target.x, target.y, 20f, ((BasicBulletType) type).backColor);
            }
        }

        intervalFrag.update(type, b);
        randomFrag.update(type, b);
    }

    @Override
    public void despawned(BulletType type, Bullet b) {
        despawnFrag.despawned(type, b);
    }

    private void configure(BulletType type) {
        float directDamage = type.lightningDamage >= 0f ? type.lightningDamage : type.damage;

        strikeFrag.lightningColor = type.lightningColor == null ? ((BasicBulletType) type).backColor : type.lightningColor;
        strikeFrag.hitColor = type.hitColor;
        strikeFrag.hitEffect = liHitEffect;
        strikeFrag.status = type.status;
        strikeFrag.statusDuration = type.statusDuration;
        strikeFrag.collidesAir = type.collidesAir;
        strikeFrag.collidesGround = type.collidesGround;

        PosLightningBehavior lightning = strikeFrag.findBehavior(PosLightningBehavior.class);
        if (lightning != null) {
            lightning.boltNum = boltNum;
            lightning.hitModifier = hitModifier;
        }

        intervalFrag.interval = hitSpacing;
        intervalFrag.targetMode = FragBehavior.TargetMode.RANGE;
        intervalFrag.targetRange = linkRange;
        intervalFrag.maxTargets = maxHit;
        intervalFrag.fragDamage = directDamage;
        intervalFrag.fragBullet = strikeFrag;

        randomFrag.chance = randomGenerateRange > 0f ? randomGenerateChance : 0f;
        randomFrag.targetMode = FragBehavior.TargetMode.RANDOM;
        randomFrag.randomRange = randomGenerateRange;
        randomFrag.fragDamage = directDamage;
        randomFrag.fragBullet = randomGenerateRange > 0f ? strikeFrag : null;

        despawnFrag.targetMode = FragBehavior.TargetMode.RANDOM;
        despawnFrag.randomRange = randomGenerateRange;
        despawnFrag.fragDamage = type.splashDamage > 0f ? type.splashDamage : directDamage;
        despawnFrag.fragBullet = randomGenerateRange > 0f ? strikeFrag : null;
    }
}

