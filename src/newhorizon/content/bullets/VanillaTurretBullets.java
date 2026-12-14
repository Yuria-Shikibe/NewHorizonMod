package newhorizon.content.bullets;

import mindustry.content.Blocks;
import mindustry.entities.bullet.BulletType;
import mindustry.world.blocks.defense.turrets.Turret;
import newhorizon.expand.bullets.type.NHLaserBulletType;

public class VanillaTurretBullets {
    public static BulletType
            duo_energy;

    public static void load() {
        duo_energy = new NHLaserBulletType(30f) {{
            length = ((Turret) Blocks.duo).range;
            width = 8f;
        }};

    }
}
