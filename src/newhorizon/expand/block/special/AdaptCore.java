package newhorizon.expand.block.special;

import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.graphics.g2d.TextureRegion;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.Rand;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.gen.Building;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.graphics.Trail;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.blocks.storage.CoreBlock;
import newhorizon.content.NHSounds;

import static arc.graphics.g2d.Draw.*;

public class AdaptCore extends CoreBlock {
    public static final Rand rand = new Rand();
    public static final Effect landEffect = new Effect(150, e -> {
        if(!(e.data instanceof Building building)) return;

        Draw.color(building.team.color);
        Draw.alpha(Interp.pow5Out.apply(e.fout()));
        float size = Interp.pow5Out.apply(e.fin()) * building.block.size * 8f;
        Fill.rect(e.x, e.y, size, size);
    });

    public AdaptCore(String name) {
        super(name);
        launchEffect = Fx.none;
        landSound = NHSounds.teleportIn;
        landDuration = 255f;
    }

    @Override
    public boolean displayShadow(Tile tile) {
        return !(tile.build instanceof AdaptCoreBuild build && (build.teleporting || build.revealPending)) && super.displayShadow(tile);
    }

    public class AdaptCoreBuild extends CoreBuild {
        protected static final float thrusterDuration = 90f;
        protected static final float revealDelay = 60f;

        protected final Runnable teleportDrawer = this::drawTeleport;
        protected final Runnable burstDrawer = this::drawLandingBurst;

        protected Trail[] trails;
        protected int[] trailLengths;
        protected float trailWidth;
        protected boolean teleporting;
        protected boolean revealPending;

        @Override
        public void beginLaunch(boolean launching) {
            super.beginLaunch(launching);

            teleporting = true;
            revealPending = false;
            if (!Vars.headless) Vars.renderer.blocks.updateShadow(this);

            if (trails == null) {
                int count = 4 + block.size * 5;
                trails = new Trail[count];
                trailLengths = new int[count];
                for (int i = 0; i < count; i++) {
                    trailLengths[i] = 16 + block.size * 8 + (i % 8) * 4;
                    trails[i] = new Trail(Math.round(trailLengths[i] * 0.5f));
                }
                trailWidth = 0.9f + block.size * 0.18f;
            }

            for (int i = 0; i < trails.length; i++) {
                trails[i].length = trailLengths[i];
                trails[i].clear();
            }
        }

        @Override
        public void endLaunch() {
            super.endLaunch();
            teleporting = false;

            if (Vars.headless || Vars.renderer.isLaunching()) {
                reveal();
            } else {
                revealPending = true;
            }

            for (Trail trail : trails) {
                Fx.trailFade.at(x, y, trailWidth, team.color, trail.copy());
            }

            landEffect.at(x, y, 0, this);
        }

        @Override
        public void updateTile() {
            super.updateTile();

            if (revealPending && thrusterTime > 0f && thrusterTime <= 1f - revealDelay / thrusterDuration) {
                reveal();
            }
        }

        protected void reveal() {
            revealPending = false;
            teleporting = false;
            if (!Vars.headless) Vars.renderer.blocks.updateShadow(this);
        }

        @Override
        public void updateLaunch() {
            if (trails == null) return;

            float fin = Mathf.clamp(Vars.renderer.getLandTimeIn());
            float fout = 1f - fin;
            float spin, converge;

            spin = 0.75f + Mathf.sqrt(0.25f / (fout + 0.04f));
            converge = 0.05f + 0.95f * Interp.pow3In.apply(fout);

            float maxDst = block.size * 2f, extra = block.size * 80f;

            for (int i = 0; i < trails.length; i++) {
                Trail trail = trails[i];

                rand.setSeed(id + i);
                float angle = 360f * i / trails.length + rand.random(-25f, 25f)
                    + 360f * rand.random(1.5f, 3.5f) * spin;
                float dst = rand.random(maxDst) + rand.random(extra) * Interp.pow2Out.apply(converge) * fout;

                trail.update(x + Angles.trnsx(angle, dst), y + Angles.trnsy(angle, dst));
            }
        }

        @Override
        public void drawLanding(float x, float y) {
            // Teleport visuals are drawn from draw() so they can be bloomed in world space.
        }

        @Override
        public void draw() {
            float lastZ = Draw.z();

            if (teleporting) {
                Draw.draw(Layer.effect, teleportDrawer);
            } else if (revealPending) {
                Draw.draw(Layer.effect, burstDrawer);
            } else if (thrusterTime > 0f && !Vars.renderer.isCutscene()) {
                drawCore(block.size * 18.4f * Interp.pow3Out.apply(1f - thrusterTime));
                Draw.draw(Layer.effect, burstDrawer);
            } else {
                super.draw();
            }

            Draw.z(lastZ);
        }

        protected void drawTeleport() {
            drawTrails();

            if (Vars.renderer.isLaunching()) {
                drawCore(block.size * 18.4f);
            }
        }

        protected void drawTrails() {
            if (trails == null) return;

            for (int i = 0; i < trails.length; i++) {
                rand.setSeed(id + i);
                trails[i].draw(team.color, trailWidth);
            }
        }

        protected void drawCore(float effectSize) {
            TextureRegion teamRegion = block.teamRegions[team.id];

            Draw.color(Color.white);
            drawCropped(block.region, effectSize);

            Draw.color(teamRegion == block.teamRegion ? team.color : Color.white);
            float z = Draw.z();
            Draw.z(Layer.effect);
            drawCropped(teamRegion, effectSize);
            Draw.z(z);
            Draw.reset();
        }

        protected void drawCropped(TextureRegion region, float effectSize) {
            float fullWidth = region.width * region.scl();
            float frac = Mathf.clamp(effectSize / fullWidth);
            int w = Math.max(1, Math.round(region.width * frac));
            int h = Math.max(1, Math.round(region.height * frac));

            Tmp.tr1.set(region, (region.width - w) / 2, (region.height - h) / 2, w, h);
            Draw.rect(Tmp.tr1, x, y, Tmp.tr1.width * Tmp.tr1.scl(), Tmp.tr1.height * Tmp.tr1.scl());
        }

        protected void drawLandingBurst() {
            float progress = 1f - thrusterTime;
            float scl = block.size / 5f;

            Draw.blend(Blending.additive);
            Fill.light(x, y, 4, block.size * 18.4f * Interp.pow3Out.apply(progress), 45f, Color.clear,
                Tmp.c1.set(team.color).a(0.55f * Interp.pow5Out.apply(1f - progress)));
            Draw.blend();

            Draw.color(team.color);

            for (int layer = 0; layer < 3; layer++) {
                float start = layer * 0.08f;
                float appear = Mathf.clamp((progress - start) * 6f);
                if (appear <= 0f) continue;

                float local = Mathf.clamp((progress - start) * (1.2f + layer * 0.15f));
                float fout = 1f - local;
                float dist = Interp.pow3Out.apply(local);
                int count = 12 + block.size * 2;

                Draw.alpha(fout * appear * 0.85f);
                Lines.stroke(Math.max(0.5f, 1.8f * fout) * scl);
                Angles.randLenVectors(id * 3 + layer, count, block.size * (12f + layer * 8f), (fx, fy) ->
                    Lines.square(x + fx * dist, y + fy * dist, (2f + 2.5f * fout) * scl));
            }

            float wave = Mathf.clamp(progress * 1.6f);
            float waveFade = 1f - wave;
            if (waveFade > 0.01f) {
                Draw.alpha(waveFade * 0.7f);
                Lines.stroke((0.5f + 2f * waveFade) * scl);
                Lines.square(x, y, block.size * (4f + 8f * wave) * scl);
            }

            Draw.reset();
        }
    }
}
