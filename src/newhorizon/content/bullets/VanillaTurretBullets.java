package newhorizon.content.bullets;

import arc.graphics.Color;
import arc.math.Mathf;
import mindustry.content.Blocks;
import mindustry.content.Fx;
import mindustry.content.StatusEffects;
import mindustry.entities.bullet.*;
import mindustry.entities.effect.MultiEffect;
import mindustry.entities.effect.ParticleEffect;
import mindustry.gen.Sounds;
import mindustry.world.blocks.defense.turrets.Turret;
import newhorizon.content.FxPresets;
import newhorizon.content.NHItems;
import newhorizon.content.NHLiquids;
import newhorizon.content.NHStatusEffects;
import newhorizon.expand.bullets.type.NHLaserBulletType;
import mindustry.entities.bullet.ArtilleryBulletType;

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
