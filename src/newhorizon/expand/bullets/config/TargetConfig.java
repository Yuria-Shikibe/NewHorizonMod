package newhorizon.expand.bullets.config;

import mindustry.entities.UnitSorts;
import mindustry.entities.Units.Sortf;
import mindustry.entities.bullet.BulletType;

public class TargetConfig extends BulletConfig {
    public boolean targetBlocks = true;
    public boolean targetMissiles = true;
    public Sortf unitSort = UnitSorts.closest;

    public TargetConfig() {
    }

    public TargetConfig(boolean targetBlocks, boolean targetMissiles) {
        this.targetBlocks = targetBlocks;
        this.targetMissiles = targetMissiles;
    }

    @Override
    public void apply(BulletType type) {
        type.targetBlocks = targetBlocks;
        type.targetMissiles = targetMissiles;
        type.unitSort = unitSort;
    }
}
