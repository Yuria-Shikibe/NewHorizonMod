package newhorizon.expand.block.turrets;

import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.g2d.*;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.Rand;
import arc.math.geom.Position;
import arc.math.geom.Rect;
import arc.math.geom.Vec2;
import arc.scene.ui.layout.Scl;
import arc.struct.Seq;
import arc.util.Time;
import arc.util.Tmp;
import arc.util.pooling.Pools;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.entities.effect.MultiEffect;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.gen.Fire;
import mindustry.graphics.Trail;
import mindustry.type.UnitType;
import mindustry.ui.Fonts;
import newhorizon.NHSetting;
import newhorizon.expand.entities.UltFire;
import newhorizon.util.func.NHFunc;
import newhorizon.util.func.NHInterp;
import newhorizon.util.game.PosLightning;
import newhorizon.util.graphic.DrawFunc;
import newhorizon.util.graphic.NHTrail;
import newhorizon.util.graphic.NHTrailPolyRenderer;
import newhorizon.util.graphic.OptionalMultiEffect;
import newhorizon.util.struct.Vec2Seq;
import static arc.graphics.g2d.Draw.rect;
import static arc.graphics.g2d.Draw.*;
import static arc.graphics.g2d.Lines.*;
import static arc.math.Angles.randLenVectors;
import static mindustry.Vars.state;
import static mindustry.Vars.tilesize;
import arc.Core;
import arc.util.Nullable;
import mindustry.entities.Effect;
import mindustry.game.Team;
import mindustry.type.Item;
import mindustry.world.Tile;
import mindustry.world.blocks.defense.turrets.ItemTurret;
import newhorizon.content.FxPresets;

import static mindustry.Vars.*;

public class CaptureableTurret extends ItemTurret {
    private static final Effect chargeSquare_captureableTurret = new Effect(90f, e -> {
        Draw.color(e.color, Color.white, e.fin() * 0.6f);
        randLenVectors(e.id, 12, 60 * e.fout(Interp.pow4Out), (x, y) -> {
            Fill.square(e.x + x, e.y + y, 5f * e.fin(), 45);
            Drawf.light(e.x + x, e.y + y, e.fin() * 9F, e.color, 0.7f);
        });

        Lines.stroke(2f * e.fin());
        Lines.circle(e.x, e.y, 80 * e.fout(Interp.pow5Out));
    });


    public float captureInvicibility = 60f * 7f;

    public float shakeOnDestroy = -1;
    public boolean cheatIfEnemy = true;
    public Effect replaceEffect = FxPresets.crossBlastArrow45;
    public Item fallbackItem = null;

    public CaptureableTurret(String name) {
        super(name);

        replaceable = false;
    }

    @Override
    public void init() {
        super.init();

        if (shakeOnDestroy < 0) {
            shakeOnDestroy = size;
        }

        if (!ammoTypes.isEmpty()) {
            fallbackItem = ammoTypes.keys().toSeq().first();
        }
    }

    @Override
    public boolean isVisible() {
        return state.rules.editor || state.rules.infiniteResources;
    }

    @Override
    public boolean canBreak(Tile tile) {
        return state.rules.editor || state.rules.infiniteResources;
    }

    public class CaptureableTurretBuild extends ItemTurretBuild {
        public Team lastDamage = Team.derelict;
        public float iframes = -1f;

        @Override
        public boolean canControl() {
            return playerControllable && !logicShooting;
        }

        @Override
        public void damage(@Nullable Team source, float damage) {
            if (iframes > 0) return;

            if (source != null && source != team) {
                lastDamage = source;
            }
            super.damage(source, damage);
        }

        @Override
        public void updateTile() {
            super.updateTile();

            iframes -= delta();

            if (cheating() && fallbackItem != null && acceptItem(null, fallbackItem)) {
                handleItem(null, fallbackItem);
            }
        }

        @Override
        public void changeTeam(Team next) {
            super.changeTeam(next);
        }

        @Override
        public boolean cheating() {
            return super.cheating() || (cheatIfEnemy && team == state.rules.waveTeam);
        }

        @Override
        public boolean canPickup() {
            return false;
        }

        @Override
        public void onDestroyed() {
            Effect.shake(shakeOnDestroy, shakeOnDestroy, x, y);

            FxPresets.square45_8_45.at(x, y, 0, lastDamage.color);
            chargeSquare_captureableTurret.at(x, y, 0, lastDamage.color);
            FxPresets.circleOut.at(x, y, tilesize * size, lastDamage.color);
            replaceEffect.at(x, y, lightRadius, lastDamage.color);
        }


        @Override
        public void afterDestroyed() {
            float rot = rotation;
            float warmup = warmupHold;

            if (!net.client()) {
                tile.setBlock(block, lastDamage);
                CaptureableTurretBuild b = (CaptureableTurretBuild) tile.build;
                b.rotation = rot;
                b.warmupHold = warmup;
            }

            //delay so clients don't destroy it afterwards
            Core.app.post(() -> {
                tile.setNet(block, lastDamage, 0);
            });

            //building does not exist on client yet
            if (!net.client()) {
                //core is invincible for several seconds to prevent recapture
                ((CaptureableTurretBuild) tile.build).iframes = captureInvicibility;
            }
        }
    }
}
