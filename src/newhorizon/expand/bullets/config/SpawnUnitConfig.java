package newhorizon.expand.bullets.config;

import mindustry.entities.bullet.BulletType;
import mindustry.type.UnitType;

public class SpawnUnitConfig extends BulletConfig {
    public UnitType spawnUnit = null;
    public UnitType despawnUnit = null;
    public float despawnUnitChance = 1f;
    public int despawnUnitCount = 1;
    public float despawnUnitRadius = 0.1f;
    public boolean faceOutwards = false;

    public SpawnUnitConfig() {
    }

    public SpawnUnitConfig(UnitType spawnUnit) {
        this.spawnUnit = spawnUnit;
    }

    @Override
    public void apply(BulletType type) {
        type.spawnUnit = spawnUnit;
        type.despawnUnit = despawnUnit;
        type.despawnUnitChance = despawnUnitChance;
        type.despawnUnitCount = despawnUnitCount;
        type.despawnUnitRadius = despawnUnitRadius;
        type.faceOutwards = faceOutwards;
    }
}
