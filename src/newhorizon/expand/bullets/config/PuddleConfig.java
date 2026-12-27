package newhorizon.expand.bullets.config;

import mindustry.content.Liquids;
import mindustry.entities.bullet.BulletType;
import mindustry.type.Liquid;

public class PuddleConfig extends BulletConfig {
    public int puddles = 0;
    public float puddleRange = 0f;
    public float puddleAmount = 5f;
    public Liquid puddleLiquid = Liquids.water;

    public PuddleConfig() {
    }

    public PuddleConfig(int puddles, Liquid puddleLiquid) {
        this.puddles = puddles;
        this.puddleLiquid = puddleLiquid;
    }

    @Override
    public void apply(BulletType type) {
        type.puddles = puddles;
        type.puddleRange = puddleRange;
        type.puddleAmount = puddleAmount;
        type.puddleLiquid = puddleLiquid;
    }
}
