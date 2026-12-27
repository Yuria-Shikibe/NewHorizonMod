package newhorizon.expand.bullets.config;

import mindustry.entities.bullet.BulletType;

public class HomingConfig extends BulletConfig {
    public float homingDelay = -1f;
    public float homingPower = 0f;
    public float homingRange = 50f;
    public float followAimSpeed = 0f;
    public float weaveMag = 0f;
    public float weaveScale = 1f;
    public boolean weaveRandom = true;
    public float rotateSpeed = 0f;

    public HomingConfig() {
    }

    public HomingConfig(float homingPower, float homingRange) {
        this.homingPower = homingPower;
        this.homingRange = homingRange;
    }

    public HomingConfig(float homingDelay, float homingPower, float homingRange) {
        this.homingDelay = homingDelay;
        this.homingPower = homingPower;
        this.homingRange = homingRange;
    }

    @Override
    public void apply(BulletType type) {
        type.homingDelay = homingDelay;
        type.homingPower = homingPower;
        type.homingRange = homingRange;
        type.followAimSpeed = followAimSpeed;
        type.weaveMag = weaveMag;
        type.weaveScale = weaveScale;
        type.weaveRandom = weaveRandom;
        type.rotateSpeed = rotateSpeed;
    }
}
