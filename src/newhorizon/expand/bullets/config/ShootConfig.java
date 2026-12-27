package newhorizon.expand.bullets.config;

import mindustry.entities.bullet.BulletType;

public class ShootConfig extends BulletConfig {
    public float angleOffset = 0f;
    public float randomAngleOffset = 0f;
    public float inaccuracy = 0f;
    public boolean ignoreSpawnAngle = false;
    public float createChance = 1f;
    public float ammoMultiplier = 2f;
    public float reloadMultiplier = 1f;
    public float recoil = 0f;
    public boolean killShooter = false;
    public boolean instantDisappear = false;

    public ShootConfig() {
    }

    public ShootConfig(float inaccuracy) {
        this.inaccuracy = inaccuracy;
    }

    public ShootConfig(float inaccuracy, float ammoMultiplier) {
        this.inaccuracy = inaccuracy;
        this.ammoMultiplier = ammoMultiplier;
    }

    @Override
    public void apply(BulletType type) {
        type.angleOffset = angleOffset;
        type.randomAngleOffset = randomAngleOffset;
        type.inaccuracy = inaccuracy;
        type.ignoreSpawnAngle = ignoreSpawnAngle;
        type.createChance = createChance;
        type.ammoMultiplier = ammoMultiplier;
        type.reloadMultiplier = reloadMultiplier;
        type.recoil = recoil;
        type.killShooter = killShooter;
        type.instantDisappear = instantDisappear;
    }
}
