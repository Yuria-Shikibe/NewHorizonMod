package newhorizon.expand.bullets.config;

import mindustry.entities.bullet.BulletType;

public class PierceConfig extends BulletConfig {
    public boolean pierce = false;
    public boolean pierceBuilding = false;
    public int pierceCap = -1;
    public float pierceDamageFactor = 0f;
    public float maxDamageFraction = -1f;
    public boolean removeAfterPierce = true;

    public PierceConfig() {
    }

    public PierceConfig(int pierceCap) {
        this.pierceCap = pierceCap;
    }

    public PierceConfig(boolean pierce, int pierceCap) {
        this.pierce = pierce;
        this.pierceCap = pierceCap;
    }

    @Override
    public void apply(BulletType type) {
        type.pierce = pierce;
        type.pierceBuilding = pierceBuilding;
        type.pierceCap = pierceCap;
        type.pierceDamageFactor = pierceDamageFactor;
        type.maxDamageFraction = maxDamageFraction;
        type.removeAfterPierce = removeAfterPierce;
    }
}
