package newhorizon.expand.bullets.config;

import mindustry.entities.bullet.BulletType;

public class MotionConfig extends BulletConfig {
    public float speed = 1f;
    public float velocityScaleRandMin = 1f;
    public float velocityScaleRandMax = 1f;
    public float accel = 0f;
    public float drag = 0f;
    public boolean keepVelocity = true;
    public boolean scaleKeepVelocity = false;
    public boolean sticky = false;
    public float stickyExtraLifetime = 0f;
    public float lifetime = 40f;
    public float lifeScaleRandMin = 1f;
    public float lifeScaleRandMax = 1f;
    public boolean scaleLife = false;
    public float optimalLifeFract = 0f;

    public MotionConfig() {
    }

    public MotionConfig(float speed) {
        this.speed = speed;
    }

    public MotionConfig(float speed, float lifetime) {
        this.speed = speed;
        this.lifetime = lifetime;
    }

    public MotionConfig(float speed, float accel, float drag, float lifetime) {
        this.speed = speed;
        this.accel = accel;
        this.drag = drag;
        this.lifetime = lifetime;
    }

    @Override
    public void apply(BulletType type) {
        type.speed = speed;
        type.velocityScaleRandMin = velocityScaleRandMin;
        type.velocityScaleRandMax = velocityScaleRandMax;
        type.accel = accel;
        type.drag = drag;
        type.keepVelocity = keepVelocity;
        type.scaleKeepVelocity = scaleKeepVelocity;
        type.sticky = sticky;
        type.stickyExtraLifetime = stickyExtraLifetime;
        type.lifetime = lifetime;
        type.lifeScaleRandMin = lifeScaleRandMin;
        type.lifeScaleRandMax = lifeScaleRandMax;
        type.scaleLife = scaleLife;
        type.optimalLifeFract = optimalLifeFract;
    }
}
