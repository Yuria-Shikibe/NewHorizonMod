package newhorizon.expand.bullets.behavior.laser;

import newhorizon.expand.bullets.*;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.math.geom.Position;
import arc.math.geom.Vec2;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.entities.Damage;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Building;
import mindustry.gen.Bullet;
import mindustry.gen.Healthc;
import mindustry.gen.Hitboxc;
import mindustry.graphics.Drawf;
import newhorizon.expand.bullets.BulletDataBehavior;
import newhorizon.util.graphic.DrawFunc;

public class SapLaserBehavior extends BulletDataBehavior {
    public float length = 100f;
    public float lengthRand = 0f;
    public float sapStrength = 0.5f;
    public float width = 0.4f;
    public Color color = Color.white;
    public boolean moveTarget = false;
    public String sprite = "laser";

    protected TextureRegion laser, laserEnd;

    @Override
    public BulletDataBehavior copy() {
        SapLaserBehavior copy = new SapLaserBehavior();
        copy.length = length;
        copy.lengthRand = lengthRand;
        copy.sapStrength = sapStrength;
        copy.width = width;
        copy.color = color;
        copy.moveTarget = moveTarget;
        copy.sprite = sprite;
        return copy;
    }

    @Override
    public int order() {
        return 300;
    }

    @Override
    public void load(BulletType type) {
        if (!Vars.headless) {
            laser = Core.atlas.find(sprite);
            laserEnd = Core.atlas.find(sprite + "-end");
        }
    }

    @Override
    public void init(BulletType type, Bullet b) {
        clear(b);

        float len = Mathf.random(length, length + lengthRand);
        Healthc target = Damage.linecast(b, b.x, b.y, b.rotation(), len);

        if (target != null) {
            float result = Math.max(Math.min(target.health(), type.damage), 0);

            if (b.owner instanceof Healthc h) {
                h.heal(result * sapStrength);
            }
        }

        if (target instanceof Hitboxc hit) {
            hit.collision(b, hit.x(), hit.y());
            b.collision(hit, hit.x(), hit.y());
        } else if (target instanceof Building tile) {
            if (tile.collide(b)) {
                tile.collision(b);
                type.hit(b, tile.x, tile.y);
            }
        } else {
            set(b, new Vec2().trns(b.rotation(), len).add(b.x, b.y));
            return;
        }

        set(b, target);
    }

    @Override
    public void draw(BulletType type, Bullet b) {
        Position target = get(b);
        if (target == null) return;

        if (moveTarget) {
            Tmp.v1.set(target);
        } else {
            Tmp.v1.set(target).lerp(b, b.fin());
        }

        Draw.color(color);
        DrawFunc.laser(laser, laserEnd, b.x, b.y, Tmp.v1.x, Tmp.v1.y, width * b.fout());
        Draw.reset();

        Drawf.light(b.x, b.y, Tmp.v1.x, Tmp.v1.y, 15f * b.fout(), type.lightColor, type.lightOpacity);
    }

    @Override
    public void removed(BulletType type, Bullet b) {
        clear(b);
    }
}
