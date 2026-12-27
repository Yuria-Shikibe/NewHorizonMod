package newhorizon.expand.bullets.config;

import arc.struct.Seq;
import mindustry.entities.bullet.BulletType;

public class SpawnBulletsConfig extends BulletConfig {
    public Seq<BulletType> spawnBullets = new Seq<>();
    public float spawnBulletRandomSpread = 0f;
    public boolean circleShooter = false;
    public float circleShooterRadius = 13f;
    public float circleShooterRadiusSmooth = 10f;
    public float circleShooterRotateSpeed = 0.3f;

    public SpawnBulletsConfig() {
    }

    public SpawnBulletsConfig(BulletType... bullets) {
        if (bullets != null) {
            for (BulletType bullet : bullets) {
                if (bullet != null) spawnBullets.add(bullet);
            }
        }
    }

    @Override
    public void apply(BulletType type) {
        type.spawnBullets = spawnBullets;
        type.spawnBulletRandomSpread = spawnBulletRandomSpread;
        type.circleShooter = circleShooter;
        type.circleShooterRadius = circleShooterRadius;
        type.circleShooterRadiusSmooth = circleShooterRadiusSmooth;
        type.circleShooterRotateSpeed = circleShooterRotateSpeed;
    }
}
