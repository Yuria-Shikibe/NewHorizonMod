package newhorizon.expand.bullets.config;

import mindustry.entities.bullet.BulletType;

public class FireConfig extends BulletConfig {
    public boolean makeFire = false;
    public int incendAmount = 0;
    public float incendSpread = 8f;
    public float incendChance = 1f;

    public FireConfig() {
    }

    public FireConfig(int incendAmount) {
        this.incendAmount = incendAmount;
    }

    @Override
    public void apply(BulletType type) {
        type.makeFire = makeFire;
        type.incendAmount = incendAmount;
        type.incendSpread = incendSpread;
        type.incendChance = incendChance;
    }
}
